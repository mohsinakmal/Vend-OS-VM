package com.linkitsoft.vend_di_gent.Fragments;

import static com.linkitsoft.vend_di_gent.Activities.MainActivity.navController;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.linkitsoft.vend_di_gent.Adapters.PaymentReceiptAdapter;
import com.linkitsoft.vend_di_gent.DbModels.OrderChild;
import com.linkitsoft.vend_di_gent.Helper.CommonUtils;
import com.linkitsoft.vend_di_gent.R;
import com.linkitsoft.vend_di_gent.Singleton.TemplateManager;
import com.linkitsoft.vend_di_gent.ViewModels.CartViewModel;
import com.linkitsoft.vend_di_gent.databinding.PaymentSuccessfulFragmentBinding;
import com.linkitsoft.vend_di_gent.Models.CartSummary;

import java.util.ArrayList;
import java.util.List;

public class PaymentSuccessfulFragment extends Fragment {

    static final long DISPENSE_COUNTDOWN_MS = 5000L;

    PaymentSuccessfulFragmentBinding bindingV2;

    CartViewModel cartViewModel;
    PaymentReceiptAdapter receiptAdapter;
    CountDownTimer dispenseCountDownTimer;

    boolean useTemplateV2;
    boolean navigationStarted;
    static final long DISPENSE_PROGRESS_DURATION = 5000L;

    ObjectAnimator dispenseAnimator;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        cartViewModel = new ViewModelProvider(requireActivity())
                .get(CartViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        useTemplateV2 = TemplateManager.getInstance().isOption2();

        if (useTemplateV2) {
            bindingV2 = PaymentSuccessfulFragmentBinding.inflate(inflater, container, false);

            initializeTemplateV2();
            return bindingV2.getRoot();
        }

        // V1 Work Commented Out
        /*
        initializeTemplateV1();
        return bindingV2.getRoot();
        */
        return null;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        observeCartSummary();
        startDispenseProgress(view);
    }

    /*
    // V1 Work Commented Out
    private void initializeTemplateV1() {
        if (bindingV2 == null) return;

        applyTemplateV1();
    }
    */

    private void initializeTemplateV2() {
        if (bindingV2 == null) return;

        receiptAdapter = new PaymentReceiptAdapter();

        bindingV2.rvPurchasedItems.setLayoutManager(new LinearLayoutManager(requireContext()));

        bindingV2.rvPurchasedItems.setAdapter(receiptAdapter);

    }

    private void startDispenseProgress(View root) {
        stopDispenseProgress();

        ProgressBar progressBar = root.findViewById(R.id.progressDispense);
        TextView progressPercent = root.findViewById(R.id.tvProgressPercent);
        TextView progressStatus = root.findViewById(R.id.tvProgressStatus);

        if (progressBar == null) {
            return;
        }

        navigationStarted = false;
        progressBar.setMax(100);
        progressBar.setProgress(0);

        dispenseAnimator = ObjectAnimator.ofInt(progressBar, "progress", 0, 100);

        dispenseAnimator.setDuration(
                DISPENSE_PROGRESS_DURATION
        );

        dispenseAnimator.setInterpolator(new LinearInterpolator());

        dispenseAnimator.addUpdateListener(animation -> {
            int progress = (int) animation.getAnimatedValue();
            if (progressPercent != null) {
                progressPercent.setText(progress + "%");
            }

            if (progressStatus != null) {
                if (progress < 35) {
                    progressStatus.setText("Initializing dispenser");
                } else if (progress < 75) {
                    progressStatus.setText("Preparing your products");
                } else if (progress < 100) {
                    progressStatus.setText("Almost ready");
                } else {
                    progressStatus.setText("Ready to dispense");
                }
            }
        });

        dispenseAnimator.addListener(new AnimatorListenerAdapter() {
            private boolean cancelled;

            @Override
            public void onAnimationCancel(@NonNull Animator animation) {
                        cancelled = true;
                    }
            @Override public void onAnimationEnd(@NonNull Animator animation) {
                        if (!cancelled) {
                            openDispenseScreen();
                        }
                   }
            }
        );

        dispenseAnimator.start();
    }

    private void openDispenseScreen() {
        if (navigationStarted || !isAdded() || getView() == null || !getViewLifecycleOwner().getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.STARTED)) {
            return;
        }

        if (navController.getCurrentDestination() == null || navController.getCurrentDestination().getId() != R.id.paymentSuccesfulFragment) {
            return;
        }

        navigationStarted = true;
        navController.navigate(R.id.dispenseFragment);
    }

    private void stopDispenseProgress() {
        if (dispenseAnimator != null) {
            dispenseAnimator.removeAllUpdateListeners();
            dispenseAnimator.cancel();
            dispenseAnimator = null;
        }
    }


    private void observeCartSummary() {
        cartViewModel.getCartSummary().observe(
                getViewLifecycleOwner(),
                summary -> {
                    if (summary == null) return;

                    if (useTemplateV2) {
                        updateTemplateV2(summary);
                    } else {

                    }
                }
        );

        cartViewModel.getCartItems().observe(getViewLifecycleOwner(), items -> {
            showPurchasedItems(items);
        });

    }



    private void updateTemplateV2(CartSummary summary) {
        if (bindingV2 == null) return;

        String total = "Total $ " + CommonUtils.formatTwoDecimal(summary.getTotalPrice());

        bindingV2.tvBottomTotal.setText(total);
    }


    private void cancelDispenseCountdown() {
        if (dispenseCountDownTimer != null) {
            dispenseCountDownTimer.cancel();
            dispenseCountDownTimer = null;
        }
    }


    /**
     * Call this after converting your actual cart items into ReceiptItemUi.
     */
    private void showPurchasedItems(List<OrderChild> items) {
        if (receiptAdapter == null) return;

        receiptAdapter.submitList(items == null ? new ArrayList<>()
                : new ArrayList<>(items));
    }

    /*
    // V1 Work Commented Out
    private void applyTemplateV1() {

    }
    */

    @Override
    public void onDestroyView() {
        cancelDispenseCountdown();

        if (bindingV2 != null) {
            bindingV2.rvPurchasedItems.setAdapter(null);
        }

        receiptAdapter = null;
        bindingV2 = null;

        super.onDestroyView();
    }
}