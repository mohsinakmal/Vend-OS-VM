# Implementation Plan - Fix NullPointerException in ProductsFragment

The application is crashing with a `NullPointerException` when a category is clicked in `ProductsFragment` while using the "Option 2" UI template. This is because the code attempts to access `binding.rvProduct`, but `binding` is null when the fragment is in V2 mode.

## User Review Required

> [!IMPORTANT]
> The fix involves adding null checks and ensuring that views are accessed correctly regardless of the active UI template (Option 1 or Option 2).

## Proposed Changes

### [Component Name] :app

#### [MODIFY] [ProductsFragment.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/Fragments/ProductsFragment.java)

- Add a field `rvProductGrid` to store the product `RecyclerView` reference.
- Initialize `rvProductGrid` in `setupProductsRecycler`.
- Update `onCategoryClick` to use `rvProductGrid` instead of `binding.rvProduct`.
- Add a null check for `binding` in `onCartChanged` for the V1 path.

#### [MODIFY] [CartFragment.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/Fragments/CartFragment.java)

- Remove unused import of `ProductScreenFragmentBinding`.

## Verification Plan

### Automated Tests
- I will perform a build to ensure no syntax errors were introduced.

### Manual Verification
1. Launch the app.
2. Switch to "Option 2" template (if not already active).
3. Navigate to the Products screen.
4. Click on different categories.
5. Verify that the app no longer crashes and the product list updates correctly.
