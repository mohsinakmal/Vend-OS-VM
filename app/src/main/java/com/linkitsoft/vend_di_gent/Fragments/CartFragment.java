package com.linkitsoft.vend_di_gent.Fragments;

import static com.linkitsoft.vend_di_gent.Activities.MainActivity.navController;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.linkitsoft.vend_di_gent.Adapters.CartAdapter;
import com.linkitsoft.vend_di_gent.Adapters.RecommendedProductAdapter;
import com.linkitsoft.vend_di_gent.DbModels.OrderChild;
import com.linkitsoft.vend_di_gent.DbModels.VendingMachineProductModel;
import com.linkitsoft.vend_di_gent.Fragments.Base.BaseFragment;
import com.linkitsoft.vend_di_gent.Helper.CommonUtils;
import com.linkitsoft.vend_di_gent.Helper.UIHelper;
import com.linkitsoft.vend_di_gent.R;
import com.linkitsoft.vend_di_gent.Singleton.TemplateManager;
import com.linkitsoft.vend_di_gent.ViewModels.CartViewModel;
import com.linkitsoft.vend_di_gent.databinding.CartFragmentBinding;

import java.util.ArrayList;
import java.util.List;

public class CartFragment extends Fragment implements CartAdapter.OnCartUpdatedListener {

    CartFragmentBinding binding;
    CartViewModel viewModel;
    CartAdapter cartAdapter;
    final List<OrderChild> cartItems = new ArrayList<>();
    List<VendingMachineProductModel> vendingMachineProductModels;
    RecommendedProductAdapter recommendedProductAdapter;

    int RECOMMENDED_PAGE_SIZE = 3;
    long AUTO_SCROLL_DELAY = 4_000L;
    Handler autoScrollHandler = new Handler(Looper.getMainLooper());
    RecyclerView rvRecommended;
    Runnable recommendedScrollTask;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(CartViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        if (TemplateManager.getInstance().isOption2()) {
            View view = inflater.inflate(R.layout.cart_fragment_v2, container, false);
            initV2Views(view);
            return view;
        }
        // V1 Work Commented Out
        /*
        binding = CartFragmentBinding.inflate(inflater, container, false);
        initV1Views();
        return binding.getRoot();
        */
        return null;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupObservers(view);
        viewModel.refreshCart();
    }

    private void setupObservers(View root) {
        viewModel.getCartItems().observe(getViewLifecycleOwner(), items -> {
            cartItems.clear();
            cartItems.addAll(items);
            if (cartAdapter != null) cartAdapter.notifyDataSetChanged();
            if (items.isEmpty()) navController.popBackStack();
        });
        viewModel.getCartSummary().observe(getViewLifecycleOwner(), summary -> {
            if (TemplateManager.getInstance().isOption2()) updateV2Prices(root);
            else {
                // V1 Work Commented Out
                // updateV1Prices();
            }
        });
    }


    /*
    // V1 Work Commented Out
    private void initV1Views() {
        binding.backBtn.setOnClickListener(v -> navController.popBackStack());
        binding.btRestart.setOnClickListener(v -> navController.popBackStack());
        binding.btCheckout.setOnClickListener(v -> navController.navigate(R.id.paymentFragment));
        
        cartAdapter = new CartAdapter(cartItems);
        cartAdapter.setOnCartUpdatedListener(this);
        binding.rvCart.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCart.setAdapter(cartAdapter);
        
        applyTemplateV1();
    }
    */

    private void initV2Views(View view) {
        vendingMachineProductModels = new ArrayList<>();
        cartAdapter = new CartAdapter(cartItems);
        cartAdapter.setOnCartUpdatedListener(this);
        RecyclerView rv = view.findViewById(R.id.rvCart);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(cartAdapter);
        setupRecommendedProducts(view);
        view.findViewById(R.id.btRestart).setOnClickListener(v -> navController.popBackStack());
        view.findViewById(R.id.btCheckout).setOnClickListener(v -> navController.navigate(R.id.paymentFragment));
    }

    /*
    // V1 Work Commented Out
    private void updateV1Prices() {
        if (binding == null) return;
        com.linkitsoft.vend_di_gent.Models.CartSummary summary = viewModel.getCartSummary().getValue();
        if (summary != null) {
            binding.tvTotalPrice.setText("$ " + CommonUtils.formatTwoDecimal(summary.getTotalPrice()));
        }
    }
    */

    private void updateV2Prices(View root) {
        if (root == null) return;
        com.linkitsoft.vend_di_gent.Models.CartSummary summary = viewModel.getCartSummary().getValue();
        if (summary != null) {
            TextView tvTotal = root.findViewById(R.id.tvTotalPrice);
            TextView tvSub = root.findViewById(R.id.tvSubtotal);
            String price = "$" + CommonUtils.formatTwoDecimal(summary.getTotalPrice());
            if (tvTotal != null) tvTotal.setText(price);
            if (tvSub != null) tvSub.setText(price);
        }
    }

    /*
    // V1 Work Commented Out
    private void applyTemplateV1() {
        if (binding == null) return;
        boolean isOpt1 = TemplateManager.getInstance().isOption1();
        int primaryColor = getResources().getColor(isOpt1 ? R.color.opt1_primary : R.color.opt2_primary);
        binding.btCheckout.setBackgroundResource(isOpt1 ? R.drawable.bg_tap_button_opt1 : R.drawable.bg_tap_button_opt2);
        binding.btRestart.setBackgroundResource(isOpt1 ? R.drawable.bg_tap_button_opt1 : R.drawable.bg_tap_button_opt2);
        binding.tvCart.setTextColor(primaryColor);
        binding.tvTotal.setTextColor(primaryColor);
    }
    */

    @Override
    public void onIncrement(OrderChild orderChild, int position) {
        viewModel.updateQty(orderChild, orderChild.getSelectedQty() + 1);
    }

    @Override
    public void onDecrement(OrderChild orderChild, int position) {
        if (cartItems.size() == 1 && orderChild.getSelectedQty() == 1) {
            showRemoveConfirmation(orderChild);
        } else {
            viewModel.updateQty(orderChild, orderChild.getSelectedQty() - 1);
        }
    }

    @Override
    public void onRemove(OrderChild orderChild, int position) {
        if (cartItems.size() == 1) {
            showRemoveConfirmation(orderChild);
        } else {
            viewModel.updateQty(orderChild, 0);
        }
    }

    private void showRemoveConfirmation(OrderChild orderChild) {
        UIHelper.showConfirmationDialog(
                requireContext(),
                "Remove Item",
                getString(R.string.are_you_sure_you_want_to_cancel_order),
                0,
                new UIHelper.OnDialog() {
                    @Override
                    public void onYes() {
                        viewModel.updateQty(orderChild, 0);
                        UIHelper.dismissProcessDialog();
                    }

                    @Override
                    public void onNo() {
                        UIHelper.dismissProcessDialog();
                    }
                }
        );
    }

    private void setupRecommendedProducts(View root) {
        rvRecommended = root.findViewById(R.id.rvRecommended);

        if (rvRecommended == null) {
            return;
        }

        vendingMachineProductModels.clear();
        vendingMachineProductModels.add(new VendingMachineProductModel("Diet Coke", "330ml", 290.00, R.drawable.diet_coke_prod));
        vendingMachineProductModels.add(new VendingMachineProductModel("Orange Juice", "330ml", 290.00, R.drawable.orange_juice_prod));
        vendingMachineProductModels.add(new VendingMachineProductModel("Fresh Orange Juice", "330ml", 290.00, R.drawable.orange_juice_prod));
        vendingMachineProductModels.add(new VendingMachineProductModel("Coca Cola", "330ml", 250.00, R.drawable.diet_coke_prod));
        vendingMachineProductModels.add(new VendingMachineProductModel("Apple Juice", "330ml", 280.00, R.drawable.orange_juice_prod));
        vendingMachineProductModels.add(new VendingMachineProductModel("Diet Cola", "330ml", 260.00, R.drawable.diet_coke_prod));
        vendingMachineProductModels.add(new VendingMachineProductModel("Mango Juice", "330ml", 300.00, R.drawable.orange_juice_prod));
        vendingMachineProductModels.add(new VendingMachineProductModel("Zero Cola", "330ml", 270.00, R.drawable.diet_coke_prod));
        vendingMachineProductModels.add(new VendingMachineProductModel("Fruit Juice", "330ml", 310.00, R.drawable.orange_juice_prod));
        vendingMachineProductModels.add(new VendingMachineProductModel("Classic Cola", "330ml", 240.00, R.drawable.diet_coke_prod));
        vendingMachineProductModels.add(new VendingMachineProductModel("Orange Drink", "330ml", 275.00, R.drawable.orange_juice_prod));
        vendingMachineProductModels.add(new VendingMachineProductModel("Cola Light", "330ml", 265.00, R.drawable.diet_coke_prod));
        recommendedProductAdapter = new RecommendedProductAdapter(vendingMachineProductModels);
        recommendedProductAdapter.setOnRecommendedProductListener((product, position) -> {
                    // Add recommended product to cart here.
                }
        );

        rvRecommended.setLayoutManager(new LinearLayoutManager(requireContext(),
                LinearLayoutManager.HORIZONTAL, false)
        );

        rvRecommended.setHasFixedSize(true);
        rvRecommended.setAdapter(recommendedProductAdapter);
    }


    private void startRecommendedAutoScroll() {
        stopRecommendedAutoScroll();

        if (rvRecommended == null || recommendedProductAdapter == null || recommendedProductAdapter.getItemCount() <= RECOMMENDED_PAGE_SIZE) {
            return;
        }

        recommendedScrollTask = new Runnable() {
            @Override
            public void run() {
                if (!isAdded() || rvRecommended == null) {
                    return;
                }

                RecyclerView.LayoutManager manager = rvRecommended.getLayoutManager();

                if (!(manager instanceof LinearLayoutManager)) {
                    return;
                }

                LinearLayoutManager layoutManager = (LinearLayoutManager) manager;

                int itemCount = recommendedProductAdapter.getItemCount();

                int currentPosition = layoutManager.findFirstVisibleItemPosition();

                if (currentPosition == RecyclerView.NO_POSITION) {
                    currentPosition = 0;
                }

                int nextPosition = currentPosition + RECOMMENDED_PAGE_SIZE;

                if (nextPosition >= itemCount) {
                    nextPosition = 0;
                }

                rvRecommended.smoothScrollToPosition(nextPosition);

                autoScrollHandler.postDelayed(this, AUTO_SCROLL_DELAY);
            }
        };

        autoScrollHandler.postDelayed(recommendedScrollTask, AUTO_SCROLL_DELAY);
    }

    private void stopRecommendedAutoScroll() {
        if (recommendedScrollTask != null) {
            autoScrollHandler.removeCallbacks(recommendedScrollTask);

            recommendedScrollTask = null;
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        startRecommendedAutoScroll();
    }

    @Override
    public void onStop() {
        stopRecommendedAutoScroll();
        super.onStop();
    }

    @Override
    public void onDestroyView() {
        stopRecommendedAutoScroll();

        if (rvRecommended != null) {
            rvRecommended.setAdapter(null);
        }

        rvRecommended = null;
        recommendedProductAdapter = null;
        binding = null;

        super.onDestroyView();
    }
}
