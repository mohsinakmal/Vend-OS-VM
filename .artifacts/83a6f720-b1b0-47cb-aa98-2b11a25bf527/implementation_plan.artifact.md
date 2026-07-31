# Implementation Plan: Fix `getProductsByCategoryId` and Ensure Product Data Integrity

The user is reporting that `getProductsByCategoryId` is not returning products even though they exist in the `vending_machine_products` table. Based on the codebase analysis, there are two likely causes:
1.  **Missing `category_id` during sync**: When products are nested within categories in the sync response, they might not explicitly contain their own `categoryId`. During bulk insertion, this field remains null in the database, causing the query filter to fail.
2.  **Restrictive `HAVING` clause**: The query only returns products where the total quantity across all lanes is greater than 0. If products are out of stock, they are hidden.
3.  **Missing Database Constraints**: The `Categories` and `VendingMachineProducts` tables are missing `PRIMARY KEY` constraints on their `id` columns, which could lead to data integrity issues or duplicates if not managed carefully.

## Proposed Changes

### [Component Name] Database

#### [MODIFY] [VendingDatabase.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/SqlLiteDb/VendingDatabase.java)
- Update `bulkInsertCategories` to explicitly set the `categoryId` on each product before insertion.
- Update `getProductsByCategoryId` to:
    - Include `is_active = 1` and `is_deleted = 0` filters to be consistent with category fetching.
    - Remove the `HAVING SUM(vp.quantity) > 0` clause (or make it optional) so that out-of-stock products are still visible in the UI (where they can be handled as greyed out/out-of-stock).

#### [MODIFY] [DatabaseContract.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/SqlLiteDb/DatabaseContract.java)
- Restore `PRIMARY KEY` to `COL_ID` in `Categories.CREATE_TABLE` and `VendingMachineProducts.CREATE_TABLE`.

## Verification Plan

### Automated Tests
- None possible in this environment.

### Manual Verification
- Verify that `SyncProductsTask` correctly populates the database with `category_id` values.
- Verify that products show up in the UI even if their quantity is 0 (if that was the intention).
- Check the table schema via logcat or similar if possible.
