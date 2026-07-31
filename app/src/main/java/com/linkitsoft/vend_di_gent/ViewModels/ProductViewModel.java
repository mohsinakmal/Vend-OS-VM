package com.linkitsoft.vend_di_gent.ViewModels;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.linkitsoft.vend_di_gent.Connectivity.HttpWeb;
import com.linkitsoft.vend_di_gent.DbModels.AdvertisementModel;
import com.linkitsoft.vend_di_gent.DbModels.CategoryDbModel;
import com.linkitsoft.vend_di_gent.DbModels.VendingMachineProductModel;
import com.linkitsoft.vend_di_gent.Helper.AppExecutors;
import com.linkitsoft.vend_di_gent.Repositories.ProductRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductViewModel extends AndroidViewModel {

    private final ProductRepository repository;
    private final AppExecutors executors;

    private final MutableLiveData<List<CategoryDbModel>> categories = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<VendingMachineProductModel>> filteredProducts = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<String>> banners = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<AdvertisementModel>> advertisements = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> syncError = new MutableLiveData<>();

    private String currentQuery = "";
    private boolean syncInProgress;

    public ProductViewModel(@NonNull Application application) {
        super(application);
        repository = new ProductRepository(application);
        executors = AppExecutors.getInstance();
    }

    public LiveData<List<CategoryDbModel>> getCategories() {
        return categories;
    }

    public LiveData<List<VendingMachineProductModel>> getFilteredProducts() {
        return filteredProducts;
    }

    public LiveData<List<String>> getBanners() {
        return banners;
    }

    public LiveData<List<AdvertisementModel>> getAdvertisements() {
        return advertisements;
    }

    public LiveData<Boolean> getIsSyncing() {
        return repository.getIsSyncing();
    }

    public LiveData<String> getSyncError() {
        return syncError;
    }

    public void loadData(boolean forceSync) {
        if (!forceSync) {
            List<CategoryDbModel> currentData = categories.getValue();
            if (currentData == null || currentData.isEmpty()) {
                loadDataFromLocal();
            }
            return;
        }

        if (!HttpWeb.isConnectingToInternet(getApplication())) {
            loadDataFromLocal();
            return;
        }

        clearProductUi();
        syncProducts();
    }

    public void loadHomeMediaFromLocal() {
        repository.getAdvertisements(advertisementList -> {
            advertisements.setValue(advertisementList == null ? new ArrayList<>() : advertisementList);
        });
    }

    private void loadMediaFromLocal() {
        repository.getBanners(bannerList -> {
            banners.setValue(bannerList == null ? new ArrayList<>() : bannerList);
        });
        repository.getAdvertisements(advertisementList -> {
            advertisements.setValue(advertisementList == null ? new ArrayList<>() : advertisementList);
        });
    }

    private void clearProductUi() {
        categories.setValue(new ArrayList<>());
        filteredProducts.setValue(new ArrayList<>());
        currentQuery = "";
        syncError.setValue(null);
    }

    private void syncProducts() {
        if (syncInProgress) return;
        syncInProgress = true;

        repository.syncProducts(getApplication(), (success, error) -> {
            syncInProgress = false;
            if (success) {
                loadDataFromLocal();
            } else {
                syncError.setValue(error == null || error.trim().isEmpty() ? "Unable to refresh products." : error);
            }
        });
    }

    private void loadDataFromLocal() {
        Log.d("ProductViewModel", "Loading data from local...");
        loadMediaFromLocal();
        repository.getCategoriesWithProducts(data -> {
            List<CategoryDbModel> list = data != null ? data : new ArrayList<>();
            Log.d("ProductViewModel", "Local data loaded. Size: " + list.size());
            ensureSelectedCategory(list);
            categories.setValue(list);
            updateFilteredProducts();
        });
    }

    private void ensureSelectedCategory(List<CategoryDbModel> data) {
        if (data.isEmpty()) return;
        for (CategoryDbModel category : data) {
            if (category.isSelected()) return;
        }
        data.get(0).setSelected(true);
    }

    public void resetState() {
        currentQuery = "";
        List<CategoryDbModel> list = categories.getValue();
        if (list == null || list.isEmpty()) return;

        for (int index = 0; index < list.size(); index++) {
            list.get(index).setSelected(index == 0);
        }
        categories.setValue(list);
        updateFilteredProducts();
    }

    public void selectCategory(int position) {
        List<CategoryDbModel> list = categories.getValue();
        if (list == null || position < 0 || position >= list.size()) return;

        for (int index = 0; index < list.size(); index++) {
            list.get(index).setSelected(index == position);
        }
        categories.setValue(list);
        updateFilteredProducts();
    }

    public void filterProducts(String query) {
        currentQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        updateFilteredProducts();
    }

    private void updateFilteredProducts() {
        List<CategoryDbModel> categoryList = categories.getValue();
        if (categoryList == null || categoryList.isEmpty()) {
            filteredProducts.setValue(new ArrayList<>());
            return;
        }

        // Run filtering in background for performance
        executors.diskIO().execute(() -> {
            List<VendingMachineProductModel> result = new ArrayList<>();
            if (!currentQuery.isEmpty()) {
                searchAllProducts(categoryList, result);
            } else {
                loadSelectedCategoryProducts(categoryList, result);
            }
            executors.mainThread().execute(() -> filteredProducts.setValue(result));
        });
    }

    private void searchAllProducts(List<CategoryDbModel> categoryList, List<VendingMachineProductModel> result) {
        for (CategoryDbModel category : categoryList) {
            List<VendingMachineProductModel> products = category.getProducts();
            if (products == null) continue;
            for (VendingMachineProductModel product : products) {
                String productName = product.getName();
                if (productName != null && productName.toLowerCase(Locale.ROOT).contains(currentQuery)) {
                    result.add(product);
                }
            }
        }
    }

    private void loadSelectedCategoryProducts(List<CategoryDbModel> categoryList, List<VendingMachineProductModel> result) {
        CategoryDbModel selectedCategory = null;
        for (CategoryDbModel category : categoryList) {
            if (category.isSelected()) {
                selectedCategory = category;
                break;
            }
        }
        if (selectedCategory == null && !categoryList.isEmpty()) {
            selectedCategory = categoryList.get(0);
            selectedCategory.setSelected(true);
        }
        if (selectedCategory != null && selectedCategory.getProducts() != null) {
            result.addAll(selectedCategory.getProducts());
        }
    }
}
