package com.linkitsoft.vend_di_gent.Repositories;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.linkitsoft.vend_di_gent.DbModels.AdvertisementModel;
import com.linkitsoft.vend_di_gent.DbModels.CategoryDbModel;
import com.linkitsoft.vend_di_gent.Helper.AppExecutors;
import com.linkitsoft.vend_di_gent.Service.SyncProductsTask;
import com.linkitsoft.vend_di_gent.SqlLiteDb.VendingDatabase;

import java.util.List;

public class ProductRepository {

    private final VendingDatabase db;
    private final AppExecutors executors;
    private final MutableLiveData<Boolean> isSyncing = new MutableLiveData<>(false);
    private final MutableLiveData<String> syncError = new MutableLiveData<>(null);

    public ProductRepository(Context context) {
        this.db = new VendingDatabase(context);
        this.executors = AppExecutors.getInstance();
    }

    public void getCategoriesWithProducts(OnDataLoadedListener<List<CategoryDbModel>> listener) {
        executors.diskIO().execute(() -> {
            List<CategoryDbModel> categories = db.getCategoriesWithProducts();
            executors.mainThread().execute(() -> listener.onDataLoaded(categories));
        });
    }

    public void getBanners(OnDataLoadedListener<List<String>> listener) {
        executors.diskIO().execute(() -> {
            List<String> banners = db.getBanners();
            executors.mainThread().execute(() -> listener.onDataLoaded(banners));
        });
    }

    public void getAdvertisements(OnDataLoadedListener<List<AdvertisementModel>> listener) {
        executors.diskIO().execute(() -> {
            List<AdvertisementModel> ads = db.getAllAdvertisements();
            executors.mainThread().execute(() -> listener.onDataLoaded(ads));
        });
    }

    public LiveData<Boolean> getIsSyncing() {
        return isSyncing;
    }

    public LiveData<String> getSyncError() {
        return syncError;
    }

    public void syncProducts(Context context, OnSyncCompleteListener listener) {
        isSyncing.postValue(true);
        syncError.postValue(null);

        new SyncProductsTask(context).execute(new SyncProductsTask.OnSyncListener() {
            @Override
            public void onSyncSuccess() {
                isSyncing.postValue(false);
                if (listener != null) listener.onComplete(true, null);
            }

            @Override
            public void onSyncError(String errorMsg) {
                isSyncing.postValue(false);
                syncError.postValue(errorMsg);
                if (listener != null) listener.onComplete(false, errorMsg);
            }
        });
    }

    public interface OnDataLoadedListener<T> {
        void onDataLoaded(T data);
    }

    public interface OnSyncCompleteListener {
        void onComplete(boolean success, String error);
    }
}
