# Implementation Plan - Add `isFeature` and `laneIdentifier` Fields

Add support for `isFeature` (boolean) and `laneIdentifier` (String) fields to the product data model, database, and order details.

## User Review Required

> [!IMPORTANT]
> I will be incrementing the `DATABASE_VERSION` to 3 in `DatabaseContract.java` and updating the `onUpgrade` logic in `DatabaseHelper.java` to ensure the new columns are added for existing users.

## Proposed Changes

### [DbModels]

#### [MODIFY] [VendingMachineProductModel.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/DbModels/VendingMachineProductModel.java)
- Add `private boolean isFeature;` and `private String laneIdentifier;` fields.
- Update constructors to include the new fields.
- Add getters and setters for both fields.

#### [MODIFY] [OrderChild.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/DbModels/OrderChild.java)
- Add `boolean isFeature;` and `String laneIdentifier = "";` fields.
- Add getters and setters for both fields.

### [SQLite Database]

#### [MODIFY] [DatabaseContract.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/SqlLiteDb/DatabaseContract.java)
- Increment `DATABASE_VERSION` to 3.
- Add `COL_IS_FEATURE = "is_feature"` and `COL_LANE_IDENTIFIER = "lane_identifier"` to `VendingMachineProducts` and `OrderChildTable` classes.
- Update `CREATE_TABLE` strings for both tables.

#### [MODIFY] [DatabaseHelper.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/SqlLiteDb/DatabaseHelper.java)
- Update `onUpgrade` to handle the transition to version 3 by dropping and recreating tables (consistent with previous upgrade logic).

#### [MODIFY] [VendingDatabase.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/SqlLiteDb/VendingDatabase.java)
- Update `getProductValues` and `mapProduct` to handle `isFeature` and `laneIdentifier`.
- Update `getOrderChildValues` and `mapOrderChild` to handle `isFeature` and `laneIdentifier`.

### [Singleton]

#### [MODIFY] [CartManager.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/Singleton/CartManager.java)
- Update `addToCart` to copy `isFeature` and `laneIdentifier` from the product to the `OrderChild` object.

## Verification Plan

### Manual Verification
1. **Sync Verification**: Trigger a product sync and verify (via logging or DB inspection) that the new fields are correctly populated in the `vending_machine_products` table.
2. **Cart Verification**: Add a product to the cart and verify that the `OrderChild` entry in the database contains the correct `isFeature` and `laneIdentifier` values.
3. **Database Upgrade**: Verify that the app doesn't crash on launch after the database version increment.
