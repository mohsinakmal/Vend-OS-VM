package com.linkitsoft.vend_di_gent.Helper;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.AnimatorSet;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.AppCompatButton;

import com.linkitsoft.vend_di_gent.R;

import es.dmoral.toasty.Toasty;

public class UIHelper {
    public static Dialog processDialog;

    public interface OnDialog {
        void onYes();

        void onNo();
    }

    public static int dpToPx(Context context, int dp) {
        return (int) (dp * context.getResources().getDisplayMetrics().density);
    }

    public static void showProcessDialog(Context context, String title, String content) {
        dismissProcessDialog();
        if (context instanceof Activity) {
            Activity activity = (Activity) context;
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            TextView contentTextView, titleTextView;
            processDialog = new Dialog(context);
            processDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            processDialog.setContentView(R.layout.process_dialog);
            processDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            contentTextView = processDialog.findViewById(R.id.pass);
            titleTextView = processDialog.findViewById(R.id.textView32);
            titleTextView.setText(title);
            if (!content.trim().isEmpty()) {
                contentTextView.setText(content);
            } else {
                contentTextView.setVisibility(View.GONE);
            }
            processDialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
            processDialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
            processDialog.setCancelable(false);
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                processDialog.show();
            }
        }
    }

    public static void dismissProcessDialog() {
        try {
            if (processDialog != null && processDialog.isShowing()) {
                Context context = processDialog.getContext();
                if (context instanceof Activity) {
                    Activity activity = (Activity) context;
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        // Ensure dismiss runs on UI thread
                        activity.runOnUiThread(() -> {
                            try {
                                if (processDialog != null && processDialog.isShowing()) {
                                    processDialog.dismiss();
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            } finally {
                                processDialog = null;
                            }
                        });
                    } else {
                        processDialog = null;
                    }
                } else {
                    processDialog.dismiss();
                    processDialog = null;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            processDialog = null;
        }
    }

    public static void showConfirmationDialog(Context context, String title, String content, int type,OnDialog onDialog) {
        dismissProcessDialog();
        processDialog = new Dialog(context);
        processDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        processDialog.setContentView(R.layout.confirmation_dialog);
        processDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        AppCompatButton btnYes = processDialog.findViewById(R.id.yesBtn);
        AppCompatButton btnNo = processDialog.findViewById(R.id.noBtn);
        TextView contentTextView = processDialog.findViewById(R.id.pass);
        TextView tvTitle = processDialog.findViewById(R.id.textView32);

        if (type == 1){
            btnYes.setText(context.getString(R.string.confirm));
        }else {
            btnYes.setText(context.getString(R.string.yes_remove));
        }

        contentTextView.setText("" + content);
        tvTitle.setText("" + title);

        btnYes.setOnClickListener(view -> {
            if (DebounceClickHandler.getInstance().isAllowed()){
                if (onDialog != null) {
                    onDialog.onYes();
                }
            }
        });
        btnNo.setOnClickListener(view -> {
            if (DebounceClickHandler.getInstance().isAllowed()){
                if (onDialog != null) {
                    onDialog.onNo();
                }
            }
        });


        View core_view = processDialog.getWindow().getDecorView();
        core_view.setSystemUiVisibility(CommonUtils.hide_system_bars(core_view));
        processDialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
        processDialog.getWindow().getAttributes().windowAnimations = R.style.cartDialogAnimation;
        processDialog.setCancelable(false);

        processDialog.show();
    }


    public static void showErrorDialog(Context context, String title, String content) {

        processDialog = new Dialog(context);
        processDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        processDialog.setContentView(R.layout.error_type_dialog);
        processDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        Button btnContinue = processDialog.findViewById(R.id.button7);
        TextView contentTextView = processDialog.findViewById(R.id.pass);
        TextView titleTextView = processDialog.findViewById(R.id.textView32);

        titleTextView.setText("" + title);
        contentTextView.setText("" + content);
        Dialog finalDialog = processDialog;
        btnContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (processDialog != null && processDialog.isShowing()) {
                    processDialog.dismiss();
                }
                else {
                    try {
                        finalDialog.dismiss();
                    }
                    catch (Exception Exs) {
                    }
                }

            }
        });

        processDialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        processDialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
        processDialog.setCancelable(false);
        processDialog.show();

    }

    public static void dismissWithAnimation() {
        if (processDialog.findViewById(R.id.comCons).getVisibility() == View.VISIBLE) {
            ObjectAnimator animator = ObjectAnimator.ofFloat(processDialog.findViewById(R.id.comCons), "translationX", -processDialog.findViewById(R.id.comCons).getWidth());
            animator.setDuration(300);
            animator.setInterpolator(new DecelerateInterpolator());
            animator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    processDialog.findViewById(R.id.comCons).setVisibility(View.GONE);
                    // now dismiss the dialog with exit animation
                    if (processDialog != null && processDialog.isShowing()) {
                        dismissProcessDialog();

                    }
                }
            });
            animator.start();
        } else {
            dismissProcessDialog();
        }
    }
    public static void keyboardHide(View view, Context context) {
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
    public static void showSuccessDialog(Context context, String title) {

        processDialog = new Dialog(context);
        processDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        processDialog.setContentView(R.layout.success_type_dialog);
        processDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        Button btnContinue = processDialog.findViewById(R.id.button7);
        TextView contentTextView = processDialog.findViewById(R.id.pass);
        TextView titleTextView = processDialog.findViewById(R.id.textView32);

        titleTextView.setText("" + title);

        btnContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismissWithAnimation();
            }
        });
        processDialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        processDialog.getWindow().getAttributes().windowAnimations = R.style.cartDialogAnimation;
        processDialog.setCancelable(false);
        processDialog.show();

    }

    public static void showShortSuccessToasty(Context context, String message, boolean showIcon) {
        Toasty.success(context, message, Toast.LENGTH_SHORT, showIcon).show();
    }

    public static void showErrorToasty(Context context, String message) {
        Toasty.error(context, message, Toast.LENGTH_SHORT, true).show();
    }

    public static void animateFlyToCart(Activity activity, ImageView sourceView, View targetView, Runnable onEnd) {
        if (activity == null || sourceView == null || targetView == null) return;

        // 1. Get absolute locations
        int[] targetLoc = new int[2];
        targetView.getLocationInWindow(targetLoc);

        // If target view is not yet laid out (e.g. just set to VISIBLE), wait a bit and retry
        if (targetLoc[0] == 0 && targetLoc[1] == 0) {
            targetView.post(() -> animateFlyToCart(activity, sourceView, targetView, onEnd));
            return;
        }

        // 2. Setup the ghost image view
        final ImageView ghostView = new ImageView(activity);
        ghostView.setImageDrawable(sourceView.getDrawable());
        ghostView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);

        int[] sourceLoc = new int[2];
        sourceView.getLocationInWindow(sourceLoc);

        // 3. Set initial size and position
        int width = sourceView.getWidth();
        int height = sourceView.getHeight();
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(width, height);
        ghostView.setLayoutParams(params);
        ghostView.setX(sourceLoc[0]);
        ghostView.setY(sourceLoc[1]);

        // 4. Add to root layout
        ViewGroup root = (ViewGroup) activity.getWindow().getDecorView().findViewById(android.R.id.content);
        root.addView(ghostView);

        // 5. Create animation
        float targetX = targetLoc[0] + (targetView.getWidth() / 2f) - (width / 2f);
        float targetY = targetLoc[1] + (targetView.getHeight() / 2f) - (height / 2f);

        // Parabolic arc path: fly "up" first
        float arcHeight = dpToPx(activity, 100);
        float midX = (sourceLoc[0] + targetX) / 2;
        float midY = Math.min(sourceLoc[1], targetY) - arcHeight;

        // Path animation
        ObjectAnimator animX = ObjectAnimator.ofFloat(ghostView, "x", sourceLoc[0], midX, targetX);
        ObjectAnimator animY = ObjectAnimator.ofFloat(ghostView, "y", sourceLoc[1], midY, targetY);
        
        // Visual polish
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(ghostView, "scaleX", 1f, 0.4f, 0.1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(ghostView, "scaleY", 1f, 0.4f, 0.1f);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(ghostView, "alpha", 1f, 1f, 0f);
        ObjectAnimator rotation = ObjectAnimator.ofFloat(ghostView, "rotation", 0f, 360f);

        AnimatorSet set = new AnimatorSet();
        set.playTogether(animX, animY, scaleX, scaleY, alpha, rotation);
        set.setDuration(1200);
        set.setInterpolator(new DecelerateInterpolator());

        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                root.removeView(ghostView);
                
                // Landing bounce effect on the cart icon
                ObjectAnimator bounceX = ObjectAnimator.ofFloat(targetView, "scaleX", 1f, 1.2f, 1f);
                ObjectAnimator bounceY = ObjectAnimator.ofFloat(targetView, "scaleY", 1f, 1.2f, 1f);
                AnimatorSet bounceSet = new AnimatorSet();
                bounceSet.playTogether(bounceX, bounceY);
                bounceSet.setDuration(400);
                bounceSet.start();

                if (onEnd != null) onEnd.run();
            }
        });

        set.start();
    }
}
