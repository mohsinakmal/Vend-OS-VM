package com.linkitsoft.vend_di_gent.Service;

import static com.linkitsoft.vend_di_gent.Constants.AppConstants.API_ERROR_MSG;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.AUTHORIZATION;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.AUTH_BEARER;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.BASE_URL;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.GET_PRODUCTS;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.ROUTE;

import android.content.Context;
import android.util.Log;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.toolbox.JsonObjectRequest;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.linkitsoft.vend_di_gent.DbModels.CategoryDbModel;
import com.linkitsoft.vend_di_gent.DbModels.VendingMachineProductModel;
import com.linkitsoft.vend_di_gent.Helper.AppExecutors;
import com.linkitsoft.vend_di_gent.Helper.CommonUtils;
import com.linkitsoft.vend_di_gent.Helper.LocalDataManager;
import com.linkitsoft.vend_di_gent.R;
import com.linkitsoft.vend_di_gent.SqlLiteDb.VendingDatabase;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SyncProductsTask {

    private static final String TAG = "SyncProductsTask";
    private final Context context;
    private OnSyncListener onSyncListener;
    private int responseStatusCode = -1;

    public SyncProductsTask(Context context) {
        this.context = context;
    }

    public void execute(OnSyncListener listener) {
        this.onSyncListener = listener;
        String uri = BASE_URL + ROUTE + GET_PRODUCTS;

        Log.d(TAG, "Products URL: " + uri);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                uri,
                null,
                response -> handleResponse(response, responseStatusCode),
                error -> {
                    int statusCode = -1;
                    String apiMessage = API_ERROR_MSG;

                    if (error.networkResponse != null) {
                        statusCode = error.networkResponse.statusCode;
                        apiMessage = getErrorMessage(error.networkResponse);
                    } else if (error.getMessage() != null) {
                        apiMessage = error.getMessage();
                    }

                    Log.e(TAG, "Sync failed. Status: " + statusCode + ", Message: " + apiMessage);

                    if (onSyncListener != null) {
                        onSyncListener.onSyncError(apiMessage);
                    }
                }
        ) {
            @Override
            protected Response<JSONObject> parseNetworkResponse(NetworkResponse response) {
                responseStatusCode = response.statusCode;
                return super.parseNetworkResponse(response);
            }

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                String token = LocalDataManager.getInstance().getString("token");
                headers.put(AUTHORIZATION, AUTH_BEARER + token);
                return headers;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(
                60000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        VMRequest.getInstance().getRequestQueue().add(request);
    }

    private void handleResponse(JSONObject response, int statusCode) {
        AppExecutors.getInstance().diskIO().execute(() -> {
            try {
                if (statusCode != 200 || !response.optBoolean("isSuccess", false)) {
                    String message = response.optString("message", context.getString(R.string.unexpected_response));
                    notifyError(message);
                    return;
                }

                JSONObject dataObject = response.optJSONObject("data");
                if (dataObject == null) {
                    notifyUnexpectedResponse();
                    return;
                }

                JSONArray categoriesArray = dataObject.optJSONArray("categories");
                if (categoriesArray == null) {
                    notifyUnexpectedResponse();
                    return;
                }

                processSync(categoriesArray);

                AppExecutors.getInstance().mainThread().execute(() -> {
                    if (onSyncListener != null) {
                        onSyncListener.onSyncSuccess();
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "Error parsing sync response", e);
                notifyUnexpectedResponse();
            }
        });
    }

    private void processSync(JSONArray categoriesArray) throws Exception {
        Gson gson = new Gson();
        Type categoryListType = new TypeToken<List<CategoryDbModel>>() {}.getType();
        List<CategoryDbModel> syncCategories = gson.fromJson(categoriesArray.toString(), categoryListType);

        if (syncCategories != null) {
            for (CategoryDbModel category : syncCategories) {
                if (category.getProducts() != null) {
                    for (VendingMachineProductModel product : category.getProducts()) {
                        String serverId = product.getId();
                        product.setProductId(serverId);

                        String laneId = product.getLaneIdentifier();
                        if (laneId != null && !laneId.isEmpty()) {
                            product.setId(serverId + "_" + laneId);
                        }
                    }
                }
            }
        }

        VendingDatabase db = new VendingDatabase(context);
        db.clearCategoriesAndProducts();
        db.bulkInsertCategories(syncCategories);
    }

    private String getErrorMessage(NetworkResponse networkResponse) {
        try {
            if (networkResponse.data == null) {
                return CommonUtils.getErrorMessageForStatusCode(networkResponse.statusCode);
            }
            String responseBody = new String(networkResponse.data, StandardCharsets.UTF_8);
            JSONObject errorObject = new JSONObject(responseBody);
            return errorObject.optString("message", CommonUtils.getErrorMessageForStatusCode(networkResponse.statusCode));
        } catch (Exception e) {
            return CommonUtils.getErrorMessageForStatusCode(networkResponse.statusCode);
        }
    }

    private void notifyError(String msg) {
        AppExecutors.getInstance().mainThread().execute(() -> {
            if (onSyncListener != null) {
                onSyncListener.onSyncError(msg);
            }
        });
    }

    private void notifyUnexpectedResponse() {
        notifyError(context.getString(R.string.unexpected_response));
    }

    public interface OnSyncListener {
        void onSyncSuccess();
        void onSyncError(String errorMsg);
    }
}
