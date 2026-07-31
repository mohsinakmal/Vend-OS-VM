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

import com.linkitsoft.vend_di_gent.Helper.CommonUtils;
import com.linkitsoft.vend_di_gent.Helper.UIHelper;
import com.linkitsoft.vend_di_gent.R;
import com.linkitsoft.vend_di_gent.Singleton.TemplateManager;
import com.linkitsoft.vend_di_gent.ViewModels.CartViewModel;
import com.linkitsoft.vend_di_gent.databinding.PaymentFragmentBinding;

public class PaymentFragment extends Fragment {

    PaymentFragmentBinding binding;
    CartViewModel cartViewModel;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        cartViewModel = new ViewModelProvider(this).get(CartViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        if (TemplateManager.getInstance().isOption2()) {
            View view = inflater.inflate(R.layout.payment_fragment_v2, container, false);
            initV2Views(view);
            return view;
        }
        // V1 Work Commented Out
        /*
        binding = PaymentFragmentBinding.inflate(inflater, container, false);
        initV1Views();
        return binding.getRoot();
        */
        return null;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupObservers(view);
        simulatePayment();
    }

    private void setupObservers(View root) {
        cartViewModel.getCartSummary().observe(getViewLifecycleOwner(), summary -> {
            if (TemplateManager.getInstance().isOption2()) {
                updateV2Prices(root);
            } else {
                // V1 Work Commented Out
                // updateV1Prices();
            }
        });
    }

    /*
    // V1 Work Commented Out
    private void initV1Views() {
        binding.backBtn.setOnClickListener(v -> handleBackPress());
        binding.btProceedPay.setOnClickListener(v -> simulatePayment());
        applyTemplateV1();
    }
    */

    private void initV2Views(View view) {
        view.findViewById(R.id.backBtn).setOnClickListener(v -> navController.popBackStack());
    }

    /*
    // V1 Work Commented Out
    private void updateV1Prices() {
        if (binding == null) return;
        com.linkitsoft.vend_di_gent.Models.CartSummary summary = cartViewModel.getCartSummary().getValue();
        if (summary != null) {
            binding.tvTotalPrice.setText("$ " + CommonUtils.formatTwoDecimal(summary.getTotalPrice()));
        }
    }
    */

    private void handleBackPress() {
        cancelPaymentTimer();
        UIHelper.dismissProcessDialog();
        navController.popBackStack();
    }

    private void updateV2Prices(View root) {
        if (root == null) return;
        com.linkitsoft.vend_di_gent.Models.CartSummary summary = cartViewModel.getCartSummary().getValue();
        if (summary != null) {
            String priceStr = "$ " + CommonUtils.formatTwoDecimal(summary.getTotalPrice());
            TextView tvPrice = root.findViewById(R.id.tvTotalPrice);
            TextView tvBottomTotal = root.findViewById(R.id.tvBottomTotal);
            TextView tvBadge = root.findViewById(R.id.tvBadge);
            
            if (tvPrice != null) tvPrice.setText(priceStr);
            if (tvBottomTotal != null) tvBottomTotal.setText(priceStr);
            if (tvBadge != null) tvBadge.setText(String.valueOf(summary.getTotalItems()));
        }
    }

    private void simulatePayment() {
        cancelPaymentTimer();

        paymentHandler.postDelayed(
                paymentRunnable,
                PAYMENT_DELAY_MS
        );
    }

    private void cancelPaymentTimer() {
        paymentHandler.removeCallbacks(paymentRunnable);
    }

    /*
    // V1 Work Commented Out
    private void applyTemplateV1() {
        if (binding == null) return;
        TemplateManager tm = TemplateManager.getInstance();
        int primaryColor = getResources().getColor(tm.isOption1() ? R.color.opt1_primary : R.color.opt2_primary);
        binding.btProceedPay.setBackgroundResource(tm.isOption1() ? R.drawable.bg_tap_button_opt1 : R.drawable.bg_tap_button_opt2);
        binding.tvSelectPayment.setTextColor(primaryColor);
        binding.tvTotal.setTextColor(primaryColor);
    }
    */

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }

    private static final long PAYMENT_DELAY_MS = 5000L;

    private final Handler paymentHandler =
            new Handler(Looper.getMainLooper());

    private final Runnable paymentRunnable = () -> {
        if (!isAdded() || getView() == null) {
            return;
        }

        if (navController.getCurrentDestination() == null ||
                navController.getCurrentDestination().getId() != R.id.paymentFragment) {
            return;
        }

        UIHelper.dismissProcessDialog();
        navController.navigate(R.id.paymentSuccesfulFragment);
    };
}
