# Implementation Plan - Cart Navigation and Selection Fixes

This plan addresses two issues: automatic navigation back from an empty cart and fixing "stuck" product selections in the grid.

## Proposed Changes

### [Component Name] Cart Management

#### [MODIFY] [CartFragment.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/Fragments/CartFragment.java)
- Update `onCartUpdated()` to check if the cart is empty.
- If `CartManager.getSelectedProducts().isEmpty()`, trigger `navController.popBackStack()` to return to the Products screen.

### [Component Name] Product Selection

#### [MODIFY] [ProductDetailAdapter.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/Adapters/ProductDetailAdapter.java)
- Fix the icon toggle logic in `bind()`.
- Ensure `incrementImg.setImageResource()` is used consistently for both "selected" and "unselected" states.
- Avoid mixing `setImageResource` and `setBackgroundResource` on the same view as it leads to visual artifacts where the previous icon persists.

### [Component Name] UI Synchronization

#### [MODIFY] [ProductsFragment.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/Fragments/ProductsFragment.java)
- Implement `onResume()` to refresh the product grid and cart summary.
- This ensures that any changes made in the `CartFragment` (like removing items) are reflected in the `ProductsFragment` UI when navigating back.

## Verification Plan

### Automated Tests
- Run `:app:assembleDebug` to ensure no compilation errors.

### Manual Verification
1.  **Empty Cart Navigation**:
    - Add items to the cart.
    - Go to the Cart screen.
    - Remove all items one by one.
    - Verify the app automatically navigates back to the Products screen when the last item is removed.
2.  **Product Selection**:
    - Select and unselect multiple products in the grid.
    - Verify the "plus" and "tick" icons update correctly every time without getting "stuck".
3.  **UI Sync**:
    - Add items to the cart.
    - Remove some items in the Cart screen.
    - Navigate back manually or via empty cart.
    - Verify the Products grid and floating cart bar correctly reflect the updated quantities.
