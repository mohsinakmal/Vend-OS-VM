# Implementation Plan - UI Fidelity & Interaction Refinement

Refine the Product screen to match the high-fidelity UI requirements, focusing on the decoupled featured section, interactive grid items, and polished bottom navigation.

## Proposed Changes

### 1. Static Featured Section
- [MODIFY] [ProductsFragment.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/Fragments/ProductsFragment.java):
    - Ensure the left pane (Featured Section) displays a single fixed product.
    - Remove the listener logic that updates the featured section when a grid item is clicked.
- [MODIFY] [product_screen_fragment.xml](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/res/layout/product_screen_fragment.xml):
    - Adjust the "Featured" badge style to a clean, rounded pill with a white background.
    - Improve vertical spacing and alignment of elements (Star, Product, Price, Add to Cart).

### 2. Grid Item "Tick" Interaction
- [MODIFY] [ProductDetailAdapter.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/Adapters/ProductDetailAdapter.java):
    - Implement logic to toggle the icon from `+` to `✓` when the item is added to the cart.
    - Set the button color to brand green (`#77B82A`) for both states.
- [MODIFY] [rv_product_item.xml](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/res/layout/rv_product_item.xml):
    - Refine the alignment of product name and price.
    - Set product name color to dark grey (`#333333`) and price to green (`#77B82A`).

### 3. Bottom Bar & Typography
- [MODIFY] [product_screen_fragment.xml](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/res/layout/product_screen_fragment.xml):
    - **Cart Badge**: Position the green quantity circle correctly.
    - **Colors**: Set the Total price text to **Bold Brand Green (`#77B82A`)**.
    - **Fonts**: Ensure `Inter Bold` (or closest available like `poppins_bold`) is used for the price.

## Verification Plan

### Manual Verification
- Deploy to device:
    - Confirm the left pane stays static.
    - Verify the `+` to `✓` transition in the grid.
    - Check the bottom bar for bold green price and correct quantity badge alignment.
