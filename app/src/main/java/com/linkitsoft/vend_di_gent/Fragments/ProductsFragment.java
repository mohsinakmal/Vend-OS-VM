package com.linkitsoft.vend_di_gent.Fragments;

import static com.linkitsoft.vend_di_gent.Activities.MainActivity.navController;

import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.linkitsoft.vend_di_gent.Adapters.CategoryAdapter;
import com.linkitsoft.vend_di_gent.Adapters.ProductDetailAdapter;
import com.linkitsoft.vend_di_gent.Constants.WebServiceConstants;
import com.linkitsoft.vend_di_gent.DbModels.CategoryDbModel;
import com.linkitsoft.vend_di_gent.DbModels.VendingMachineProductModel;
import com.linkitsoft.vend_di_gent.Helper.CommonUtils;
import com.linkitsoft.vend_di_gent.Helper.UIHelper;

import com.linkitsoft.vend_di_gent.R;
import com.linkitsoft.vend_di_gent.Singleton.CartManager;
import com.linkitsoft.vend_di_gent.Singleton.TemplateManager;
import com.linkitsoft.vend_di_gent.ViewModels.CartViewModel;
import com.linkitsoft.vend_di_gent.ViewModels.ProductViewModel;
import com.linkitsoft.vend_di_gent.databinding.ProductScreenFragmentBinding;

import java.util.ArrayList;
import java.util.List;

public class ProductsFragment extends Fragment implements CategoryAdapter.OnProductClickListener, ProductDetailAdapter.OnProductClickListener {

    ProductScreenFragmentBinding binding;
    ProductViewModel viewModel;
    CartViewModel cartViewModel;
    CategoryAdapter categoryAdapter;
    ProductDetailAdapter productDetailAdapter;
    VendingMachineProductModel featuredProduct;
    Handler bannerHandler;
    int currentBannerIndex = 0;
    List<String> currentBanners = new ArrayList<>();
    View productFragmentView;

    public static final String ARG_REFRESH_FROM_TAP_TO_ORDER =
            "refresh_from_tap_to_order";

    boolean shouldRefreshFromApi;
    View backBtn;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(ProductViewModel.class);
        cartViewModel = new ViewModelProvider(requireActivity()).get(CartViewModel.class);
        shouldRefreshFromApi = savedInstanceState == null && getArguments() != null && getArguments().getBoolean(ARG_REFRESH_FROM_TAP_TO_ORDER, false);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        if (TemplateManager.getInstance().isOption2()) {
            productFragmentView = inflater.inflate(R.layout.product_screen_fragment_v2, container, false);
            initV2Views(productFragmentView);
            clickListener();
            return productFragmentView;
        }
        // V1 Work Commented Out
        /*
        binding = ProductScreenFragmentBinding.inflate(inflater, container, false);
        initV1Views();
        return binding.getRoot();
        */
        return null; // Should not be reached with isOption2 forced
    }

    private void clickListener() {
        if (backBtn != null) {
            backBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if(productFragmentView.findViewById(R.id.ivCartIcon).getVisibility() == View.GONE){
                        navController.popBackStack();
                        return;
                    }
                    showRemoveConfirmation();
                }
            });
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel.loadData(shouldRefreshFromApi);
        shouldRefreshFromApi = false;
        setupObservers(view);
    }



    private void setupObservers(View root) {
        viewModel.getCategories().observe(getViewLifecycleOwner(), this::updateCategoryList);
        viewModel.getBanners().observe(getViewLifecycleOwner(), this::updateBanners);

        viewModel.getFilteredProducts().observe(
                getViewLifecycleOwner(),
                products -> {

                    if (products == null) {
                        return;
                    }

                    View featuredContainer = root.findViewById(TemplateManager.getInstance().isOption2() ? R.id.cvFeatured : R.id.cvProductDetail);

                    if (!products.isEmpty()) {
                        // Set this before setupProductList()
                        featuredProduct = products.get(0);

                        if (featuredContainer != null) {
                            featuredContainer.setVisibility(View.VISIBLE);
                        }

                        if (TemplateManager.getInstance().isOption2()) {
                            updateFeaturedProductV2(root);
                        } else {
                            // V1 Work Commented Out
                            // updateDetailPane(featuredProduct);
                        }
                    } else {
                        featuredProduct = null;

                        if (featuredContainer != null) {
                            featuredContainer.setVisibility(View.GONE);
                        }
                    }

                    // Call after featuredProduct has been updated
                    setupProductList(products);
                }
        );

        viewModel.getIsSyncing().observe(
                getViewLifecycleOwner(),
                isSyncing -> {
                    ShimmerFrameLayout shimmer = root.findViewById(R.id.shimmerView);

                    RecyclerView categoryList = root.findViewById(R.id.rvTopSellProd);
                    RecyclerView productList = root.findViewById(R.id.rvProduct);
                    View featuredContainer = root.findViewById(TemplateManager.getInstance().isOption2() ? R.id.cvFeatured : R.id.cvProductDetail);
                    boolean loading = Boolean.TRUE.equals(isSyncing);

                    if (shimmer != null) {
                        if (loading) {
                            shimmer.setVisibility(View.VISIBLE);
                            shimmer.startShimmer();
                        } else {
                            shimmer.stopShimmer();
                            shimmer.setVisibility(View.GONE);
                        }
                    }

                    if (categoryList != null) {
                        categoryList.setVisibility(loading ? View.INVISIBLE : View.VISIBLE);
                    }

                    if (productList != null) {
                        productList.setVisibility(loading ? View.INVISIBLE : View.VISIBLE);
                    }

                    if (loading && featuredContainer != null) {
                        featuredContainer.setVisibility(View.INVISIBLE);
                    } else if (!loading && featuredContainer != null) {
                        // Restore visibility based on featuredProduct presence
                        featuredContainer.setVisibility(featuredProduct != null ? View.VISIBLE : View.GONE);
                    }
                }
        );
        cartViewModel.getCartSummary().observe(getViewLifecycleOwner(),
                summary -> {
                    if (TemplateManager.getInstance().isOption2()) {
                        updateCartUIV2(root);
                    } else {
                        // V1 Work Commented Out
                        // updateCartUIV1();
                    }
                }
        );


    }

    /*
    // V1 Work Commented Out
    private void initV1Views() {
        binding.cvProductDetail.setVisibility(View.GONE);
        setupSearch(binding.searchEdt);
        binding.btProceedPay.setOnClickListener(v -> navController.navigate(R.id.cartFragment));
        binding.btnAddDetail.setOnClickListener(v -> {
            if (featuredProduct != null) {
                int currentCount = cartViewModel.getCartSummary().getValue() != null ? cartViewModel.getCartSummary().getValue().getTotalItems() : 0;
                if (cartViewModel.getProductQty(featuredProduct.getProductId()) == 0) {
                    cartViewModel.addToCart(featuredProduct, 1);
                    View targetView = binding.ivCartIconFloating;
                    if (targetView != null) {
                        if (currentCount == 0) {
                            // Force visibility of cart components immediately
                            binding.cartLayout.setVisibility(View.VISIBLE);
                            targetView.setVisibility(View.VISIBLE);
                            binding.tvCartCountFloating.setVisibility(View.VISIBLE);
                        }
                        UIHelper.animateFlyToCart(requireActivity(), binding.ivDetailImg, targetView, null);
                    }
                } else {
                    cartViewModel.addToCart(featuredProduct, 0);
                }
            }
        });
        applyTemplateV1();
    }
    */

    private void initV2Views(View view) {
        backBtn = view.findViewById(R.id.backBtn);
        View cvFeatured = view.findViewById(R.id.cvFeatured);
        if (cvFeatured != null) cvFeatured.setVisibility(View.GONE);
        setupSearch(view.findViewById(R.id.searchEdt));
        view.findViewById(R.id.btProceedPay).setOnClickListener(v -> navController.navigate(R.id.cartFragment));
        View cartBtn = view.findViewById(R.id.ivCartIcon);
        if (cartBtn != null)
            cartBtn.setOnClickListener(v -> navController.navigate(R.id.cartFragment));
        View logo = view.findViewById(R.id.ivLogo);
        if (logo != null) logo.setOnClickListener(v -> toggleTemplate());
    }

    private void updateCategoryList(List<CategoryDbModel> categories) {
        RecyclerView rv = TemplateManager.getInstance().isOption2()
                ? requireView().findViewById(R.id.rvTopSellProd)
                : null; // V1 Work Commented Out (binding.rvTopSellProd)

        if (rv == null || categories == null) {
            return;
        }

        if (categoryAdapter == null) {
            categoryAdapter = new CategoryAdapter(categories);
            categoryAdapter.setOnProductClickListener(this);
        } else {
            categoryAdapter.setProducts(categories);
        }

        if (rv.getLayoutManager() == null) {
            rv.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        }

        // Important: attach adapter to newly created RecyclerView
        rv.setAdapter(categoryAdapter);
    }

    private void setupProductList(List<VendingMachineProductModel> products) {
        RecyclerView rv = TemplateManager.getInstance().isOption2() ? requireView().findViewById(R.id.rvProduct) : null; // V1 Work Commented Out (binding.rvProduct)

        if (rv == null || products == null) {
            return;
        }

        if (productDetailAdapter == null) {
            productDetailAdapter = new ProductDetailAdapter(products);
            productDetailAdapter.setOnProductClickListener(this);

            productDetailAdapter.setOnProductActionListener(new ProductDetailAdapter.OnProductActionListener() {
                        @Override
                        public void onAddToCart(VendingMachineProductModel product, ImageView sourceView) {
                            int currentCount = cartViewModel.getCartSummary().getValue() != null ? cartViewModel.getCartSummary().getValue().getTotalItems() : 0;
                            cartViewModel.addToCart(product, 1);
                            
                            // Find target view (cart icon)
                            boolean isOption2 = TemplateManager.getInstance().isOption2();
                            View targetView = getView() != null ? getView().findViewById(isOption2 ? R.id.ivCartIcon : R.id.ivCartIconFloating) : null;
                            
                            if (targetView != null) {
                                if (currentCount == 0) {
                                    // Force visibility of cart components immediately so animation can find them
                                    if (isOption2) {
                                        View cartLayout = getView().findViewById(R.id.cvBottomCart);
                                        if (cartLayout != null) cartLayout.setVisibility(View.VISIBLE);
                                        targetView.setVisibility(View.VISIBLE);
                                        View badge = getView().findViewById(R.id.tvCartCountBadge);
                                        if (badge != null) badge.setVisibility(View.VISIBLE);
                                    } else {
                                        View cartLayout = getView().findViewById(R.id.cartLayout);
                                        if (cartLayout != null) cartLayout.setVisibility(View.VISIBLE);
                                        targetView.setVisibility(View.VISIBLE);
                                        View badge = getView().findViewById(R.id.tvCartCountFloating);
                                        if (badge != null) badge.setVisibility(View.VISIBLE);
                                    }
                                }
                                UIHelper.animateFlyToCart(requireActivity(), sourceView, targetView, null);
                            }
                        }

                        @Override
                        public void onUpdateQty(VendingMachineProductModel product, int newQty) {
                            cartViewModel.addToCart(product, newQty);
                        }

                        @Override
                        public int getProductQty(String productId) {
                            return cartViewModel.getProductQty(productId);
                        }
                    }
            );
        } else {
            productDetailAdapter.setProducts(products);
        }

        int spanCount = featuredProduct != null ? 3 : 4;
        
        // Always set a new LayoutManager to ensure proper alignment and constraints refresh
        rv.setLayoutManager(new GridLayoutManager(requireContext(), spanCount));
        
        rv.setHasFixedSize(true);
        rv.setAdapter(productDetailAdapter);
        
        // Force a layout request to fix alignment issues on first load
        rv.post(() -> {
            rv.requestLayout();
            if (productDetailAdapter != null) {
                productDetailAdapter.notifyDataSetChanged();
            }
        });
    }

    /*
    // V1 Work Commented Out
    private void updateCartUIV1() {
        if (binding == null) return;
        com.linkitsoft.vend_di_gent.Models.CartSummary summary = cartViewModel.getCartSummary().getValue();
        if (summary == null || summary.getTotalItems() == 0) {
            binding.cartLayout.setVisibility(View.GONE);
        } else {
            binding.cartLayout.setVisibility(View.VISIBLE);
            binding.tvCartCountFloating.setText(String.valueOf(summary.getTotalItems()));
            binding.tvPrice.setText("$" + CommonUtils.formatTwoDecimal(summary.getTotalPrice()));
        }
        if (featuredProduct != null) {
            binding.btnAddDetail.setText(cartViewModel.getProductQty(featuredProduct.getProductId()) > 0 ? "Added" : "+Add to Cart");
        }
    }
    */

    private void updateCartUIV2(View root) {
        com.linkitsoft.vend_di_gent.Models.CartSummary summary = cartViewModel.getCartSummary().getValue();
        if (summary == null || root == null) return;

        View cartLayout = root.findViewById(R.id.cvBottomCart);
        View cartIcon = root.findViewById(R.id.ivCartIcon);
        TextView tvPrice = root.findViewById(R.id.tvPrice);
        TextView tvBadge = root.findViewById(R.id.tvCartCountBadge);
        TextView tvItemQty = root.findViewById(R.id.tvItemQuantity);
        TextView tvItemQuantity = root.findViewById(R.id.tvItemQuantity);

        if (summary.getTotalItems() == 0) {
            if (cartLayout != null) cartLayout.setVisibility(View.GONE);
            if (cartIcon != null) cartIcon.setVisibility(View.GONE);
            if (tvBadge != null) tvBadge.setVisibility(View.GONE);
            if (tvItemQuantity != null) tvItemQuantity.setVisibility(View.GONE);
        } else {
            if (cartLayout != null) cartLayout.setVisibility(View.VISIBLE);
            if (cartIcon != null) cartIcon.setVisibility(View.VISIBLE);
            if (tvBadge != null) {
                tvBadge.setVisibility(View.VISIBLE);
                tvBadge.setText(String.valueOf(summary.getTotalItems()));
            }
            if (tvItemQty != null) {
                String itemText = summary.getTotalItems() == 1 ? "1 item" : summary.getTotalItems() + " items";
                tvItemQty.setText(itemText);
            }
            if (tvPrice != null)
                tvPrice.setText("$ " + CommonUtils.formatTwoDecimal(summary.getTotalPrice()));
            if (tvItemQuantity != null) {
                tvItemQuantity.setVisibility(View.VISIBLE);
                tvItemQuantity.setText(summary.getTotalItems() + " item");
            }
        }

        if (featuredProduct != null) {
            android.widget.Button btnAdd = root.findViewById(R.id.btnAddFeatured);
            if (btnAdd != null)
                btnAdd.setText(cartViewModel.getProductQty(featuredProduct.getProductId()) > 0 ? "Added" : "+ Add to cart");
        }
    }

    private void updateFeaturedProductV2(View root) {
        if (featuredProduct == null || root == null) return;
        ((TextView) root.findViewById(R.id.tvFeaturedName)).setText(featuredProduct.getName());
        ((TextView) root.findViewById(R.id.tvFeaturedDesc)).setText(featuredProduct.getDescription());
        ((TextView) root.findViewById(R.id.tvFeaturedPrice)).setText("$ " + CommonUtils.formatTwoDecimal(featuredProduct.getPrice()));

        ImageView ivImg = root.findViewById(R.id.ivFeaturedImg);
        if (featuredProduct.getImageUrl() != null) {
            String url = featuredProduct.getImageUrl().startsWith("http") ? featuredProduct.getImageUrl() : WebServiceConstants.BASE_URL + featuredProduct.getImageUrl();
            com.bumptech.glide.Glide.with(this).load(url).placeholder(R.drawable.lays_prod).into(ivImg);
        }

        root.findViewById(R.id.btnAddFeatured).setOnClickListener(v -> {
            if (cartViewModel.getProductQty(featuredProduct.getProductId()) == 0) {
                int currentCount = cartViewModel.getCartSummary().getValue() != null ? cartViewModel.getCartSummary().getValue().getTotalItems() : 0;
                cartViewModel.addToCart(featuredProduct, 1);
                
                View targetView = root.findViewById(R.id.ivCartIcon);
                if (targetView != null) {
                    if (currentCount == 0) {
                        // Force visibility of cart components immediately
                        View cartLayout = root.findViewById(R.id.cvBottomCart);
                        if (cartLayout != null) cartLayout.setVisibility(View.VISIBLE);
                        targetView.setVisibility(View.VISIBLE);
                        View badge = root.findViewById(R.id.tvCartCountBadge);
                        if (badge != null) badge.setVisibility(View.VISIBLE);
                    }
                    UIHelper.animateFlyToCart(requireActivity(), ivImg, targetView, null);
                }
            } else {
                cartViewModel.addToCart(featuredProduct, 0);
            }
        });


    }

    private void showRemoveConfirmation() {
        UIHelper.showConfirmationDialog(
                requireContext(),
                "Remove Item",
                getString(R.string.are_you_sure_you_want_to_go_back),
                0,
                new UIHelper.OnDialog() {
                    @Override
                    public void onYes() {
                        CartManager.clearCart(getContext());
                        UIHelper.dismissProcessDialog();
                        navController.popBackStack();
                    }

                    @Override
                    public void onNo() {
                        UIHelper.dismissProcessDialog();
                    }
                }
        );
    }


    private void updateBanners(List<String> bannerUrls) {
        if (bannerUrls == null || bannerUrls.isEmpty()) return;
        currentBanners = bannerUrls;
        currentBannerIndex = 0;
        showBanner(currentBannerIndex);

        if (bannerUrls.size() > 1) {
            startBannerCarousel();
        } else {
            stopBannerCarousel();
        }
    }

    private void showBanner(int index) {
        if (getView() == null || currentBanners.isEmpty() || index >= currentBanners.size()) return;
        ImageView ivBanner = getView().findViewById(R.id.ivBanner);
        if (ivBanner == null) return;

        String url = currentBanners.get(index);
        Glide.with(this)
                .load(url)
                .into(ivBanner);
    }

    private void startBannerCarousel() {
        if (bannerHandler == null) {
            bannerHandler = new android.os.Handler(android.os.Looper.getMainLooper());
        }
        stopBannerCarousel();
        bannerHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (currentBanners.size() > 1) {
                    currentBannerIndex = (currentBannerIndex + 1) % currentBanners.size();
                    showBanner(currentBannerIndex);
                    bannerHandler.postDelayed(this, 5000); // Switch every 5 seconds
                }
            }
        }, 5000);
    }

    private void stopBannerCarousel() {
        if (bannerHandler != null) {
            bannerHandler.removeCallbacksAndMessages(null);
        }
    }

    /*
    // V1 Work Commented Out
    private void updateDetailPane(VendingMachineProductModel product) {
        if (binding == null) return;
        binding.tvDetailName.setText(product.getName());
        binding.tvDetailPrice.setText("$" + CommonUtils.formatTwoDecimal(product.getPrice()));
        if (product.getImageUrl() != null) {
            String url = product.getImageUrl().startsWith("http") ? product.getImageUrl() : WebServiceConstants.BASE_URL + product.getImageUrl();
            com.bumptech.glide.Glide.with(this).load(url).placeholder(R.drawable.yum_prod).into(binding.ivDetailImg);
        }
        binding.btnAddDetail.setText(cartViewModel.getProductQty(product.getProductId()) > 0 ? "Added" : "+Add to Cart");
    }
    */

    private void setupSearch(View searchEdtView) {
        if (!(searchEdtView instanceof EditText)) return;
        ((EditText) searchEdtView).addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                viewModel.filterProducts(s.toString().trim());
            }
        });
    }

    private void toggleTemplate() {
        /*
        // V1 Work Commented Out
        TemplateManager tm = TemplateManager.getInstance();
        tm.setCurrentTemplate(tm.isOption1() ? TemplateManager.UITemplate.OPTION_2 : TemplateManager.UITemplate.OPTION_1);
        navController.navigate(navController.getCurrentDestination().getId());
        */
    }

    /*
    // V1 Work Commented Out
    private void applyTemplateV1() {
        if (binding == null) return;
        boolean isOpt1 = TemplateManager.getInstance().isOption1();
        binding.btProceedPay.setBackgroundResource(isOpt1 ? R.drawable.bg_tap_button_opt2 : R.drawable.bg_tap_button_opt1);
        binding.btnAddDetail.setBackgroundResource(isOpt1 ? R.drawable.bg_tap_button_opt1 : R.drawable.bg_tap_button_opt2);
    }
    */

    @Override
    public void onCategoryClick(CategoryDbModel category, int position) {
        viewModel.selectCategory(position);
    }

    @Override
    public void onProductClick(VendingMachineProductModel product, int position) {
        featuredProduct = product;
        if (TemplateManager.getInstance().isOption2()) updateFeaturedProductV2(getView());
        else {
            // V1 Work Commented Out
            // updateDetailPane(product);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        stopBannerCarousel();
    }

    @Override
    public void onResume() {
        super.onResume();
        cartViewModel.refreshCart();
        if (productDetailAdapter != null) productDetailAdapter.notifyDataSetChanged();

        // Refresh featured product UI
        if (featuredProduct != null) {
            if (TemplateManager.getInstance().isOption2()) updateFeaturedProductV2(getView());
            else {
                // V1 Work Commented Out
                // updateDetailPane(featuredProduct);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
