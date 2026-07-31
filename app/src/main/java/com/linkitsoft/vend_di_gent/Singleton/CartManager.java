package com.linkitsoft.vend_di_gent.Singleton;

import android.content.Context;
import com.linkitsoft.vend_di_gent.DbModels.OrderChild;
import com.linkitsoft.vend_di_gent.DbModels.OrderMasterStaticVariables;
import com.linkitsoft.vend_di_gent.DbModels.VendingMachineProductModel;
import com.linkitsoft.vend_di_gent.Repositories.OrderRepository;
import com.linkitsoft.vend_di_gent.Models.CartSummary;
import java.util.List;
import java.util.UUID;

/**
 * Legacy CartManager singleton.
 * Now wraps OrderRepository to centralize business logic and ensure consistency.
 */
public class CartManager {

    private static OrderRepository getRepository(Context context) {
        return new OrderRepository(context);
    }

    public static String getOrInitOrderId() {
        String orderId = OrderMasterStaticVariables.getOrderMasterId();
        if (orderId == null || orderId.trim().isEmpty()) {
            orderId = UUID.randomUUID().toString();
            OrderMasterStaticVariables.setOrderMasterId(orderId);
        }
        return orderId;
    }

    public static void addToCart(Context context, VendingMachineProductModel product, int qty) {
        getRepository(context).addToCart(product, qty);
    }

    public static int getProductQty(Context context, String productId) {
        return getRepository(context).getProductQtySync(productId);
    }

    public static void clearCart(Context context) {
        getRepository(context).clearCart();
    }
    
    public static void updateChildQty(Context context, OrderChild child, int newQty) {
        getRepository(context).updateChildQty(child, newQty);
    }

    public static List<OrderChild> getCartItems(Context context) {
        return new com.linkitsoft.vend_di_gent.SqlLiteDb.VendingDatabase(context)
                .getOrderChildrenByOrderMasterId(getOrInitOrderId());
    }

    public static CartSummary getCartSummary(Context context) {
        com.linkitsoft.vend_di_gent.DbModels.OrderMaster master = 
                new com.linkitsoft.vend_di_gent.SqlLiteDb.VendingDatabase(context)
                .getOrderMasterById(getOrInitOrderId());
        if (master == null) return new CartSummary(0, 0.0);
        return new CartSummary(master.getTotalQty(), master.getTotalAmount());
    }
}
