# Implementation Plan - Fix Products and Categories Not Showing

This plan fixes the issue where products and categories are missing from the UI after the recent refactor. The root cause is likely a combination of GSON parsing errors and a database schema mismatch.

## User Review Required

> [!IMPORTANT]
> **Database Reset**: I will bump the database version to `10`. This will clear all local data (orders, cached products) to ensure the new schema with `planogram_id` and `planogram_tray_id` columns is correctly applied.

## Proposed Changes

### [Core/Database]

#### [MODIFY] [DatabaseContract.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_di_gent/SqlLiteDb/DatabaseContract.java)
- Bump `DATABASE_VERSION` to `10`.

#### [MODIFY] [VendingDatabase.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_di_gent/SqlLiteDb/VendingDatabase.java)
- Add defensive `getColumnIndex` checks to prevent crashes if columns are missing.
- Add logging to track why categories or products might be returning empty.

### [Services/Repositories]

#### [MODIFY] [SyncProductsTask.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_di_gent/Service/SyncProductsTask.java) & [GetConfigTask.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_di_gent/Service/GetConfigTask.java)
- Correct `TypeToken` import from `com.google.common.reflect.TypeToken` to `com.google.gson.reflect.TypeToken`. This was causing GSON to fail silently or incorrectly.

#### [MODIFY] [CartManager.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_di_gent/Singleton/CartManager.java)
- Fix static access methods to avoid passing `null` contexts to repositories, which was causing `NullPointerException`.

### [ViewModel]

#### [MODIFY] [ProductViewModel.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_di_gent/ViewModels/ProductViewModel.java)
- Add error logging for data loading and sync processes.

## Verification Plan

### Manual Verification
1.  **Splash/Sync**: Open the app and observe the splash/sync process.
2.  **Product Screen**: Verify that categories appear at the top and products appear in the grid.
3.  **Search**: Verify searching still works.
4.  **Logcat**: Monitor for any `VendingDatabase` or `SyncProductsTask` errors.
