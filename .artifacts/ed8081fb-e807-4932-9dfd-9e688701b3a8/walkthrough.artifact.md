# Walkthrough - Offline Order Synchronization

I have implemented a robust offline synchronization mechanism that allows the kiosk to process orders without an active internet connection and automatically sync them once connectivity is restored.

## Changes Made

### 1. Database Infrastructure
- **Schema Update:** Incremented `DATABASE_VERSION` to **8**.
- **Sync Tracking:** Added `COL_SYNC_STATUS` to the `order_master` table.
- **Persistence:** Updated `OrderMaster` model and `VendingDatabase` to map the new sync status (0 = Synced, 1 = Pending).
- **Migration:** Updated `DatabaseHelper` to handle the schema change.

### 2. Offline Logic & Synchronization (`SendOrderTask.java`)
- **Immediate Local Persistence:** Orders are now saved locally with `syncStatus = 1` and local product quantities are decremented **before** attempting any network call.
- **Graceful Failure:** If the device is offline, the task logs the state and finishes. The order remains in the database as "Pending".
- **Background Sync Method:** Added a static `syncPendingOrders()` method that retrieves all pending orders and attempts to send them to the server.

### 3. Automatic Connectivity Trigger
- **New ConnectivityHelper:** Created a utility class that uses `ConnectivityManager.NetworkCallback` to monitor the device's internet state in real-time.
- **Integration:** Registered this helper in `MainActivity`. As soon as the device gains internet access, it automatically triggers `SendOrderTask.syncPendingOrders()` in the background.

## Verification Results

### Manual Verification Required
1.  **Offline Order Test:**
    -   Disconnect Wi-Fi.
    -   Place an order.
    -   Verify that the "Success" screen appears (Dispense).
    -   Check local database (or check app behavior) to ensure quantities are reduced.
2.  **Auto-Sync Test:**
    -   Reconnect Wi-Fi.
    -   Check logs (or wait a few moments).
    -   The app should automatically detect the connection and send the pending order to the server.
    -   Verify the order is marked as Synced in the database.

render_diffs(file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_di_gent/SqlLiteDb/DatabaseContract.java)
render_diffs(file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_di_gent/DbModels/OrderMaster.java)
render_diffs(file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_di_gent/SqlLiteDb/VendingDatabase.java)
render_diffs(file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_di_gent/Service/SendOrderTask.java)
render_diffs(file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_di_gent/Helper/ConnectivityHelper.java)
render_diffs(file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_di_gent/Activities/MainActivity.java)
