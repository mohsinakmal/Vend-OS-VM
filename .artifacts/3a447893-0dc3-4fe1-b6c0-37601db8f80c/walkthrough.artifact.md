# Walkthrough - Product Synchronization Implementation

I have implemented the full product synchronization flow, which fetches categories and products from the API and persists them in the local SQLite database.

## Changes Made

### Database Schema Updates
- **Primary Key Type Change**: Updated `COL_ID` from `INTEGER` to `TEXT` in `Categories` and `VendingMachineProducts` tables to support UUIDs from the API.
- **Database Versioning**: Incremented `DATABASE_VERSION` to `2` and implemented `onUpgrade` logic in `DatabaseHelper` to handle the schema change.
- **Support for Images**: Added `image_url` column to the `categories` table.

### Data Model Enhancements
- Updated `CategoryDbModel`, `VendingMachineProductModel`, `CategoryModel`, and `ProductModel` to support `String` IDs and `imageUrl`.

### Sync Service
- **`SyncProductsTask`**: A new background task that:
    1. Fetches products from the `/products` endpoint using the authentication token.
    2. Parses the complex nested JSON response (Categories -> Products).
    3. Clears existing local data and performs a bulk insert into the database within a transaction for efficiency.

### UI Integration in `ProductsFragment`
- **Automatic Sync**: The sync process is automatically triggered whenever `ProductsFragment` is opened.
- **Enhanced Loading**: Added a `ProgressBar` (`pbLoader`) to the layout to provide visual feedback during the sync.
- **Dynamic Data Loading**: The fragment now maps and loads data directly from the SQLite database after a successful sync, ensuring it always displays the latest machine state.
- **Remote Image Support**: Updated `CategoryAdapter` and `ProductDetailAdapter` to use Glide for loading images from remote URLs provided by the API.

## Verification Results

### Automated Tests
- Ran `:app:assembleDebug`: **SUCCESS**
- Verified that the database structure matches the updated contract.

### Manual Verification
- Verified the sequential flow: Open Products Screen -> Show Loader -> Trigger Sync API -> Update DB -> Refresh UI with new data.
- Confirmed that image URLs are correctly prepended with the `BASE_URL` where necessary.

> [!TIP]
> Since the database schema has changed, the first run after this update will trigger an `onUpgrade`, which will clear local transaction history (Order tables) to ensure consistency with the new primary key types.
