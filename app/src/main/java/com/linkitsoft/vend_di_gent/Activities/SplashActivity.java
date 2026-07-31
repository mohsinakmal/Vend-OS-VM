package com.linkitsoft.vend_di_gent.Activities;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import com.linkitsoft.vend_di_gent.R;

import java.util.Locale;

public class SplashActivity extends AppCompatActivity {

    String TAG = "SplashActivity";

    int SPLASH_DELAY = 5000;
    int REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSION = 502;
    int REQUEST_OVERLAY_PERMISSION = 232;
    int WRITE_SETTINGS_REQUEST_CODE = 124;
    int REQUEST_INSTALL_UNKNOWN_APPS = 125;
    View coreView;
    Handler handler = new Handler(Looper.getMainLooper());
    boolean isNavigationStarted = false;

    Runnable navigateRunnable = new Runnable() {
        @Override
        public void run() {
            navigateToMain();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        loadLocale();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        coreView = getWindow().getDecorView();
        setupSystemUi();
        startLogoAnimation();
//        startSplashTimer();
        checkAllPermissions();
    }

    private void setupSystemUi() {
        if (coreView == null) return;

        coreView.setSystemUiVisibility(getSystemUiFlags());

        coreView.setOnSystemUiVisibilityChangeListener(visibility -> {
            if (coreView != null) {
                coreView.setSystemUiVisibility(getSystemUiFlags());
            }
        });
    }

    private int getSystemUiFlags() {
        return View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        if (hasFocus && coreView != null) {
            coreView.setSystemUiVisibility(getSystemUiFlags());
        }
    }

    private void startLogoAnimation() {
        ImageView logo = findViewById(R.id.imgVendOsLogo);

        if (logo == null) return;

        Animation logoAnim = AnimationUtils.loadAnimation(this, R.anim.logo_bounce_fade);
        logo.startAnimation(logoAnim);
    }


    private void startSplashTimer() {
        if (isNavigationStarted) return;

        handler.removeCallbacks(navigateRunnable);
        handler.postDelayed(navigateRunnable, SPLASH_DELAY);
    }

    private void navigateToMain() {
        if (isNavigationStarted || isFinishing()) return;

        isNavigationStarted = true;

        Intent intent = new Intent(SplashActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private boolean checkAllPermissions() {
        return checkOverlayPermission()
                && checkReadWriteAllFileAccessPermission()
                && checkWriteExternalStoragePermission()
                && checkWriteSettingsPermission()
                && checkDownloadSourcePermission();
    }

    private boolean checkOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())
            );
            startActivityForResult(intent, REQUEST_OVERLAY_PERMISSION);
            return false;
        }

        return true;
    }

    private boolean checkReadWriteAllFileAccessPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                startActivity(intent);
                return false;
            }
        }

        return true;
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private boolean checkWriteSettingsPermission() {
        if (!Settings.System.canWrite(this)) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, WRITE_SETTINGS_REQUEST_CODE);
            return false;
        }

        return true;
    }

    private boolean checkWriteExternalStoragePermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return true;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES},
                        REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSION
                );
                return false;
            }
        } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                        REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSION
                );
                return false;
            }
        }

        return true;
    }

    private boolean checkDownloadSourcePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (!getPackageManager().canRequestPackageInstalls()) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivityForResult(intent, REQUEST_INSTALL_UNKNOWN_APPS);
                return false;
            }
        }

        return true;
    }

    private void loadLocale() {
        SharedPreferences prefs = getSharedPreferences("languageState", Activity.MODE_PRIVATE);
        String language = prefs.getString("isLanguage", "en");

        setLocale(language);
        Log.d(TAG, "Selected language: " + language);
    }

    private void setLocale(String lang) {
        Locale locale = new Locale(lang);
        Locale.setDefault(locale);

        Configuration config = new Configuration(getResources().getConfiguration());
        config.setLocale(locale);
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    protected void onResume() {
        super.onResume();
        if (!isNavigationStarted) {
            startSplashTimer();
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSION) {
            startSplashTimer();
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(navigateRunnable);
        super.onDestroy();
    }
}