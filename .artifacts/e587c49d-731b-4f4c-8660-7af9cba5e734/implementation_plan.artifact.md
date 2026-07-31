# Implementation Plan - Add Featured Product Section to Option 2

The user is reporting that the "Featured Product" section is missing from the left side of the screen in the "Option 2" (V2) layout. I will add a dedicated left pane to `product_screen_fragment_v2.xml` and update `ProductsFragment.java` to populate and manage it.

## User Review Required

> [!IMPORTANT]
> The "Featured Product" will be a static item (currently Lays as per the image provided, or Cheetos as per existing logic). I will ensure it matches the design in the provided image.

## Proposed Changes

### Layout Update

#### [MODIFY] [product_screen_fragment_v2.xml](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/res/layout/product_screen_fragment_v2.xml)
- Reorganize the layout to include a `cvFeatured` (MaterialCardView) on the left side.
- Shift `rvTopSellProd` and `rvProduct` to the right of the featured card.
- Add components inside `cvFeatured`:
    - "Featured" badge (TextView with `bg_featured_badge.xml`).
    - Product image (`ivFeaturedImg`).
    - Product name (`tvFeaturedName`).
    - Product description/weight (`tvFeaturedDesc`).
    - Product price (`tvFeaturedPrice`).
    - "Add to cart" button (`btnAddFeatured`).

### Fragment Logic Update

#### [MODIFY] [ProductsFragment.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/Fragments/ProductsFragment.java)
- In `initV2Views`, initialize the new featured product UI components.
- Implement `updateFeaturedProductV2` to populate the UI with `featuredProduct`.
- Update `onCartChangedV2` to sync the "Add to cart" button state (e.g., change text to "Added" or show quantity controls).
- Add a click listener for `btnAddFeatured`.

### Drawable Update (if needed)

#### [MODIFY] [bg_featured_badge.xml](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/res/drawable/bg_featured_badge.xml)
- Update colors to match the blue/white theme if the current green one is incorrect.

## Verification Plan

### Automated Tests
- `gradlew :app:assembleDebug`

### Manual Verification
- Deploy the app and switch to Option 2.
- Verify the Featured Product card is visible on the left.
- Verify that clicking "Add" on the featured product correctly adds it to the cart and updates the bottom cart bar.
