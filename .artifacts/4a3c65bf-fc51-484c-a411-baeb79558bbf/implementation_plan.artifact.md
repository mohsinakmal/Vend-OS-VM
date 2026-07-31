# Implementation Plan - Add Featured Product Pane and Improve Selection Border in Option 2

The user is reporting that the Option 2 layout is missing the "Featured Product" pane on the left and that the product selection border is not prominent enough on tablet devices.

## User Review Required

> [!IMPORTANT]
> This change will shift the product grid to the right in Option 2 to accommodate the new Featured Product pane on the left.

## Proposed Changes

### Layouts

#### [MODIFY] [product_screen_fragment_v2.xml](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/res/layout/product_screen_fragment_v2.xml)
- Implement a split-pane layout using a `ConstraintLayout` container for the featured product and the recycler.
- Add `cvFeatured` (MaterialCardView) with a "Featured" badge, product image, name, description, price, and an "Add to Cart" button.
- Adjust `rvProduct` constraints to occupy the right 68% of the space.

#### [MODIFY] [rv_product_item_v2.xml](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/res/layout/rv_product_item_v2.xml)
- Increase `app:strokeWidth` to `2.5dp` to make the selection border more visible on tablets.
- Update `mainCv` padding if necessary to accommodate the thicker stroke.

### Java Implementation

#### [MODIFY] [ProductsFragment.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/Fragments/ProductsFragment.java)
- Refactor `updateDetailPane` to support both Option 1 (via View Binding) and Option 2 (via manual view finding).
- Update `initV2Views` to initialize the featured product views and set up the click listener for the featured "Add" button.
- Ensure `onCartChanged` and `onCartChangedV2` correctly sync the featured product's button state.

#### [MODIFY] [ProductDetailAdapter.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/Adapters/ProductDetailAdapter.java)
- Ensure `mainCv.setSelected(true)` is consistently called.
- (Optional) Programmatically increase stroke width when selected for extra prominence.

## Verification Plan

### Manual Verification
- Deploy to a tablet emulator/device.
- Verify that the Featured Product pane appears on the left in Option 2.
- Verify that clicking "Add" on the featured product adds it to the cart and updates the button text to "Added".
- Verify that items in the grid show a thick blue border when their quantity is greater than 0.
- Verify that the layout remains responsive and looks good in both Option 1 and Option 2.
