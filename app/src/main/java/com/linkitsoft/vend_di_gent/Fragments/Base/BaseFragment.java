package com.linkitsoft.vend_di_gent.Fragments.Base;


import static com.linkitsoft.vend_di_gent.Activities.MainActivity.navController;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.linkitsoft.vend_di_gent.Activities.MainActivity;
import com.linkitsoft.vend_di_gent.Helper.NavigateHelper;
import com.linkitsoft.vend_di_gent.R;

import java.util.HashMap;
import java.util.Map;


public class BaseFragment extends Fragment {
    public boolean isUserPaying = false;
    public boolean threadInterrupt = false;
    public boolean isDialogVisible = false;
    public Dialog customDialog;
    public wait30 waitThread;
    public Button btnContinue;
    public TextView contentTextView;
    Map<Integer, Integer> flowMap = new HashMap<>();

    public class wait30 extends Thread {
        @Override
        public void run() {
            super.run();
            while (!threadInterrupt) {
                try {
                    Thread.sleep(360000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                    break;
                }

                NavigateHelper.navigateToHomeScreen(navController);
            }
        }
    }

    private synchronized void showPopup() {
        if (isDialogVisible) return; // Prevent multiple dialogs
        isDialogVisible = true;

        customDialog = new Dialog(requireContext());
        customDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
//        customDialog.setContentView(R.layout.timer_dialog);
        customDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        //btnContinue = customDialog.findViewById(R.id.button7);
        //contentTextView = customDialog.findViewById(R.id.counterTxt);

        CountDownTimer countDownTimer = new CountDownTimer(10000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                contentTextView.setText("(" + millisUntilFinished / 1000 + ")");
            }

            @Override
            public void onFinish() {
                dismissPopup();
                navigateToMainActivity();
            }
        };

        customDialog.setOnDismissListener(dialog -> {
            isDialogVisible = false;
            countDownTimer.cancel();
        });

        btnContinue.setOnClickListener(v -> {
            dismissPopup();
        });

        customDialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        customDialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
        customDialog.show();
        countDownTimer.start();
    }

    private void dismissPopup() {
        if (customDialog != null && customDialog.isShowing()) {
            customDialog.dismiss();
        }
        isDialogVisible = false;
    }

    public void navigateToMainActivity() {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(requireContext(), MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                requireActivity().finish();
            }
        }, 1000);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        waitThread = new wait30();
        waitThread.start();
    }

    @Override
    public void onPause() {
        super.onPause();
        threadInterrupt = true;
        isUserPaying = true;
        dismissPopup();
    }

    @Override
    public void onResume() {
        super.onResume();
        threadInterrupt = false;
        isUserPaying = false;
        if (waitThread == null || !waitThread.isAlive()) {
            waitThread = new wait30();
            waitThread.start();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        threadInterrupt = true;
        if (waitThread != null) {
            waitThread.interrupt();
        }
    }
}