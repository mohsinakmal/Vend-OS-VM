# Implement Product Sync Functionality

This plan outlines the implementation of a product synchronization mechanism that fetches categories and products from the API and stores them in the local SQLite database.

## User Review Required

> [!IMPORTANT]
> The database schema for `Categories` and `VendingMachineProducts` will be updated to use `TEXT` for IDs instead of `INTEGER` to accommodate UUIDs from the API. The `DATABASE_VERSION` will be incremented to `2`.

## Proposed Changes

### [Database]

#### [MODIFY] [DatabaseContract.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/SqlLiteDb/DatabaseContract.java)
- Change `COL_ID` in `Categories` and `VendingMachineProducts` to `TEXT PRIMARY KEY`.
- Increment `DATABASE_VERSION` to `2`.

#### [MODIFY] [DatabaseHelper.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/SqlLiteDb/DatabaseHelper.java)
- Update `onUpgrade` to drop and recreate the tables for version 2 (since it's a structural change for primary keys).

#### [MODIFY] [VendingDatabase.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/SqlLiteDb/VendingDatabase.java)
- Add `clearCategoriesAndProducts()` method.
- Add methods for bulk insertion of categories and products.
- Update mapping methods to handle `String` IDs.

#### [MODIFY] [CategoryDbModel.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/DbModels/CategoryDbModel.java) and [VendingMachineProductModel.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/DbModels/VendingMachineProductModel.java)
- Change `id` type from `long` to `String`.

### [Service]

#### [NEW] [SyncProductsTask.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/Service/SyncProductsTask.java)
- Implement `AsyncTask` to fetch products from `/products` endpoint.
- Parse the JSON response.
- Use `VendingDatabase` to clear old data and insert new data in a transaction.

### [Fragments]

#### [MODIFY] [ProductsFragment.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/Fragments/ProductsFragment.java)
- Trigger `SyncProductsTask` when the fragment is opened.
- Show an enhanced loader during the sync.
- Load categories and products from the database instead of hardcoded `prepareProducts()`.

## Verification Plan

### Automated Tests
- Run `./gradlew :app:assembleDebug` to verify the build.

### Manual Verification
- Open the `ProductsFragment` and verify that the sync process starts.
- Check that the loader is displayed correctly.
- Verify that categories and products are correctly populated from the API response.
- Verify that existing data in the DB is cleared before sync.
