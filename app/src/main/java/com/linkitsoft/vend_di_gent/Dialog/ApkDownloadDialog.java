package com.linkitsoft.vend_di_gent.Dialog;

import android.app.Dialog;
import android.content.Context;
import android.net.TrafficStats;
import android.os.Handler;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.linkitsoft.vend_di_gent.R;


public class ApkDownloadDialog extends Dialog {
    TextView tvPercComplete;
    TextView fileSize;
    TextView tvVersion;
    TextView videoStuckWarnTxt;
    ProgressBar progressBar;
    TextView internetSpeedTextView;
    final Handler handler = new Handler();
    long previousRxBytes = 0;
    long previousTimeStamp = 0;

    public ApkDownloadDialog(@NonNull Context context, int SCREEN_TYPE) {
        super(context);
        setContentView(R.layout.download_dialog);

        tvPercComplete = findViewById(R.id.textView323);
        tvVersion = findViewById(R.id.textView);
        fileSize = findViewById(R.id.tvApkSize);
        internetSpeedTextView = findViewById(R.id.tvInternetSpeed);
        videoStuckWarnTxt = findViewById(R.id.textView32);
        progressBar = findViewById(R.id.downloadProgress);

        setCanceledOnTouchOutside(false);
        startUpdatingInternetSpeed();
        getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
    }

    private void startUpdatingInternetSpeed() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                String speed = getInternetSpeed();
                internetSpeedTextView.setText("Internet Speed: " + speed);
                handler.postDelayed(this, 1000); // Update every second
            }
        }, 1000);
    }

    public String getInternetSpeed() {

        long currentRxBytes = TrafficStats.getTotalRxBytes();
        long currentTimeStamp = System.currentTimeMillis();

        if (previousRxBytes == 0) {
            previousRxBytes = currentRxBytes;
            previousTimeStamp = currentTimeStamp;
            return "Calculating...";
        }

        long dataConsumed = currentRxBytes - previousRxBytes;
        long timeInterval = currentTimeStamp - previousTimeStamp;

        if (timeInterval == 0) {
            return "Calculating...";
        }

        long speed = (dataConsumed * 1000) / timeInterval; // Speed in bytes per second

        previousRxBytes = currentRxBytes;
        previousTimeStamp = currentTimeStamp;

        if (speed >= 1024 * 1024) {
            return String.format("%.2f MB/s", (float) speed / (1024 * 1024));
        } else if (speed >= 1024) {
            return String.format("%.2f KB/s", (float) speed / 1024);
        } else {
            return speed + " B/s";
        }
    }


    public void updateProgress(int progress) {
        progressBar.setProgress(progress, true);
    }

    public void updateVideoDownload(String text) {
        tvPercComplete.setText(text);
    }

    public void showFileSize(String text) {
        fileSize.setText(text);
    }

    public void showVersion(String text) {
        tvVersion.setText(text);
    }
}
