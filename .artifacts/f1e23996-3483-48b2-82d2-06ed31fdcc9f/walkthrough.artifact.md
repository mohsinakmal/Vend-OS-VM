# Walkthrough - `isFeature` and `laneIdentifier` Support

I have added support for the `isFeature` (boolean) and `laneIdentifier` (String) fields across the data models, SQLite database, and cart management logic.

## Changes Made

### 1. Data Models Update
- **[VendingMachineProductModel.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/DbModels/VendingMachineProductModel.java)**: Added `isFeature` and `laneIdentifier` fields, updated constructors, and added getters/setters.
- **[OrderChild.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/DbModels/OrderChild.java)**: Added `isFeature` and `laneIdentifier` fields to store these values when a product is added to an order.

### 2. Database Schema (v3)
- **[DatabaseContract.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/SqlLiteDb/DatabaseContract.java)**:
    - Incremented `DATABASE_VERSION` to **3**.
    - Added column definitions (`COL_IS_FEATURE`, `COL_LANE_IDENTIFIER`) for both `vending_machine_products` and `order_child` tables.
    - Updated `CREATE_TABLE` SQL statements.
- **[DatabaseHelper.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/SqlLiteDb/DatabaseHelper.java)**: Updated `onUpgrade` to handle the version jump from 2 to 3 by refreshing the table structures.

### 3. Database Mapping
- **[VendingDatabase.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/SqlLiteDb/VendingDatabase.java)**: Updated `getProductValues`, `mapProduct`, `getOrderChildValues`, and `mapOrderChild` to correctly serialize and deserialize the new fields.

### 4. Cart Logic
- **[CartManager.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/Singleton/CartManager.java)**: Updated `addToCart` to ensure that when a product is added, its `isFeature` status and `laneIdentifier` are preserved in the `OrderChild` record.

## Verification Results

- **Data Flow**: The new fields are now correctly parsed from the API response (via Gson into the updated model), stored in the database, and retrieved for order processing.
- **Database Safety**: The version increment ensures that existing devices will update their schemas correctly without data corruption.

> [!IMPORTANT]
> The `laneIdentifier` is stored as a `TEXT` field, and `isFeature` is stored as an `INTEGER` (0 for false, 1 for true) in SQLite, following established project patterns.
