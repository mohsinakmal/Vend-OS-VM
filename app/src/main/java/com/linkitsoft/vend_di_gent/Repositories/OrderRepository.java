package com.linkitsoft.vend_di_gent.Repositories;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.linkitsoft.vend_di_gent.DbModels.OrderChild;
import com.linkitsoft.vend_di_gent.DbModels.OrderMaster;
import com.linkitsoft.vend_di_gent.DbModels.OrderMasterStaticVariables;
import com.linkitsoft.vend_di_gent.DbModels.VendingMachineProductModel;
import com.linkitsoft.vend_di_gent.Helper.AppExecutors;
import com.linkitsoft.vend_di_gent.Helper.LocalDataManager;
import com.linkitsoft.vend_di_gent.Models.CartSummary;
import com.linkitsoft.vend_di_gent.SqlLiteDb.VendingDatabase;

import java.util.List;
import java.util.UUID;

public class OrderRepository {

    private final VendingDatabase db;
    private final AppExecutors executors;
    private final MutableLiveData<List<OrderChild>> cartItems = new MutableLiveData<>();
    private final MutableLiveData<CartSummary> cartSummary = new MutableLiveData<>();

    public OrderRepository(Context context) {
        this.db = new VendingDatabase(context);
        this.executors = AppExecutors.getInstance();
    }

    public LiveData<List<OrderChild>> getCartItems() {
        refreshCart();
        return cartItems;
    }

    public LiveData<CartSummary> getCartSummary() {
        return cartSummary;
    }

    public String getOrInitOrderId() {
        String orderId = OrderMasterStaticVariables.getOrderMasterId();
        if (orderId == null || orderId.trim().isEmpty()) {
            orderId = UUID.randomUUID().toString();
            OrderMasterStaticVariables.setOrderMasterId(orderId);
        }
        return orderId;
    }

    public void refreshCart() {
        executors.diskIO().execute(() -> {
            String orderId = getOrInitOrderId();
            List<OrderChild> items = db.getOrderChildrenByOrderMasterId(orderId);
            OrderMaster master = db.getOrderMasterById(orderId);
            
            executors.mainThread().execute(() -> {
                cartItems.setValue(items);
                if (master != null) {
                    cartSummary.setValue(new CartSummary(master.getTotalQty(), master.getTotalAmount()));
                } else {
                    cartSummary.setValue(new CartSummary(0, 0.0));
                }
            });
        });
    }

    public void addToCart(VendingMachineProductModel product, int qty) {
        executors.diskIO().execute(() -> {
            String orderId = getOrInitOrderId();
            db.getOrCreateOrderMaster(orderId);

            OrderChild child = db.getOrderChildByProductId(orderId, product.getProductId());
            if (child == null) {
                child = createNewOrderChild(product, orderId, qty);
            } else {
                child.setSelectedQty(qty);
            }

            validateAndSaveChild(child, orderId);
            refreshCart();
        });
    }

    public void updateChildQty(OrderChild child, int newQty) {
        executors.diskIO().execute(() -> {
            int qtyToSet = Math.min(newQty, child.getTotalQty());
            child.setSelectedQty(qtyToSet);

            if (qtyToSet <= 0) {
                db.removeOrderChildWithRecalc(child.getId(), child.getOrderMasterId());
            } else {
                db.addUpdateOrderChildWithRecalc(child);
            }
            refreshCart();
        });
    }

    public void clearCart() {
        executors.diskIO().execute(() -> {
            db.deleteOrder(getOrInitOrderId());
            OrderMasterStaticVariables.resetOrderMaster();
            refreshCart();
        });
    }

    public int getProductQtySync(String productId) {
        OrderChild child = db.getOrderChildByProductId(getOrInitOrderId(), productId);
        return (child != null) ? child.getSelectedQty() : 0;
    }

    private OrderChild createNewOrderChild(VendingMachineProductModel product, String orderId, int qty) {
        OrderChild child = new OrderChild();
        child.setId(UUID.randomUUID().toString());
        child.setOrderMasterId(orderId);
        child.setProductId(product.getProductId());
        child.setProductName(product.getName());
        child.setProductImage(product.getImageUrl());
        child.setProductSellingPrice(String.valueOf(product.getPrice()));
        child.setProductDiscountedPrice(String.valueOf(product.getPrice()));
        child.setFeature(product.isFeatured());
        child.setLaneIdentifier(product.getLaneIdentifier());
        child.setTrayNumber(product.getTrayNumber());
        child.setLaneStartNumber(product.getLaneStartNumber());
        child.setLaneEndNumber(product.getLaneEndNumber());
        child.setTotalQty(product.getQuantity());
        child.setSelectedQty(qty);
        return child;
    }

    private void validateAndSaveChild(OrderChild child, String orderId) {
        if (child.getSelectedQty() > child.getTotalQty()) {
            child.setSelectedQty(child.getTotalQty());
        }

        if (child.getSelectedQty() <= 0) {
            db.removeOrderChildWithRecalc(child.getId(), orderId);
        } else {
            db.addUpdateOrderChildWithRecalc(child);
        }
    }
}
