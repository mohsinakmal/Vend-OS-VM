package com.linkitsoft.vend_di_gent.Helper;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.PasswordTransformationMethod;
import android.text.method.SingleLineTransformationMethod;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatButton;

import com.linkitsoft.vend_di_gent.Constants.AppConstants;
import com.linkitsoft.vend_di_gent.R;

public class OpenPinPopup {

    public static void showPinPopup(Context context) {

        final Dialog pinDialog = new Dialog(context);
        pinDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        pinDialog.setContentView(R.layout.pin_popup);
        pinDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        View rootView = pinDialog.findViewById(R.id.dialogRoot);
        EditText etPin = pinDialog.findViewById(R.id.pass);
        AppCompatButton btnSubmit = pinDialog.findViewById(R.id.btnSubmit);
        AppCompatButton btnCancel = pinDialog.findViewById(R.id.btnCancel);
        ImageView showPassBtn = pinDialog.findViewById(R.id.show_pass_btn);
        TextView errorTxt = pinDialog.findViewById(R.id.textView34);


        etPin.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                errorTxt.setVisibility(View.GONE);
                etPin.setBackgroundResource(R.drawable.login_edit_bg);
            }
        });

        showPassBtn.setOnClickListener(view -> {
            if (etPin.getTransformationMethod().getClass().getSimpleName().equals("PasswordTransformationMethod")) {
                etPin.setTransformationMethod(new SingleLineTransformationMethod());
                showPassBtn.setBackgroundResource(R.drawable.passhow1);
            } else {
                etPin.setTransformationMethod(new PasswordTransformationMethod());
                showPassBtn.setBackgroundResource(R.drawable.passhide1);
            }
            etPin.setSelection(etPin.getText().length());
        });

        rootView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                    View focusedView = pinDialog.getCurrentFocus();
                    if (focusedView != null) {
                        imm.hideSoftInputFromWindow(focusedView.getWindowToken(), 0);
                    }
                }
                return false;
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (DebounceClickHandler.getInstance().isAllowed()) {
                    InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (view != null) {
                        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
                    }
                    dismissWithAnimation(pinDialog);
                }
            }
        });

        btnSubmit.setOnClickListener(view -> {
            if (DebounceClickHandler.getInstance().isAllowed()) {
                if (!etPin.getText().toString().isEmpty() && !etPin.getText().toString().equals("")) {
                    if (etPin.getText().toString().equals(AppConstants.pinText)) {
                        dismissWithAnimation(pinDialog);
                        OpenFragment.moveToProducts(true);
                    } else {
                        errorTxt.setVisibility(View.VISIBLE);
                        errorTxt.setText(context.getString(R.string.invalid_pin));
                        etPin.setBackgroundResource(R.drawable.login_edit_bg_red);
                    }
                } else {
                    errorTxt.setVisibility(View.VISIBLE);
                    errorTxt.setText(context.getString(R.string.pin_require));
                    etPin.setBackgroundResource(R.drawable.login_edit_bg_red);
//                    UIHelper.showErrorDialog(context, context.getString(R.string.error), context.getString(R.string.pin_require));
                }
            }
        });
        pinDialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        pinDialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
        pinDialog.setCancelable(false);
        pinDialog.show();

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                View rootView = pinDialog.findViewById(R.id.dialogRoot);
                InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (rootView != null) {
                    imm.hideSoftInputFromWindow(rootView.getWindowToken(), 0);
                }
                dismissWithAnimation(pinDialog);
            }
        }, 25000);
    }
    private static void dismissWithAnimation(Dialog dialog) {
        if (dialog.findViewById(R.id.dialogRoot).getVisibility() == View.VISIBLE) {
            ObjectAnimator animator = ObjectAnimator.ofFloat(dialog.findViewById(R.id.dialogRoot), "translationX", -dialog.findViewById(R.id.dialogRoot).getWidth());
            animator.setDuration(300);
            animator.setInterpolator(new DecelerateInterpolator());
            animator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    dialog.findViewById(R.id.dialogRoot).setVisibility(View.GONE);
                    // now dismiss the dialog with exit animation
                    if (dialog != null && dialog.isShowing()) {
                        dialog.dismiss();

                    }
                }
            });
            animator.start();
        } else {
            dialog.dismiss();
        }
    }
}
