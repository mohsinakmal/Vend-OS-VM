package com.linkitsoft.vend_di_gent.ViewModels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.linkitsoft.vend_di_gent.DbModels.OrderChild;
import com.linkitsoft.vend_di_gent.DbModels.VendingMachineProductModel;
import com.linkitsoft.vend_di_gent.Models.CartSummary;
import com.linkitsoft.vend_di_gent.Repositories.OrderRepository;

import java.util.List;

public class CartViewModel extends AndroidViewModel {

    private final OrderRepository repository;

    public CartViewModel(@NonNull Application application) {
        super(application);
        repository = new OrderRepository(application);
    }

    public LiveData<List<OrderChild>> getCartItems() {
        return repository.getCartItems();
    }

    public LiveData<CartSummary> getCartSummary() {
        return repository.getCartSummary();
    }

    public void refreshCart() {
        repository.refreshCart();
    }

    public void addToCart(VendingMachineProductModel product, int qty) {
        repository.addToCart(product, qty);
    }

    public void updateQty(OrderChild child, int newQty) {
        repository.updateChildQty(child, newQty);
    }

    public void clearCart() {
        repository.clearCart();
    }

    public int getProductQty(String productId) {
        return repository.getProductQtySync(productId);
    }
}
