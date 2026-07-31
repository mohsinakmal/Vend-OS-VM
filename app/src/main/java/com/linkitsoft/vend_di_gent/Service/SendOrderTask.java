package com.linkitsoft.vend_di_gent.Service;

import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.AUTHORIZATION;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.AUTH_BEARER;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.BASE_URL;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.ORDERS;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.ROUTE_ORDERS;

import android.content.Context;
import android.util.Log;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.linkitsoft.vend_di_gent.DbModels.OrderChild;
import com.linkitsoft.vend_di_gent.DbModels.OrderMaster;
import com.linkitsoft.vend_di_gent.DbModels.OrderMasterStaticVariables;
import com.linkitsoft.vend_di_gent.DbModels.VendingMachineProductModel;
import com.linkitsoft.vend_di_gent.Helper.AppExecutors;
import com.linkitsoft.vend_di_gent.Helper.LocalDataManager;
import com.linkitsoft.vend_di_gent.Singleton.CartManager;
import com.linkitsoft.vend_di_gent.SqlLiteDb.VendingDatabase;
import com.linkitsoft.vend_di_gent.Connectivity.HttpWeb;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SendOrderTask {

    private static final String TAG = "SendOrderTask";
    private final Context context;
    private final OrderMaster order;

    public SendOrderTask(Context context, OrderMaster order) {
        this.context = context;
        this.order = order;
    }

    public void start() {
        AppExecutors.getInstance().diskIO().execute(() -> {
            VendingDatabase db = new VendingDatabase(context);

            if (HttpWeb.isConnectingToInternet(context)) {
                // Online flow
                sendOrder(order);
            } else {
                // Offline flow: Mark as pending and update local state immediately
                Log.d(TAG, "Device offline. Order saved locally for background sync.");
                order.setSyncStatus(1);
                db.addUpdateOrderMaster(order);
                decrementLocalQuantities();
                AppExecutors.getInstance().mainThread().execute(OrderMasterStaticVariables::resetOrderMaster);
            }
        });
    }

    private void sendOrder(OrderMaster orderToSend) {
        String uri = BASE_URL + ROUTE_ORDERS + ORDERS;
        try {
            JSONObject body = constructJsonBody(orderToSend);
            Log.d(TAG, "Request Body: " + body.toString());

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    uri,
                    body,
                    response -> {
                        Log.d(TAG, "Order " + orderToSend.getId() + " synced successfully.");
                        AppExecutors.getInstance().diskIO().execute(() -> {
                            VendingDatabase db = new VendingDatabase(context);
                            orderToSend.setSyncStatus(0);
                            db.addUpdateOrderMaster(orderToSend);
                            decrementLocalQuantities();
                            AppExecutors.getInstance().mainThread().execute(() -> CartManager.clearCart(context));
                        });
                    },
                    error -> {
                        Log.e(TAG, "Failed to sync order " + orderToSend.getId() + ". Saving as pending. Error: " + error.getMessage());
                        AppExecutors.getInstance().diskIO().execute(() -> {
                            VendingDatabase db = new VendingDatabase(context);
                            orderToSend.setSyncStatus(1);
                            db.addUpdateOrderMaster(orderToSend);
                            decrementLocalQuantities();
                            AppExecutors.getInstance().mainThread().execute(OrderMasterStaticVariables::resetOrderMaster);
                        });
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();
                    String token = LocalDataManager.getInstance().getString("token");
                    headers.put(AUTHORIZATION, AUTH_BEARER + token);
                    return headers;
                }
            };

            request.setRetryPolicy(new DefaultRetryPolicy(
                    30000,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
            ));

            VMRequest.getInstance().getRequestQueue().add(request);
        } catch (Exception e) {
            Log.e(TAG, "Error constructing JSON body", e);
        }
    }

    public static void syncPendingOrders(Context context) {
        if (!HttpWeb.isConnectingToInternet(context)) return;

        AppExecutors.getInstance().diskIO().execute(() -> {
            VendingDatabase db = new VendingDatabase(context);
            List<OrderMaster> pendingOrders = db.getPendingOrders();

            if (pendingOrders != null && !pendingOrders.isEmpty()) {
                Log.d(TAG, "Found " + pendingOrders.size() + " pending orders. Starting sync...");
                for (OrderMaster pendingOrder : pendingOrders) {
                    new SendOrderTask(context, pendingOrder).start();
                }
            }
        });
    }

    private void decrementLocalQuantities() {
        VendingDatabase db = new VendingDatabase(context);
        for (OrderChild child : order.getOrderChildList()) {
            List<VendingMachineProductModel> lanes = db.getProductsByProductId(child.getProductId());
            int remainingToDecrease = child.getSelectedQty();

            for (VendingMachineProductModel lane : lanes) {
                if (remainingToDecrease <= 0) break;

                int qtyFromThisLane = Math.min(remainingToDecrease, lane.getQuantity());
                db.decreaseProductQuantityByLane(lane.getLaneIdentifier(), qtyFromThisLane);
                remainingToDecrease -= qtyFromThisLane;
            }
        }
    }

    private JSONObject constructJsonBody(OrderMaster orderToSerialize) throws Exception {
        LocalDataManager localDataManager = LocalDataManager.getInstance();
        String locationId = localDataManager.getString("locationId");
        String paymentMethodId = localDataManager.getString("paymentMethodId");

        JSONObject orderObj = new JSONObject();
        orderObj.put("id", orderToSerialize.getId());
        orderObj.put("locationId", locationId != null ? locationId : "unknown");
        orderObj.put("status", 0);
        orderObj.put("subTotal", orderToSerialize.getSubTotalAmount());
        orderObj.put("tax", orderToSerialize.getTaxAmount());
        orderObj.put("total", orderToSerialize.getTotalAmount());
        orderObj.put("amountInserted", orderToSerialize.getTotalAmount());
        orderObj.put("compensationAmount", 0);
        orderObj.put("unclaimedAmount", 0);
        orderObj.put("cashHandlingType", 0);

        JSONArray itemsArray = new JSONArray();
        VendingDatabase db = new VendingDatabase(context);

        for (OrderChild child : orderToSerialize.getOrderChildList()) {
            List<VendingMachineProductModel> lanes = db.getProductsByProductId(child.getProductId());
            int remainingToDispense = child.getSelectedQty();

            double unitPrice = 0;
            try {
                unitPrice = Double.parseDouble(child.getProductSellingPrice());
            } catch (Exception ignored) {}

            for (VendingMachineProductModel lane : lanes) {
                if (remainingToDispense <= 0) break;

                int qtyFromThisLane = Math.min(remainingToDispense, lane.getQuantity());

                for (int i = 0; i < qtyFromThisLane; i++) {
                    JSONObject itemObj = new JSONObject();
                    itemObj.put("id", UUID.randomUUID().toString()); // Each split item gets a new ID
                    itemObj.put("productId", child.getProductId());
                    itemObj.put("productName", child.getProductName());
                    itemObj.put("status", 0);
                    itemObj.put("subTotal", unitPrice);
                    itemObj.put("total", unitPrice);
                    itemObj.put("priceType", 0);
                    itemObj.put("unitPrice", unitPrice);
                    itemObj.put("totalPrice", unitPrice);
                    itemObj.put("dispenseType", 0);
                    itemObj.put("dispenseStatus", 1); // Always 1 as requested
                    itemObj.put("quantity", 1); // Splitting into qty 1 each
                    itemObj.put("trayNumber", lane.getTrayNumber());
                    itemObj.put("laneStartNumber", lane.getLaneStartNumber());
                    itemObj.put("laneEndNumber", lane.getLaneEndNumber());
                    itemObj.put("laneIdentifier", lane.getLaneIdentifier());

                    itemsArray.put(itemObj);
                }
                remainingToDispense -= qtyFromThisLane;
            }

            // Fallback if no lanes found or quantity remains (should not happen with good data)
            if (remainingToDispense > 0) {
                for (int i = 0; i < remainingToDispense; i++) {
                    JSONObject itemObj = new JSONObject();
                    itemObj.put("id", UUID.randomUUID().toString());
                    itemObj.put("productId", child.getProductId());
                    itemObj.put("productName", child.getProductName());
                    itemObj.put("status", 0);
                    itemObj.put("subTotal", unitPrice);
                    itemObj.put("total", unitPrice);
                    itemObj.put("priceType", 0);
                    itemObj.put("unitPrice", unitPrice);
                    itemObj.put("totalPrice", unitPrice);
                    itemObj.put("dispenseType", 0);
                    itemObj.put("dispenseStatus", 1); // Always 1 as requested
                    itemObj.put("quantity", 1);
                    itemObj.put("trayNumber", child.getTrayNumber());
                    itemObj.put("laneStartNumber", child.getLaneStartNumber());
                    itemObj.put("laneEndNumber", child.getLaneEndNumber());
                    itemObj.put("laneIdentifier", child.getLaneIdentifier());
                    itemsArray.put(itemObj);
                }
            }
        }
        orderObj.put("items", itemsArray);

        JSONObject transactionObj = new JSONObject();
        transactionObj.put("id", UUID.randomUUID().toString());
        transactionObj.put("paymentMethodId", paymentMethodId);
        transactionObj.put("externalPaymentId", UUID.randomUUID().toString());
        transactionObj.put("amountInserted", orderToSerialize.getTotalAmount());
        transactionObj.put("dueChange", 0);
        transactionObj.put("status", 1);
        
        orderObj.put("transaction", transactionObj);

        JSONObject root = new JSONObject();
        JSONArray ordersArray = new JSONArray();
        ordersArray.put(orderObj);
        root.put("orders", ordersArray);

        return root;
    }
}
