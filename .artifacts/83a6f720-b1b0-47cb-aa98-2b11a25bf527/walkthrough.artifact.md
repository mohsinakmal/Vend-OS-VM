# Walkthrough: Diagnostic Logging for `getProductsByCategoryId`

I have added detailed diagnostic logging and temporarily relaxed the product query to investigate why no products are being returned for categories.

## Changes Made

### Component: Database Logic
#### [MODIFY] [VendingDatabase.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/SqlLiteDb/VendingDatabase.java)
- **Diagnostic Logs**: Added `Log.d` statements to output:
    - The `categoryId` currently being queried.
    - Total products in the `vending_machine_products` table.
    - Count of products matching the `categoryId` (ignoring all other filters).
    - Result count from the actual grouped query.
- **Relaxed Filters**: Temporarily removed `is_active = 1` and `is_deleted = 0` from the query within `getProductsByCategoryId` to see if those status flags were hiding the data.

## Next Steps
1.  **Run the application.**
2.  **Filter Logcat** by the tag `VendingDatabase`.
3.  **Check the output** for lines starting with `getProductsByCategoryId called for categoryId`.
4.  **Review the counts** printed to determine if the issue is a `categoryId` mismatch or if the products are missing from the table entirely.
