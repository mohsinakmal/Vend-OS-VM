# Implementation Plan - Offline Order Synchronization (Background Trigger)

Implement support for saving orders locally when offline and automatically synchronizing them in the background as soon as internet connectivity is restored.

## User Review Required

> [!IMPORTANT]
> - Orders will be marked as `syncStatus = 1` (Pending) locally as soon as they are placed.
> - A background connectivity monitor will be registered in `MainActivity` (or a dedicated helper) to listen for network changes.
> - When the device comes online, the app will automatically check for pending orders and trigger a synchronization process.
> - Local inventory (vending machine product quantities) will be decremented immediately upon order placement, regardless of online/offline status.

## Proposed Changes

### Database Layer

#### [MODIFY] [DatabaseContract.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_di_gent/SqlLiteDb/DatabaseContract.java)
- Add `COL_SYNC_STATUS` to `OrderMasterTable`.
- Update `DATABASE_VERSION` to 8.

#### [MODIFY] [OrderMaster.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_di_gent/DbModels/OrderMaster.java)
- Add `int syncStatus` field (0 for Synced, 1 for Pending).

#### [MODIFY] [VendingDatabase.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_di_gent/SqlLiteDb/VendingDatabase.java)
- Update `mapOrderMaster` and `getOrderMasterValues` to include `syncStatus`.
- Add `getPendingOrders()` to retrieve all orders with `syncStatus = 1`.
- Add `updateSyncStatus(String orderId, int status)` helper.

#### [MODIFY] [DatabaseHelper.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_di_gent/SqlLiteDb/DatabaseHelper.java)
- Handle version 8 upgrade.

### Service & Sync Layer

#### [MODIFY] [SendOrderTask.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_di_gent/Service/SendOrderTask.java)
- Update `doInBackground`:
    - Mark order as pending locally first.
    - Decrement local quantities immediately.
    - Attempt API call if online. If successful, update local `syncStatus` to 0.
- Add static `syncPendingOrders(Context context)`:
    - Fetches all pending orders from DB.
    - Iterates and sends them to the API sequentially.

#### [NEW] [ConnectivityHelper.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_di_gent/Helper/ConnectivityHelper.java)
- Implement a `ConnectivityManager.NetworkCallback`.
- In `onAvailable()`, trigger `SendOrderTask.syncPendingOrders(context)`.

### UI / Activity Layer

#### [MODIFY] [MainActivity.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_di_gent/Activities/MainActivity.java)
- Register `ConnectivityHelper` in `onCreate`.
- Ensure it monitors network status changes in the background while the app is running.

## Verification Plan

### Manual Verification
1. **Offline Mode:**
   - Turn off Wi-Fi/Data.
   - Complete an order (Dispense screen).
   - Verify local quantities in `vending_machine_products` are reduced.
   - Verify the order exists in `order_master` with `syncStatus = 1`.
2. **Re-connection:**
   - Turn on Wi-Fi.
   - Wait a few seconds.
   - Verify that the `SendOrderTask.syncPendingOrders` is triggered automatically.
   - Verify the order is sent to the server and updated to `syncStatus = 0` in DB.
