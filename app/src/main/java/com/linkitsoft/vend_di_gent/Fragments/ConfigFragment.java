package com.linkitsoft.vend_di_gent.Fragments;

import static com.linkitsoft.vend_di_gent.Activities.MainActivity.navController;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.linkitsoft.vend_di_gent.Advertisement.DownloadVideoTask;
import com.linkitsoft.vend_di_gent.Constants.AppConstants;
import com.linkitsoft.vend_di_gent.DbModels.AdvertisementModel;
import com.linkitsoft.vend_di_gent.Helper.LocalDataManager;
import com.linkitsoft.vend_di_gent.Helper.NavigateHelper;
import com.linkitsoft.vend_di_gent.Helper.UIHelper;
import com.linkitsoft.vend_di_gent.R;
import com.linkitsoft.vend_di_gent.Service.GetConfigTask;
import com.linkitsoft.vend_di_gent.Service.LoginTask;
import com.linkitsoft.vend_di_gent.Connectivity.HttpWeb;
import com.linkitsoft.vend_di_gent.SqlLiteDb.VendingDatabase;
import com.linkitsoft.vend_di_gent.databinding.ConfigFragmentBinding;

import java.util.List;

public class ConfigFragment extends Fragment {

    ConfigFragmentBinding binding;
    String machineId = "", email = "", password = "";

    public ConfigFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = ConfigFragmentBinding.inflate(inflater, container, false);
        initView();
        clickListener();
        return binding.getRoot();
    }

    private void initView() {
        machineId = LocalDataManager.getInstance().getString("machineId");
        if (machineId != null) {
            binding.etVendingId.setText(machineId);
        }
    }

    private void clickListener() {
        binding.btnBack.setOnClickListener(v -> navController.popBackStack());

        binding.ivTogglePassword.setOnClickListener(v -> {
            if (binding.etPassword.getTransformationMethod().equals(android.text.method.PasswordTransformationMethod.getInstance())) {
                binding.etPassword.setTransformationMethod(android.text.method.HideReturnsTransformationMethod.getInstance());
                binding.ivTogglePassword.setImageResource(R.drawable.ic_eye_off);
            } else {
                binding.etPassword.setTransformationMethod(android.text.method.PasswordTransformationMethod.getInstance());
                binding.ivTogglePassword.setImageResource(R.drawable.ic_eye);
            }
            binding.etPassword.setSelection(binding.etPassword.getText().length());
        });

        binding.btnSave.setOnClickListener(v -> {
            if (validateFields()) {
                performLoginTask();
            }
        });
    }

    private void performLoginTask() {
        UIHelper.showProcessDialog(getContext(), "Processing", "");
        new LoginTask(getContext(), machineId, email, password).execute(new LoginTask.OnLoginListener() {
            @Override
            public void onLoginSuccess() {
                performGetConfigTask();
            }

            @Override
            public void onLoginException(String errorMsg) {
                UIHelper.dismissProcessDialog();
                UIHelper.showErrorDialog(getContext(), getString(R.string.error), errorMsg);
            }

            @Override
            public void onLoginInvalid(String errorMsg) {
                UIHelper.dismissProcessDialog();
                UIHelper.showErrorDialog(getContext(), getString(R.string.error), errorMsg);
            }
        });
    }

    private void performGetConfigTask() {
        new GetConfigTask(getContext()).execute(new GetConfigTask.OnConfigListener() {
            @Override
            public void onConfigSuccess() {
                UIHelper.dismissProcessDialog();
                VendingDatabase db = new VendingDatabase(getContext());
                AppConstants.ADVERTISEMENT_TYPE = db.getFirstAdvertisementFileType();
                if (AppConstants.ADVERTISEMENT_TYPE == AppConstants.VIDEO_ONLY) {
                    performVideoDownloadTask(db.getAllAdvertisements());
                } else {
                    NavigateHelper.navigateToHomeScreen(navController);
                }
            }

            @Override
            public void onConfigError(String errorMsg) {
                UIHelper.dismissProcessDialog();
                UIHelper.showErrorDialog(getContext(), getString(R.string.error), getString(R.string.config_fail) + errorMsg);
            }
        });
    }

    private void performVideoDownloadTask(List<AdvertisementModel> banners) {
        new DownloadVideoTask(banners, getActivity(), true).execute(new DownloadVideoTask.onDownloadListener() {
            @Override
            public void onVideoSuccess(String fileName) {
                NavigateHelper.navigateToHomeScreen(navController);
            }

            @Override
            public void onVideoPause() {
                NavigateHelper.navigateToHomeScreen(navController);
            }

            @Override
            public void onVideoFail() {
                NavigateHelper.navigateToHomeScreen(navController);
            }
        });
    }

    private boolean validateFields() {
        machineId = binding.etVendingId.getText().toString().trim();
        email = binding.etEmail.getText().toString().trim();
        password = binding.etPassword.getText().toString().trim();

        if (!HttpWeb.isConnectingToInternet(getActivity())) {
            UIHelper.showErrorDialog(getActivity(), getString(R.string.error), getString(R.string.internet_error));
            return false;
        }

        if (email.isEmpty() || password.isEmpty() || machineId.isEmpty()) {
            UIHelper.showErrorDialog(getActivity(), getString(R.string.error), getString(R.string.fields_req));
            return false;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            UIHelper.showErrorDialog(getActivity(), getString(R.string.error), getString(R.string.invalid_email));
            return false;
        }
        return true;
    }
}
