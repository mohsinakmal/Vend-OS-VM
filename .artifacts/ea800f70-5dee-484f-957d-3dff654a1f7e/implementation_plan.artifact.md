# Implementation Plan - Fix Missing Categories on Back Navigation

Fix the issue where categories are missing when returning from the cart screen by correcting the adapter data management and removing improper static state.

## User Review Required

> [!IMPORTANT]
> The `CategoryAdapter` was incorrectly using a `static` list, which could lead to data corruption or missing items when the view was destroyed and recreated. I am also ensuring that the adapter is explicitly updated with the latest category list every time the fragment becomes visible.

## Proposed Changes

### [CategoryAdapter.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/Adapters/CategoryAdapter.java)

- **Remove `static`**: Change `static List<CategoryDbModel> categoryList` to an instance variable `private final List<CategoryDbModel> categoryList`. This ensures each adapter instance manages its own data properly.

### [ProductsFragment.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/Fragments/ProductsFragment.java)

- **Force Data Update**: In `updateCategoryList()`, always call `categoryAdapter.setProducts(categories)` if the adapter already exists. This guarantees that the adapter is synchronized with the Activity-scoped ViewModel's data when returning from the cart.

## Verification Plan

### Automated Tests
- `gradle app:assembleDebug`

### Manual Verification
1. **Back Navigation**:
    - Open Products screen.
    - Go to Cart screen.
    - Click "Keep Shopping".
    - Verify that both categories and products are visible immediately.
2. **Session Reset**:
    - Verify that categories correctly refresh when a new session starts from the home screen.
