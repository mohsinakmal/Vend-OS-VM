package com.linkitsoft.vend_di_gent.SqlLiteDb;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.linkitsoft.vend_di_gent.DbModels.AdvertisementModel;
import com.linkitsoft.vend_di_gent.DbModels.CategoryDbModel;
import com.linkitsoft.vend_di_gent.DbModels.OrderChild;
import com.linkitsoft.vend_di_gent.DbModels.OrderMaster;
import com.linkitsoft.vend_di_gent.DbModels.VendingMachineProductModel;
import com.linkitsoft.vend_di_gent.DbModels.VideosIdentifierListDbModel;
import com.linkitsoft.vend_di_gent.Helper.LocalDataManager;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class VendingDatabase {

    private static final String TAG = "VendingDatabase";
    private final DatabaseHelper databaseHelper;

    public VendingDatabase(Context context) {
        databaseHelper = DatabaseHelper.getInstance(
                context.getApplicationContext()
        );
    }

    private SQLiteDatabase readableDatabase() {
        return databaseHelper.getReadableDatabase();
    }

    private SQLiteDatabase writableDatabase() {
        return databaseHelper.getWritableDatabase();
    }

    // region CATEGORIES & PRODUCTS
    // =========================================================

    public void clearCategoriesAndProducts() {
        SQLiteDatabase db = writableDatabase();
        db.beginTransaction();
        try {
            db.delete(DatabaseContract.Categories.TABLE_NAME, null, null);
            db.delete(DatabaseContract.VendingMachineProducts.TABLE_NAME, null, null);
            db.setTransactionSuccessful();
            Log.d(TAG, "Cleared categories and products tables.");
        } finally {
            db.endTransaction();
        }
    }

    public void bulkInsertCategories(List<CategoryDbModel> categories) {
        SQLiteDatabase db = writableDatabase();
        db.beginTransaction();
        try {
            for (CategoryDbModel category : categories) {
                ContentValues values = getCategoryValues(category);
                db.insert(DatabaseContract.Categories.TABLE_NAME, null, values);

                if (category.getProducts() != null) {
                    for (VendingMachineProductModel product : category.getProducts()) {
                        product.setCategoryId(category.getId());
                        ContentValues productValues = getProductValues(product);
                        db.insert(DatabaseContract.VendingMachineProducts.TABLE_NAME, null, productValues);
                    }
                }
            }
            db.setTransactionSuccessful();
            Log.d(TAG, "Bulk inserted " + categories.size() + " categories.");
        } finally {
            db.endTransaction();
        }
    }

    public void bulkInsertProducts(List<VendingMachineProductModel> products) {
        SQLiteDatabase db = writableDatabase();
        db.beginTransaction();
        try {
            for (VendingMachineProductModel product : products) {
                ContentValues values = getProductValues(product);
                db.insert(DatabaseContract.VendingMachineProducts.TABLE_NAME, null, values);
            }
            db.setTransactionSuccessful();
            Log.d(TAG, "Bulk inserted " + products.size() + " products.");
        } finally {
            db.endTransaction();
        }
    }

    public List<CategoryDbModel> getCategories() {
        List<CategoryDbModel> categories = new ArrayList<>();
        String selection = DatabaseContract.COL_IS_ACTIVE + " = 1 AND " + DatabaseContract.COL_IS_DELETED + " = 0";
        String orderBy = DatabaseContract.Categories.COL_NAME + " COLLATE NOCASE ASC";

        try (Cursor cursor = readableDatabase().query(DatabaseContract.Categories.TABLE_NAME, null, selection, null, null, null, orderBy)) {
            while (cursor.moveToNext()) {
                categories.add(mapCategory(cursor));
            }
        }
        return categories;
    }

    public List<CategoryDbModel> getCategoriesWithProducts() {
        List<CategoryDbModel> categories = new ArrayList<>();
        String orderBy = DatabaseContract.Categories.COL_NAME + " COLLATE NOCASE ASC";

        try (Cursor cursor = readableDatabase().query(DatabaseContract.Categories.TABLE_NAME, null, null, null,
                null, null, orderBy)) {
            Log.d(TAG, "getCategoriesWithProducts: Found " + cursor.getCount() + " categories.");
            while (cursor.moveToNext()) {
                CategoryDbModel category = mapCategory(cursor);
                List<VendingMachineProductModel> products = getProductsByCategoryId(category.getId());
                Log.d(TAG, "Category [" + category.getName() + "] has " + (products != null ? products.size() : 0) + " products.");
                if (products != null && !products.isEmpty()) {
                    category.setProducts(products);
                    categories.add(category);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in getCategoriesWithProducts", e);
        }
        return categories;
    }

    public boolean deleteCategory(String categoryId) {
        if (categoryId == null) return false;
        return writableDatabase().delete(DatabaseContract.Categories.TABLE_NAME, DatabaseContract.COL_ID + " = ?", new String[]{categoryId}) > 0;
    }

    public void addUpdateProduct(VendingMachineProductModel product) {
        if (product == null || product.getId() == null) return;
        SQLiteDatabase db = writableDatabase();
        ContentValues values = getProductValues(product);
        int updatedRows = db.update(DatabaseContract.VendingMachineProducts.TABLE_NAME, values, DatabaseContract.COL_ID + " = ?", new String[]{product.getId()});
        if (updatedRows == 0) {
            db.insert(DatabaseContract.VendingMachineProducts.TABLE_NAME, null, values);
        }
    }

    public VendingMachineProductModel getProduct(String id) {
        if (id == null) return null;
        String selection = DatabaseContract.COL_ID + " = ? AND " + DatabaseContract.COL_IS_DELETED + " = 0";
        try (Cursor cursor = readableDatabase().query(DatabaseContract.VendingMachineProducts.TABLE_NAME, null, selection, new String[]{id}, null, null, null, "1")) {
            return cursor.moveToFirst() ? mapProduct(cursor) : null;
        }
    }

    public VendingMachineProductModel getProduct(String machineId, String productId) {
        if (machineId == null || productId == null) return null;
        String selection = DatabaseContract.VendingMachineProducts.COL_MACHINE_ID + " = ? AND " +
                DatabaseContract.VendingMachineProducts.COL_PRODUCT_ID + " = ? AND " + DatabaseContract.COL_IS_DELETED + " = 0";
        try (Cursor cursor = readableDatabase().query(DatabaseContract.VendingMachineProducts.TABLE_NAME, null, selection, new String[]{machineId, productId}, null, null, null, "1")) {
            return cursor.moveToFirst() ? mapProduct(cursor) : null;
        }
    }

    public List<VendingMachineProductModel> getProductsByCategoryId(String categoryId) {
        if (categoryId == null) return new ArrayList<>();
        List<VendingMachineProductModel> products = new ArrayList<>();
        String tableName = DatabaseContract.VendingMachineProducts.TABLE_NAME;
        String productIdColumn = DatabaseContract.VendingMachineProducts.COL_PRODUCT_ID;
        String categoryIdColumn = DatabaseContract.VendingMachineProducts.COL_CATEGORY_ID;
        String laneIdentifierColumn = DatabaseContract.VendingMachineProducts.COL_LANE_IDENTIFIER;
        String quantityColumn = DatabaseContract.VendingMachineProducts.COL_QUANTITY;

        String query = "SELECT vp.*, SUM(vp." + quantityColumn + ") AS total_quantity FROM " + tableName + " vp " +
                "WHERE vp." + categoryIdColumn + " = ? GROUP BY vp." + productIdColumn + " HAVING SUM(vp." + quantityColumn + ") > 0 " +
                "ORDER BY MIN(vp." + laneIdentifierColumn + ") ASC";

        try (Cursor cursor = readableDatabase().rawQuery(query, new String[]{categoryId})) {
            int totalQuantityIndex = cursor.getColumnIndexOrThrow("total_quantity");
            while (cursor.moveToNext()) {
                VendingMachineProductModel product = mapProduct(cursor);
                product.setQuantity(cursor.getInt(totalQuantityIndex));
                products.add(product);
            }
        }
        return products;
    }

    public boolean deleteProduct(String id) {
        if (id == null) return false;
        return writableDatabase().delete(DatabaseContract.VendingMachineProducts.TABLE_NAME, DatabaseContract.COL_ID + " = ?", new String[]{id}) > 0;
    }

    public List<VendingMachineProductModel> getProductsByProductId(String productId) {
        if (productId == null) return new ArrayList<>();
        List<VendingMachineProductModel> products = new ArrayList<>();
        String selection = DatabaseContract.VendingMachineProducts.COL_PRODUCT_ID + " = ? AND " +
                DatabaseContract.VendingMachineProducts.COL_QUANTITY + " > 0 AND " +
                DatabaseContract.COL_IS_DELETED + " = 0";
        String orderBy = DatabaseContract.VendingMachineProducts.COL_LANE_IDENTIFIER + " ASC";

        try (Cursor cursor = readableDatabase().query(DatabaseContract.VendingMachineProducts.TABLE_NAME, null, selection, new String[]{productId}, null, null, orderBy)) {
            while (cursor.moveToNext()) {
                products.add(mapProduct(cursor));
            }
        }
        return products;
    }

    public void decreaseProductQuantityByLane(String laneIdentifier, int quantityToDecrease) {
        if (laneIdentifier == null) return;
        SQLiteDatabase db = writableDatabase();
        db.execSQL("UPDATE " + DatabaseContract.VendingMachineProducts.TABLE_NAME +
                        " SET " + DatabaseContract.VendingMachineProducts.COL_QUANTITY + " = MAX(0, " + DatabaseContract.VendingMachineProducts.COL_QUANTITY + " - ?), " +
                        DatabaseContract.VendingMachineProducts.COL_IS_OUT_OF_STOCK + " = CASE WHEN (" + DatabaseContract.VendingMachineProducts.COL_QUANTITY + " - ?) <= 0 THEN 1 ELSE 0 END " +
                        " WHERE " + DatabaseContract.VendingMachineProducts.COL_LANE_IDENTIFIER + " = ?",
                new Object[]{quantityToDecrease, quantityToDecrease, laneIdentifier});
    }

    public int deleteProductsByMachine(String machineId) {
        if (machineId == null) return 0;
        return writableDatabase().delete(DatabaseContract.VendingMachineProducts.TABLE_NAME, DatabaseContract.VendingMachineProducts.COL_MACHINE_ID + " = ?", new String[]{machineId});
    }

    // endregion

    // region BANNERS & ADVERTISEMENTS
    // =========================================================

    public void clearBanners() {
        writableDatabase().delete(DatabaseContract.Banners.TABLE_NAME, null, null);
    }

    public void bulkInsertBanners(List<String> bannerUrls) {
        if (bannerUrls == null || bannerUrls.isEmpty()) return;
        SQLiteDatabase db = writableDatabase();
        db.beginTransaction();
        try {
            for (String url : bannerUrls) {
                ContentValues values = new ContentValues();
                values.put(DatabaseContract.Banners.COL_IMAGE_URL, url);
                db.insert(DatabaseContract.Banners.TABLE_NAME, null, values);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public List<String> getBanners() {
        List<String> banners = new ArrayList<>();
        try (Cursor cursor = readableDatabase().query(DatabaseContract.Banners.TABLE_NAME, null, null, null, null, null, null)) {
            while (cursor.moveToNext()) {
                banners.add(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Banners.COL_IMAGE_URL)));
            }
        }
        return banners;
    }

    public void bulkInsertAdvertisement(List<AdvertisementModel> advertisementModelList) {
        if (advertisementModelList == null || advertisementModelList.isEmpty()) return;
        SQLiteDatabase db = writableDatabase();
        db.beginTransaction();
        try {
            for (AdvertisementModel ad : advertisementModelList) {
                ContentValues values = new ContentValues();
                values.put(DatabaseContract.Advertisement.COL_ADVERTISEMENT_IMAGE_URL, ad.getFileUrl());
                values.put(DatabaseContract.Advertisement.COL_ADVERTISEMENT_ID, UUID.randomUUID().toString());
                values.put(DatabaseContract.Advertisement.COL_ADVERTISEMENT_FILE_TYPE, ad.getFileType());
                values.put(DatabaseContract.Advertisement.COL_ADVERTISEMENT_DATE_FROM, ad.getDateFrom());
                values.put(DatabaseContract.Advertisement.COL_ADVERTISEMENT_DATE_TO, ad.getDateTo());
                values.put(DatabaseContract.Advertisement.COL_ADVERTISEMENT_TIME_FROM, ad.getTimeFrom());
                values.put(DatabaseContract.Advertisement.COL_ADVERTISEMENT_TIME_TO, ad.getTimeTo());
                db.insert(DatabaseContract.Advertisement.TABLE_NAME, null, values);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public List<AdvertisementModel> getAllAdvertisements() {
        List<AdvertisementModel> ads = new ArrayList<>();
        String[] columns = {
                DatabaseContract.Advertisement.COL_ADVERTISEMENT_ID,
                DatabaseContract.Advertisement.COL_ADVERTISEMENT_IMAGE_URL,
                DatabaseContract.Advertisement.COL_ADVERTISEMENT_FILE_TYPE,
                DatabaseContract.Advertisement.COL_ADVERTISEMENT_DATE_FROM,
                DatabaseContract.Advertisement.COL_ADVERTISEMENT_DATE_TO,
                DatabaseContract.Advertisement.COL_ADVERTISEMENT_TIME_FROM,
                DatabaseContract.Advertisement.COL_ADVERTISEMENT_TIME_TO
        };
        try (Cursor cursor = readableDatabase().query(DatabaseContract.Advertisement.TABLE_NAME, columns, null, null, null, null, null)) {
            while (cursor.moveToNext()) {
                AdvertisementModel ad = new AdvertisementModel();
                ad.setId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Advertisement.COL_ADVERTISEMENT_ID)));
                ad.setFileUrl(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Advertisement.COL_ADVERTISEMENT_IMAGE_URL)));
                ad.setFileType(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Advertisement.COL_ADVERTISEMENT_FILE_TYPE)));
                ad.setDateFrom(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Advertisement.COL_ADVERTISEMENT_DATE_FROM)));
                ad.setDateTo(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Advertisement.COL_ADVERTISEMENT_DATE_TO)));
                ad.setTimeFrom(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Advertisement.COL_ADVERTISEMENT_TIME_FROM)));
                ad.setTimeTo(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Advertisement.COL_ADVERTISEMENT_TIME_TO)));
                ads.add(ad);
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to get ads", e);
        }
        return ads;
    }

    public int getFirstAdvertisementFileType() {
        String query = "SELECT " + DatabaseContract.Advertisement.COL_ADVERTISEMENT_FILE_TYPE +
                " FROM " + DatabaseContract.Advertisement.TABLE_NAME + " ORDER BY rowid ASC LIMIT 1";
        try (Cursor cursor = readableDatabase().rawQuery(query, null)) {
            if (cursor.moveToFirst()) {
                int type = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.Advertisement.COL_ADVERTISEMENT_FILE_TYPE));
                return (type == 1 || type == 2) ? type : 0;
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to get first ad file type", e);
        }
        return 0;
    }

    public int deleteAllAdvertisements() {
        return writableDatabase().delete(DatabaseContract.Advertisement.TABLE_NAME, null, null);
    }

    // endregion

    // region ORDERS (MASTER & CHILD)
    // =========================================================

    public long addUpdateOrderMaster(OrderMaster orderMaster) {
        if (orderMaster == null || orderMaster.getId() == null) return -1;
        SQLiteDatabase db = writableDatabase();
        ContentValues values = getOrderMasterValues(orderMaster);
        int updatedRows = db.update(DatabaseContract.OrderMasterTable.TABLE_NAME, values, DatabaseContract.OrderMasterTable.COL_ID + " = ?", new String[]{orderMaster.getId()});
        return (updatedRows > 0) ? updatedRows : db.insert(DatabaseContract.OrderMasterTable.TABLE_NAME, null, values);
    }

    public long addUpdateOrderChild(OrderChild orderChild) {
        if (orderChild == null || orderChild.getId() == null) return -1;
        SQLiteDatabase db = writableDatabase();
        ContentValues values = getOrderChildValues(orderChild);
        int updatedRows = db.update(DatabaseContract.OrderChildTable.TABLE_NAME, values, DatabaseContract.OrderChildTable.COL_ID + " = ?", new String[]{orderChild.getId()});
        return (updatedRows > 0) ? updatedRows : db.insert(DatabaseContract.OrderChildTable.TABLE_NAME, null, values);
    }

    public OrderMaster getOrderMasterById(String orderMasterId) {
        if (orderMasterId == null) return null;
        String query = "SELECT * FROM " + DatabaseContract.OrderMasterTable.TABLE_NAME + " WHERE " + DatabaseContract.OrderMasterTable.COL_ID + " = ? LIMIT 1";
        try (Cursor cursor = readableDatabase().rawQuery(query, new String[]{orderMasterId})) {
            return cursor.moveToFirst() ? mapOrderMaster(cursor) : null;
        }
    }

    public OrderMaster getFullOrderById(String orderMasterId) {
        OrderMaster master = getOrderMasterById(orderMasterId);
        if (master != null) master.setOrderChildList(getOrderChildrenByOrderMasterId(orderMasterId));
        return master;
    }

    public List<OrderMaster> getOrderMasters() {
        List<OrderMaster> list = new ArrayList<>();
        String query = "SELECT * FROM " + DatabaseContract.OrderMasterTable.TABLE_NAME + " ORDER BY " + DatabaseContract.OrderMasterTable.COL_DATE_TIME_ISO + " DESC";
        try (Cursor cursor = readableDatabase().rawQuery(query, null)) {
            while (cursor.moveToNext()) {
                OrderMaster master = mapOrderMaster(cursor);
                master.setOrderChildList(getOrderChildrenByOrderMasterId(master.getId()));
                list.add(master);
            }
        }
        return list;
    }

    public OrderChild getOrderChildByProductId(String orderMasterId, String productId) {
        if (orderMasterId == null || productId == null) return null;
        String query = "SELECT * FROM " + DatabaseContract.OrderChildTable.TABLE_NAME + " WHERE " +
                DatabaseContract.OrderChildTable.COL_ORDER_MASTER_ID + " = ? AND " + DatabaseContract.OrderChildTable.COL_PRODUCT_ID + " = ? LIMIT 1";
        try (Cursor cursor = readableDatabase().rawQuery(query, new String[]{orderMasterId, productId})) {
            return cursor.moveToFirst() ? mapOrderChild(cursor) : null;
        }
    }

    public OrderChild getOrderChildById(String orderChildId) {
        if (orderChildId == null) return null;
        String query = "SELECT * FROM " + DatabaseContract.OrderChildTable.TABLE_NAME + " WHERE " + DatabaseContract.OrderChildTable.COL_ID + " = ? LIMIT 1";
        try (Cursor cursor = readableDatabase().rawQuery(query, new String[]{orderChildId})) {
            return cursor.moveToFirst() ? mapOrderChild(cursor) : null;
        }
    }

    public List<OrderChild> getOrderChildrenByOrderMasterId(String orderMasterId) {
        if (orderMasterId == null) return new ArrayList<>();
        List<OrderChild> list = new ArrayList<>();
        String query = "SELECT * FROM " + DatabaseContract.OrderChildTable.TABLE_NAME + " WHERE " + DatabaseContract.OrderChildTable.COL_ORDER_MASTER_ID + " = ?";
        try (Cursor cursor = readableDatabase().rawQuery(query, new String[]{orderMasterId})) {
            while (cursor.moveToNext()) {
                list.add(mapOrderChild(cursor));
            }
        }
        return list;
    }

    public int getTotalSelectedQtyByOrderMasterId(String orderMasterId) {
        if (orderMasterId == null) return 0;
        String query = "SELECT SUM(" + DatabaseContract.OrderChildTable.COL_PRODUCT_SELECTED_QTY + ") FROM " + DatabaseContract.OrderChildTable.TABLE_NAME + " WHERE " + DatabaseContract.OrderChildTable.COL_ORDER_MASTER_ID + " = ?";
        try (Cursor cursor = readableDatabase().rawQuery(query, new String[]{orderMasterId})) {
            if (cursor.moveToFirst()) return cursor.getInt(0);
        }
        return 0;
    }

    public boolean deleteOrderChild(String orderChildId) {
        if (orderChildId == null) return false;
        return writableDatabase().delete(DatabaseContract.OrderChildTable.TABLE_NAME, DatabaseContract.OrderChildTable.COL_ID + " = ?", new String[]{orderChildId}) > 0;
    }

    public int deleteOrderChildrenByOrderMasterId(String orderMasterId) {
        if (orderMasterId == null) return 0;
        return writableDatabase().delete(DatabaseContract.OrderChildTable.TABLE_NAME, DatabaseContract.OrderChildTable.COL_ORDER_MASTER_ID + " = ?", new String[]{orderMasterId});
    }

    public boolean deleteOrder(String orderMasterId) {
        if (orderMasterId == null) return false;
        SQLiteDatabase db = writableDatabase();
        db.beginTransaction();
        try {
            db.delete(DatabaseContract.OrderChildTable.TABLE_NAME, DatabaseContract.OrderChildTable.COL_ORDER_MASTER_ID + " = ?", new String[]{orderMasterId});
            int deletedMasterRows = db.delete(DatabaseContract.OrderMasterTable.TABLE_NAME, DatabaseContract.OrderMasterTable.COL_ID + " = ?", new String[]{orderMasterId});
            db.setTransactionSuccessful();
            return deletedMasterRows > 0;
        } finally {
            db.endTransaction();
        }
    }

    public void addUpdateOrderChildWithRecalc(OrderChild orderChild) {
        if (orderChild == null) return;
        orderChild.calculateValues();
        addUpdateOrderChild(orderChild);
        recalculateOrderMaster(orderChild.getOrderMasterId());
    }

    public void removeOrderChildWithRecalc(String orderChildId, String orderMasterId) {
        if (orderChildId == null || orderMasterId == null) return;
        deleteOrderChild(orderChildId);
        recalculateOrderMaster(orderMasterId);
    }

    private void recalculateOrderMaster(String orderMasterId) {
        if (orderMasterId == null) return;
        OrderMaster master = getOrderMasterById(orderMasterId);
        if (master != null) {
            master.setOrderChildList(getOrderChildrenByOrderMasterId(orderMasterId));
            master.calculateValues();
            addUpdateOrderMaster(master);
        }
    }

    public OrderMaster getOrCreateOrderMaster(String orderMasterId) {
        if (orderMasterId == null) return null;
        OrderMaster master = getOrderMasterById(orderMasterId);
        if (master == null) {
            master = new OrderMaster();
            master.setId(orderMasterId);
            master.setDateTimeIso(new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault()).format(new java.util.Date()));
            String paymentMethodId = LocalDataManager.getInstance().getString("paymentMethodId");
            if (paymentMethodId != null) master.setPaymentId(paymentMethodId);
            addUpdateOrderMaster(master);
        }
        return master;
    }

    public List<OrderMaster> getPendingOrders() {
        List<OrderMaster> pendingOrders = new ArrayList<>();
        String selection = DatabaseContract.OrderMasterTable.COL_SYNC_STATUS + " = 1";
        try (Cursor cursor = readableDatabase().query(DatabaseContract.OrderMasterTable.TABLE_NAME, null, selection, null, null, null, null)) {
            while (cursor.moveToNext()) {
                OrderMaster master = mapOrderMaster(cursor);
                master.setOrderChildList(getOrderChildrenByOrderMasterId(master.getId()));
                pendingOrders.add(master);
            }
        }
        return pendingOrders;
    }

    public void updateOrderSyncStatus(String orderId, int status) {
        if (orderId == null) return;
        ContentValues values = new ContentValues();
        values.put(DatabaseContract.OrderMasterTable.COL_SYNC_STATUS, status);
        writableDatabase().update(DatabaseContract.OrderMasterTable.TABLE_NAME, values, DatabaseContract.OrderMasterTable.COL_ID + " = ?", new String[]{orderId});
    }

    // endregion

    // region VIDEO IDENTIFIERS
    // =========================================================

    public long addVideoIdentifier(String identifier, int downloaded) {
        if (identifier == null || identifier.trim().isEmpty()) return -1;
        ContentValues values = new ContentValues();
        values.put(DatabaseContract.VideoIdentifiers.COL_KEY, identifier.trim());
        values.put(DatabaseContract.VideoIdentifiers.COL_IS_DOWNLOADED, downloaded == 1 ? 1 : 0);
        return writableDatabase().insertWithOnConflict(DatabaseContract.VideoIdentifiers.TABLE_NAME, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public long addVideoIdentifier(VideosIdentifierListDbModel video) {
        if (video == null) return -1;
        return addVideoIdentifier(video.getKey(), video.getIsDownloaded());
    }

    public boolean updateVideoIdentifier(VideosIdentifierListDbModel video) {
        if (video == null || video.getKey() == null) return false;
        ContentValues values = new ContentValues();
        values.put(DatabaseContract.VideoIdentifiers.COL_IS_DOWNLOADED, video.getIsDownloaded() == 1 ? 1 : 0);
        return writableDatabase().update(DatabaseContract.VideoIdentifiers.TABLE_NAME, values, DatabaseContract.VideoIdentifiers.COL_KEY + " = ?", new String[]{video.getKey().trim()}) > 0;
    }

    public boolean updateVideoDownloadStatus(String identifier, boolean downloaded) {
        if (identifier == null) return false;
        ContentValues values = new ContentValues();
        values.put(DatabaseContract.VideoIdentifiers.COL_IS_DOWNLOADED, downloaded ? 1 : 0);
        return writableDatabase().update(DatabaseContract.VideoIdentifiers.TABLE_NAME, values, DatabaseContract.VideoIdentifiers.COL_KEY + " = ?", new String[]{identifier.trim()}) > 0;
    }

    public List<VideosIdentifierListDbModel> getVideoIdentifiers() {
        List<VideosIdentifierListDbModel> list = new ArrayList<>();
        String orderBy = DatabaseContract.VideoIdentifiers.COL_KEY + " COLLATE NOCASE ASC";
        try (Cursor cursor = readableDatabase().query(DatabaseContract.VideoIdentifiers.TABLE_NAME, null, null, null, null, null, orderBy)) {
            while (cursor.moveToNext()) {
                VideosIdentifierListDbModel video = new VideosIdentifierListDbModel();
                video.setKey(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.VideoIdentifiers.COL_KEY)));
                video.setIsDownloaded(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.VideoIdentifiers.COL_IS_DOWNLOADED)));
                list.add(video);
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to get video identifiers", e);
        }
        return list;
    }

    // endregion

    // region CONTENT VALUES & MAPPING
    // =========================================================

    private ContentValues getCategoryValues(CategoryDbModel category) {
        ContentValues values = new ContentValues();
        values.put(DatabaseContract.COL_ID, category.getId());
        values.put(DatabaseContract.Categories.COL_NAME, category.getName());
        values.put(DatabaseContract.Categories.COL_DESCRIPTION, category.getDescription());
        values.put(DatabaseContract.Categories.COL_IMAGE_URL, category.getImageUrl());
        values.put(DatabaseContract.COL_IS_ACTIVE, category.isActive() ? 1 : 0);
        values.put(DatabaseContract.COL_IS_DELETED, category.isDeleted() ? 1 : 0);
        values.put(DatabaseContract.COL_CREATED_AT, category.getCreatedAt());
        values.put(DatabaseContract.COL_UPDATED_AT, category.getUpdatedAt());
        return values;
    }

    private ContentValues getProductValues(VendingMachineProductModel product) {
        ContentValues values = new ContentValues();
        values.put(DatabaseContract.COL_ID, product.getId());
        values.put(DatabaseContract.VendingMachineProducts.COL_MACHINE_ID, product.getMachineId());
        values.put(DatabaseContract.VendingMachineProducts.COL_PRODUCT_ID, product.getProductId());
        values.put(DatabaseContract.VendingMachineProducts.COL_CATEGORY_ID, product.getCategoryId());
        values.put(DatabaseContract.VendingMachineProducts.COL_PLANOGRAM_ID, product.getPlanogramId());
        values.put(DatabaseContract.VendingMachineProducts.COL_PLANOGRAM_TRAY_ID, product.getPlanogramTrayId());
        values.put(DatabaseContract.VendingMachineProducts.COL_PRODUCT_NAME, product.getName());
        values.put(DatabaseContract.VendingMachineProducts.COL_PRODUCT_DESCRIPTION, product.getDescription());
        values.put(DatabaseContract.VendingMachineProducts.COL_PRODUCT_IMAGE_URL, product.getImageUrl());
        values.put(DatabaseContract.VendingMachineProducts.COL_PRICE_MINOR, product.getPrice());
        values.put(DatabaseContract.VendingMachineProducts.COL_QUANTITY, product.getQuantity());
        values.put(DatabaseContract.VendingMachineProducts.COL_TRAY_NUMBER, product.getTrayNumber());
        values.put(DatabaseContract.VendingMachineProducts.COL_LANE_START_NUMBER, product.getLaneStartNumber());
        values.put(DatabaseContract.VendingMachineProducts.COL_LANE_END_NUMBER, product.getLaneEndNumber());
        values.put(DatabaseContract.VendingMachineProducts.COL_EXPIRY_DATE, product.getExpiryDate());
        values.put(DatabaseContract.VendingMachineProducts.COL_IS_OUT_OF_STOCK, product.isOutOfStock() ? 1 : 0);
        values.put(DatabaseContract.VendingMachineProducts.COL_IS_FEATURE, product.isFeatured() ? 1 : 0);
        values.put(DatabaseContract.VendingMachineProducts.COL_LANE_IDENTIFIER, product.getLaneIdentifier());
        values.put(DatabaseContract.COL_IS_ACTIVE, product.isActive() ? 1 : 0);
        values.put(DatabaseContract.COL_IS_DELETED, product.isDeleted() ? 1 : 0);
        values.put(DatabaseContract.COL_CREATED_AT, product.getCreatedAt());
        values.put(DatabaseContract.COL_UPDATED_AT, product.getUpdatedAt());
        return values;
    }

    private ContentValues getOrderMasterValues(OrderMaster orderMaster) {
        ContentValues values = new ContentValues();
        values.put(DatabaseContract.OrderMasterTable.COL_ID, orderMaster.getId());
        values.put(DatabaseContract.OrderMasterTable.COL_DATE_TIME_ISO, orderMaster.getDateTimeIso());
        values.put(DatabaseContract.OrderMasterTable.COL_SUB_TOTAL_AMT, orderMaster.getSubTotalAmount());
        values.put(DatabaseContract.OrderMasterTable.COL_TAX_AMT, orderMaster.getTaxAmount());
        values.put(DatabaseContract.OrderMasterTable.COL_DISCOUNT_AMT, orderMaster.getDiscountAmount());
        values.put(DatabaseContract.OrderMasterTable.COL_DISCOUNT_PERCENTAGE, orderMaster.getDiscountPercentage());
        values.put(DatabaseContract.OrderMasterTable.COL_TAX_PERC, orderMaster.getTaxPerc());
        values.put(DatabaseContract.OrderMasterTable.COL_TOTAL_AMT, orderMaster.getTotalAmount());
        values.put(DatabaseContract.OrderMasterTable.COL_CREATION_DATE, orderMaster.getCreationDate());
        values.put(DatabaseContract.OrderMasterTable.COL_CREATION_TIME, orderMaster.getCreationTime());
        values.put(DatabaseContract.OrderMasterTable.COL_TOTAL_ITEMS, orderMaster.getTotalQty());
        values.put(DatabaseContract.OrderMasterTable.COL_TRANS_ID, orderMaster.getTransactionId());
        values.put(DatabaseContract.OrderMasterTable.COL_INVOICE_NO, orderMaster.getInvoiceNo());
        values.put(DatabaseContract.OrderMasterTable.COL_PAYMENT_ID, orderMaster.getPaymentId());
        values.put(DatabaseContract.OrderMasterTable.COL_PAYMENT_TYPE, orderMaster.getPaymentType());
        values.put(DatabaseContract.OrderMasterTable.COL_SYNC_STATUS, orderMaster.getSyncStatus());
        values.put(DatabaseContract.OrderMasterTable.COL_CREATED_UPDATED_AT_ISO, orderMaster.getCreatedUpdatedAtISO());
        return values;
    }

    private ContentValues getOrderChildValues(OrderChild orderChild) {
        ContentValues values = new ContentValues();
        values.put(DatabaseContract.OrderChildTable.COL_ID, orderChild.getId());
        values.put(DatabaseContract.OrderChildTable.COL_ORDER_MASTER_ID, orderChild.getOrderMasterId());
        values.put(DatabaseContract.OrderChildTable.COL_PRODUCT_ID, orderChild.getProductId());
        values.put(DatabaseContract.OrderChildTable.COL_PRODUCT_NAME, orderChild.getProductName());
        values.put(DatabaseContract.OrderChildTable.COL_PRODUCT_SUB_TITLE, orderChild.getProductSubTitle());
        values.put(DatabaseContract.OrderChildTable.COL_PRODUCT_DESC, orderChild.getProductDescription());
        values.put(DatabaseContract.OrderChildTable.COL_PRODUCT_IMAGE, orderChild.getProductImage());
        values.put(DatabaseContract.OrderChildTable.COL_PRODUCT_SELLING_PRICE, orderChild.getProductSellingPrice());
        values.put(DatabaseContract.OrderChildTable.COL_PRODUCT_DISCOUNTED_PRICE, orderChild.getProductDiscountedPrice());
        values.put(DatabaseContract.OrderChildTable.COL_PRODUCT_BUYING_PRICE, orderChild.getProductBuyingPrice());
        values.put(DatabaseContract.OrderChildTable.COL_PRODUCT_LANE, orderChild.getLane());
        values.put(DatabaseContract.OrderChildTable.COL_TOTAL_PRICE, orderChild.getTotalPrice());
        values.put(DatabaseContract.OrderChildTable.COL_TOTAL_TAX_APPLIED_AMT, orderChild.getTotalTaxAppliedAmt());
        values.put(DatabaseContract.OrderChildTable.COL_PRODUCT_QTY, orderChild.getProductQty());
        values.put(DatabaseContract.OrderChildTable.COL_PRODUCT_SELECTED_QTY, orderChild.getSelectedQty());
        values.put(DatabaseContract.OrderChildTable.COL_PRODUCT_IS_FREE, orderChild.isFreeProduct() ? 1 : 0);
        values.put(DatabaseContract.OrderChildTable.COL_PRODUCT_FREE_QTY, orderChild.getFreeProductQuantity());
        values.put(DatabaseContract.OrderChildTable.COL_TOTAL_SELECTION_QTY, orderChild.getTotalSelectionQty());
        values.put(DatabaseContract.OrderChildTable.COL_TOTAL_SEL_ALLOWED, orderChild.getTotalSelectionAllowed());
        values.put(DatabaseContract.OrderChildTable.COL_DISPENSE_STATUS, orderChild.getDispenseStatus());
        values.put(DatabaseContract.OrderChildTable.COL_IS_FEATURE, orderChild.isFeature() ? 1 : 0);
        values.put(DatabaseContract.OrderChildTable.COL_LANE_IDENTIFIER, orderChild.getLaneIdentifier());
        values.put(DatabaseContract.OrderChildTable.COL_TRAY_NUMBER, orderChild.getTrayNumber());
        values.put(DatabaseContract.OrderChildTable.COL_LANE_START_NUMBER, orderChild.getLaneStartNumber());
        values.put(DatabaseContract.OrderChildTable.COL_LANE_END_NUMBER, orderChild.getLaneEndNumber());
        values.put(DatabaseContract.OrderChildTable.COL_TOTAL_QTY, orderChild.getTotalQty());
        return values;
    }

    private CategoryDbModel mapCategory(Cursor cursor) {
        CategoryDbModel cat = new CategoryDbModel();
        cat.setId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COL_ID)));
        cat.setName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Categories.COL_NAME)));
        cat.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Categories.COL_DESCRIPTION)));
        cat.setImageUrl(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Categories.COL_IMAGE_URL)));
        cat.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COL_IS_ACTIVE)) == 1);
        cat.setDeleted(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COL_IS_DELETED)) == 1);
        cat.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COL_CREATED_AT)));
        cat.setUpdatedAt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COL_UPDATED_AT)));
        return cat;
    }

    private VendingMachineProductModel mapProduct(Cursor cursor) {
        VendingMachineProductModel p = new VendingMachineProductModel();
        p.setId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COL_ID)));
        p.setMachineId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.VendingMachineProducts.COL_MACHINE_ID)));
        p.setProductId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.VendingMachineProducts.COL_PRODUCT_ID)));
        p.setCategoryId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.VendingMachineProducts.COL_CATEGORY_ID)));
        p.setPlanogramId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.VendingMachineProducts.COL_PLANOGRAM_ID)));
        p.setPlanogramTrayId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.VendingMachineProducts.COL_PLANOGRAM_TRAY_ID)));
        p.setName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.VendingMachineProducts.COL_PRODUCT_NAME)));
        p.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.VendingMachineProducts.COL_PRODUCT_DESCRIPTION)));
        p.setImageUrl(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.VendingMachineProducts.COL_PRODUCT_IMAGE_URL)));
        p.setPriceMinor(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseContract.VendingMachineProducts.COL_PRICE_MINOR)));
        p.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.VendingMachineProducts.COL_QUANTITY)));
        p.setTrayNumber(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.VendingMachineProducts.COL_TRAY_NUMBER)));
        p.setLaneStartNumber(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.VendingMachineProducts.COL_LANE_START_NUMBER)));
        p.setLaneEndNumber(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.VendingMachineProducts.COL_LANE_END_NUMBER)));
        p.setExpiryDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.VendingMachineProducts.COL_EXPIRY_DATE)));
        p.setOutOfStock(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.VendingMachineProducts.COL_IS_OUT_OF_STOCK)) == 1);
        p.setFeatured(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.VendingMachineProducts.COL_IS_FEATURE)) == 1);
        p.setLaneIdentifier(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.VendingMachineProducts.COL_LANE_IDENTIFIER)));
        p.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COL_IS_ACTIVE)) == 1);
        p.setDeleted(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COL_IS_DELETED)) == 1);
        p.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COL_CREATED_AT)));
        p.setUpdatedAt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COL_UPDATED_AT)));
        return p;
    }

    private OrderMaster mapOrderMaster(Cursor cursor) {
        OrderMaster m = new OrderMaster();
        m.setId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderMasterTable.COL_ID)));
        m.setDateTimeIso(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderMasterTable.COL_DATE_TIME_ISO)));
        m.setSubTotalAmount(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseContract.OrderMasterTable.COL_SUB_TOTAL_AMT)));
        m.setTaxAmount(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseContract.OrderMasterTable.COL_TAX_AMT)));
        m.setDiscountAmount(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseContract.OrderMasterTable.COL_DISCOUNT_AMT)));
        m.setDiscountPercentage(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseContract.OrderMasterTable.COL_DISCOUNT_PERCENTAGE)));
        m.setTaxPerc(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseContract.OrderMasterTable.COL_TAX_PERC)));
        m.setTotalAmount(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseContract.OrderMasterTable.COL_TOTAL_AMT)));
        m.setCreationDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderMasterTable.COL_CREATION_DATE)));
        m.setCreationTime(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderMasterTable.COL_CREATION_TIME)));
        m.setTotalQty(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.OrderMasterTable.COL_TOTAL_ITEMS)));
        m.setTransactionId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderMasterTable.COL_TRANS_ID)));
        m.setInvoiceNo(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderMasterTable.COL_INVOICE_NO)));
        m.setPaymentId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderMasterTable.COL_PAYMENT_ID)));
        m.setPaymentType(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderMasterTable.COL_PAYMENT_TYPE)));
        m.setSyncStatus(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.OrderMasterTable.COL_SYNC_STATUS)));
        m.setCreatedUpdatedAtISO(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderMasterTable.COL_CREATED_UPDATED_AT_ISO)));
        return m;
    }

    private OrderChild mapOrderChild(Cursor cursor) {
        OrderChild c = new OrderChild();
        c.setId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_ID)));
        c.setOrderMasterId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_ORDER_MASTER_ID)));
        c.setProductId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_PRODUCT_ID)));
        c.setProductName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_PRODUCT_NAME)));
        c.setProductSubTitle(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_PRODUCT_SUB_TITLE)));
        c.setProductDescription(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_PRODUCT_DESC)));
        c.setProductImage(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_PRODUCT_IMAGE)));
        c.setProductSellingPrice(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_PRODUCT_SELLING_PRICE)));
        c.setProductDiscountedPrice(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_PRODUCT_DISCOUNTED_PRICE)));
        c.setProductBuyingPrice(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_PRODUCT_BUYING_PRICE)));
        c.setLane(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_PRODUCT_LANE)));
        c.setTotalPrice(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_TOTAL_PRICE)));
        c.setTotalTaxAppliedAmt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_TOTAL_TAX_APPLIED_AMT)));
        c.setProductQty(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_PRODUCT_QTY)));
        c.setSelectedQty(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_PRODUCT_SELECTED_QTY)));
        c.setFreeProduct(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_PRODUCT_IS_FREE)) == 1);
        c.setFreeProductQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_PRODUCT_FREE_QTY)));
        c.setTotalSelectionQty(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_TOTAL_SELECTION_QTY)));
        c.setTotalSelectionAllowed(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_TOTAL_SEL_ALLOWED)));
        c.setDispenseStatus(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_DISPENSE_STATUS)));
        c.setFeature(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_IS_FEATURE)) == 1);
        c.setLaneIdentifier(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_LANE_IDENTIFIER)));
        c.setTrayNumber(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_TRAY_NUMBER)));
        c.setLaneStartNumber(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_LANE_START_NUMBER)));
        c.setLaneEndNumber(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_LANE_END_NUMBER)));
        c.setTotalQty(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.OrderChildTable.COL_TOTAL_QTY)));
        return c;
    }

    // endregion
}
