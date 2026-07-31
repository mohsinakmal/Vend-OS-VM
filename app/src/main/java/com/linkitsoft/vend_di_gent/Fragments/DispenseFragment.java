package com.linkitsoft.vend_di_gent.Fragments;

import static com.linkitsoft.vend_di_gent.Activities.MainActivity.navController;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.BASE_URL;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavOptions;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.linkitsoft.vend_di_gent.Adapters.DispenseSummaryAdapter;
import com.linkitsoft.vend_di_gent.DbModels.OrderChild;
import com.linkitsoft.vend_di_gent.DbModels.OrderMaster;
import com.linkitsoft.vend_di_gent.Helper.CommonUtils;
import com.linkitsoft.vend_di_gent.R;
import com.linkitsoft.vend_di_gent.Service.SendOrderTask;
import com.linkitsoft.vend_di_gent.Singleton.CartManager;
import com.linkitsoft.vend_di_gent.Singleton.TemplateManager;
import com.linkitsoft.vend_di_gent.SqlLiteDb.VendingDatabase;
import com.linkitsoft.vend_di_gent.ViewModels.CartViewModel;
import com.linkitsoft.vend_di_gent.databinding.DispenseFragmentBinding;

import java.util.ArrayList;
import java.util.List;

public class DispenseFragment extends Fragment {

    static final long ITEM_DISPENSE_DELAY = 4_000L;
    static final long V1_NAVIGATION_DELAY = 8_000L;

    DispenseFragmentBinding binding;
    CartViewModel cartViewModel;
    OrderMaster currentOrder;

    final Handler handler = new Handler(Looper.getMainLooper());

    final List<OrderChild> dispenseQueue = new ArrayList<>();

    int currentDispenseIndex;
    boolean navigationStarted;

    View clDispensing;
    View clDispensedSuccess;

    ImageView ivDispensingItem;
    TextView tvDispensingName;
    TextView tvDispensingDesc;
    TextView tvDispensingCounter;

    View dispensingIndicator;
    View cvDispensingStatus;

    AnimatorSet screenAnimator;
    AnimatorSet productAnimator;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        cartViewModel = new ViewModelProvider(requireActivity())
                .get(CartViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        if (TemplateManager.getInstance().isOption2()) {
            return inflater.inflate(R.layout.dispense_fragment_v2, container, false);
        }
        // V1 Work Commented Out
        /*
        binding = DispenseFragmentBinding.inflate(inflater, container, false);
        return binding.getRoot();
        */
        return null;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        loadCurrentOrder();

        if (!hasValidOrder()) {
            moveFragment();
            return;
        }

        sendOrderToApi();

        if (TemplateManager.getInstance().isOption2()) {
            initV2Views(view);
        } else {
            // V1 Work Commented Out
            // initV1Views();
        }
    }

    private void loadCurrentOrder() {
        String orderId = CartManager.getOrInitOrderId();

        VendingDatabase database = new VendingDatabase(requireContext());
        currentOrder = database.getFullOrderById(orderId);
    }

    private boolean hasValidOrder() {
        return currentOrder != null
                && currentOrder.getOrderChildList() != null
                && !currentOrder.getOrderChildList().isEmpty();
    }

    private void sendOrderToApi() {
        new SendOrderTask(requireContext(), currentOrder).start();
    }

    /*
    // V1 Work Commented Out
    private void initV1Views() {
        applyTemplateV1();

        if (binding.dispenseImg != null) {
            Glide.with(this)
                    .asGif()
                    .load(R.drawable.dispense_img_gf)
                    .skipMemoryCache(true)
                    .into(binding.dispenseImg);
        }

        handler.postDelayed(this::moveFragment, V1_NAVIGATION_DELAY);
    }
    */

    private void initV2Views(View root) {
        clDispensing = root.findViewById(R.id.clDispensing);
        clDispensedSuccess = root.findViewById(R.id.clDispensedSuccess);

        ivDispensingItem = root.findViewById(R.id.ivDispensingItem);
        tvDispensingName = root.findViewById(R.id.tvDispensingName);
        tvDispensingDesc = root.findViewById(R.id.tvDispensingDesc);
        tvDispensingCounter = root.findViewById(R.id.tvDispensingCounter);
        dispensingIndicator = root.findViewById(R.id.dispensingIndicator);
        cvDispensingStatus = root.findViewById(R.id.cvDispensingStatus);

        View btnDone = root.findViewById(R.id.btnDone);

        buildDispenseQueue();

        if (btnDone != null) {
            btnDone.setOnClickListener(v -> moveFragment());
        }

        startDispensing();
    }

    private void buildDispenseQueue() {
        dispenseQueue.clear();

        for (OrderChild item : currentOrder.getOrderChildList()) {

            int quantity = Math.max(item.getSelectedQty(), 1);

            for (int index = 0; index < quantity; index++) {
                dispenseQueue.add(item);
            }
        }
    }



    private void startDispensing() {
        if (!isViewActive()) {
            return;
        }

        if (dispenseQueue.isEmpty()) {
            showDispensedSuccessfully();
            return;
        }

        currentDispenseIndex = 0;

        clDispensedSuccess.setVisibility(View.GONE);
        clDispensing.setVisibility(View.VISIBLE);

        animateDispensingScreen(this::dispenseCurrentItem);
    }

    private void animateDispensingScreen(Runnable endAction) {
        cancelScreenAnimation();

        float startY = dpToPx(30);

        clDispensing.setAlpha(0f);
        clDispensing.setTranslationY(startY);

        if (cvDispensingStatus != null) {
            cvDispensingStatus.setAlpha(0f);
            cvDispensingStatus.setTranslationY(dpToPx(25));
        }

        ObjectAnimator screenAlpha = ObjectAnimator.ofFloat(clDispensing, View.ALPHA, 0f, 1f);

        ObjectAnimator screenTranslation = ObjectAnimator.ofFloat(clDispensing, View.TRANSLATION_Y, startY, 0f);
        screenAnimator = new AnimatorSet();
        screenAnimator.playTogether(screenAlpha, screenTranslation);

        screenAnimator.setDuration(450);
        screenAnimator.setInterpolator(new DecelerateInterpolator());

        screenAnimator.addListener(createAnimationEndListener(endAction));
        screenAnimator.start();

        if (cvDispensingStatus != null) {
            cvDispensingStatus.animate().alpha(1f).translationY(0f).setStartDelay(150).setDuration(400).setInterpolator(new DecelerateInterpolator()).start();
        }
    }

    private void dispenseCurrentItem() {
        if (!isViewActive()) {
            return;
        }

        if (currentDispenseIndex >= dispenseQueue.size()) {
            showDispensedSuccessfully();
            return;
        }

        OrderChild item = dispenseQueue.get(currentDispenseIndex);

        if (currentDispenseIndex == 0) {
            bindDispensingItem(item);

            animateProductIn(this::scheduleNextProduct);
        } else {
            animateProductOut(() -> {bindDispensingItem(item);
                animateProductIn(this::scheduleNextProduct
                );
            });
        }
    }

    private void animateProductIn(Runnable endAction) {
        cancelProductAnimation();

        float startY = dpToPx(18);

        ivDispensingItem.setAlpha(0f);
        ivDispensingItem.setScaleX(0.85f);
        ivDispensingItem.setScaleY(0.85f);

        tvDispensingName.setAlpha(0f);
        tvDispensingName.setTranslationY(startY);

        tvDispensingDesc.setAlpha(0f);
        tvDispensingDesc.setTranslationY(startY);

        if (dispensingIndicator != null) {
            dispensingIndicator.setPivotX(dispensingIndicator.getWidth() / 2f);
            dispensingIndicator.setScaleX(0f);
            dispensingIndicator.setAlpha(0f);
        }

        ObjectAnimator imageAlpha = ObjectAnimator.ofFloat(ivDispensingItem, View.ALPHA, 0f, 1f);
        ObjectAnimator imageScaleX = ObjectAnimator.ofFloat(ivDispensingItem, View.SCALE_X, 0.85f, 1f);
        ObjectAnimator imageScaleY = ObjectAnimator.ofFloat(ivDispensingItem, View.SCALE_Y, 0.85f, 1f);
        ObjectAnimator nameAlpha = ObjectAnimator.ofFloat(tvDispensingName, View.ALPHA, 0f, 1f);
        ObjectAnimator nameTranslation = ObjectAnimator.ofFloat(tvDispensingName, View.TRANSLATION_Y, startY, 0f);
        ObjectAnimator descriptionAlpha = ObjectAnimator.ofFloat(tvDispensingDesc, View.ALPHA, 0f, 1f);
        ObjectAnimator descriptionTranslation = ObjectAnimator.ofFloat(tvDispensingDesc, View.TRANSLATION_Y, startY, 0f);

        productAnimator = new AnimatorSet();

        if (dispensingIndicator != null) {
            ObjectAnimator indicatorAlpha = ObjectAnimator.ofFloat(
                    dispensingIndicator, View.ALPHA, 0f, 1f);
            ObjectAnimator indicatorScale = ObjectAnimator.ofFloat(dispensingIndicator, View.SCALE_X,
                    0f, 1f);
            productAnimator.playTogether(imageAlpha, imageScaleX, imageScaleY, nameAlpha, nameTranslation, descriptionAlpha,
                    descriptionTranslation, indicatorAlpha, indicatorScale);
        } else {
            productAnimator.playTogether(imageAlpha, imageScaleX, imageScaleY, nameAlpha, nameTranslation,
                    descriptionAlpha, descriptionTranslation);
        }

        productAnimator.setDuration(400);
        productAnimator.setInterpolator(new DecelerateInterpolator());
        productAnimator.addListener(createAnimationEndListener(endAction));
        productAnimator.start();
    }

    private void animateProductOut(Runnable endAction) {
        cancelProductAnimation();

        float endY = -dpToPx(12);

        ObjectAnimator imageAlpha = ObjectAnimator.ofFloat(ivDispensingItem, View.ALPHA, 1f, 0f);
        ObjectAnimator imageScaleX = ObjectAnimator.ofFloat(ivDispensingItem, View.SCALE_X, 1f, 0.92f);
        ObjectAnimator imageScaleY = ObjectAnimator.ofFloat(ivDispensingItem, View.SCALE_Y, 1f, 0.92f);
        ObjectAnimator nameAlpha = ObjectAnimator.ofFloat(tvDispensingName, View.ALPHA, 1f, 0f);
        ObjectAnimator nameTranslation = ObjectAnimator.ofFloat(tvDispensingName, View.TRANSLATION_Y, 0f, endY);
        ObjectAnimator descriptionAlpha = ObjectAnimator.ofFloat(tvDispensingDesc, View.ALPHA, 1f, 0f);
        ObjectAnimator descriptionTranslation = ObjectAnimator.ofFloat(tvDispensingDesc, View.TRANSLATION_Y,
                0f, endY);
        productAnimator = new AnimatorSet();

        if (dispensingIndicator != null) {
            ObjectAnimator indicatorAlpha = ObjectAnimator.ofFloat(dispensingIndicator, View.ALPHA,
                    1f, 0f);
            ObjectAnimator indicatorScale = ObjectAnimator.ofFloat(dispensingIndicator, View.SCALE_X,
                    1f, 0f);
            productAnimator.playTogether(imageAlpha, imageScaleX, imageScaleY, nameAlpha, nameTranslation,
                    descriptionAlpha, descriptionTranslation, indicatorAlpha, indicatorScale);
        } else {
            productAnimator.playTogether(imageAlpha, imageScaleX, imageScaleY, nameAlpha, nameTranslation,
                    descriptionAlpha, descriptionTranslation);
        }

        productAnimator.setDuration(220);
        productAnimator.setInterpolator(
                new DecelerateInterpolator()
        );

        productAnimator.addListener(
                createAnimationEndListener(endAction)
        );

        productAnimator.start();
    }

    private AnimatorListenerAdapter createAnimationEndListener(Runnable endAction) {
        return new AnimatorListenerAdapter() {

            private boolean cancelled;

            @Override
            public void onAnimationCancel(@NonNull Animator animation) {
                cancelled = true;
            }

            @Override
            public void onAnimationEnd(
                    @NonNull Animator animation
            ) {
                if (!cancelled &&
                        isViewActive() &&
                        endAction != null) {
                    endAction.run();
                }
            }
        };
    }

    private float dpToPx(float dp) {
        return dp * getResources()
                .getDisplayMetrics()
                .density;
    }

    private void cancelScreenAnimation() {
        if (screenAnimator != null) {
            screenAnimator.removeAllListeners();
            screenAnimator.cancel();
            screenAnimator = null;
        }
    }

    private void cancelProductAnimation() {
        if (productAnimator != null) {
            productAnimator.removeAllListeners();
            productAnimator.cancel();
            productAnimator = null;
        }

        if (ivDispensingItem != null) {
            ivDispensingItem.animate().cancel();
        }

        if (tvDispensingName != null) {
            tvDispensingName.animate().cancel();
        }

        if (tvDispensingDesc != null) {
            tvDispensingDesc.animate().cancel();
        }

        if (cvDispensingStatus != null) {
            cvDispensingStatus.animate().cancel();
        }
    }

    private void scheduleNextProduct() {
        handler.postDelayed(() -> {
            currentDispenseIndex++;
            dispenseCurrentItem();
        }, ITEM_DISPENSE_DELAY);
    }

    private void bindDispensingItem(OrderChild item) {
        tvDispensingName.setText(safeText(item.getProductName(), "Product"));

        tvDispensingDesc.setText(safeText(item.getProductSubTitle(), ""));

        tvDispensingCounter.setText("Dispensing item " + (currentDispenseIndex + 1) + " of " + dispenseQueue.size());

        String image = item.getProductImage();

        if (TextUtils.isEmpty(image)) {
            ivDispensingItem.setImageResource(R.drawable.yum_prod);
            return;
        }

        String imageUrl = image.startsWith("http")
                ? image
                : BASE_URL + image;

        Glide.with(ivDispensingItem).load(imageUrl).placeholder(R.drawable.yum_prod)
                .error(R.drawable.yum_prod).into(ivDispensingItem);
    }

    private void showDispensedSuccessfully() {
        if (!isViewActive()) {
            return;
        }

        handler.removeCallbacksAndMessages(null);

        cancelScreenAnimation();
        cancelProductAnimation();

        clDispensing.animate().alpha(0f).setDuration(250)
                .withEndAction(() -> {
                    if (!isViewActive()) {
                        return;
                    }

                    clDispensing.setVisibility(View.GONE);
                    clDispensedSuccess.setAlpha(0f);
                    clDispensedSuccess.setVisibility(View.VISIBLE);

                    clDispensedSuccess.animate().alpha(1f).setDuration(350).start();
                })
                .start();
    }

    private boolean isViewActive() {
        return isAdded() && getView() != null;
    }

    private String safeText(String value, String fallback) {
        return TextUtils.isEmpty(value) ? fallback : value;
    }

    private void moveFragment() {
        if (navigationStarted || !isAdded()) {
            return;
        }

        if (navController.getCurrentDestination() == null || navController.getCurrentDestination().getId() != R.id.dispenseFragment) {
            return;
        }

        navigationStarted = true;
        handler.removeCallbacksAndMessages(null);

        cartViewModel.clearCart();

        NavOptions navOptions = new NavOptions.Builder()
                .setEnterAnim(R.anim.slide_from_right_to_left)
                .setPopUpTo(R.id.dispenseFragment, true)
                .build();

        navController.navigate(R.id.homeFragment, null, navOptions);
    }

    /*
    // V1 Work Commented Out
    private void applyTemplateV1() {
        if (binding == null) {
            return;
        }

        int primaryColor = getResources().getColor(TemplateManager.getInstance().isOption1() ? R.color.opt1_primary : R.color.opt2_primary);
        binding.paymentProgress.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(primaryColor));
        binding.progressTitle.setTextColor(primaryColor);
    }
    */

    @Override
    public void onDestroyView() {
        handler.removeCallbacksAndMessages(null);

        cancelScreenAnimation();
        cancelProductAnimation();

        if (ivDispensingItem != null) {
            Glide.with(ivDispensingItem)
                    .clear(ivDispensingItem);
        }

        if (binding != null &&
                binding.dispenseImg != null) {
            Glide.with(binding.dispenseImg)
                    .clear(binding.dispenseImg);
        }

        clDispensing = null;
        clDispensedSuccess = null;
        dispensingIndicator = null;
        cvDispensingStatus = null;

        ivDispensingItem = null;
        tvDispensingName = null;
        tvDispensingDesc = null;
        tvDispensingCounter = null;

        binding = null;

        super.onDestroyView();
    }
}