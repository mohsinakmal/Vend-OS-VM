package com.linkitsoft.vend_di_gent.Fragments;

import static com.linkitsoft.vend_di_gent.Activities.MainActivity.navController;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.BASE_URL;

import android.Manifest;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.linkitsoft.vend_di_gent.Advertisement.AdvertisementConstant;
import com.linkitsoft.vend_di_gent.Constants.AppConstants;
import com.linkitsoft.vend_di_gent.DbModels.AdvertisementModel;
import com.linkitsoft.vend_di_gent.Helper.LocalDataManager;
import com.linkitsoft.vend_di_gent.Helper.OpenPinPopup;
import com.linkitsoft.vend_di_gent.Helper.UIHelper;
import com.linkitsoft.vend_di_gent.R;
import com.linkitsoft.vend_di_gent.Singleton.TemplateManager;
import com.linkitsoft.vend_di_gent.ViewModels.ProductViewModel;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HomeFragment extends Fragment {

    static final long BANNER_CHANGE_DELAY = 5_000L;

    ProductViewModel viewModel;

    View startButton;
    View configButton;

    ImageView logoImage;
    ImageView bannerImage;
    VideoView videoView;

    int configTapCount;
    int currentMediaIndex;
    int videoErrorCount;
    int currentVideoCount = 1;


    Handler mediaHandler = new Handler(Looper.getMainLooper());

    final List<AdvertisementModel> activeAdvertisements = new ArrayList<>();
    List<String> advertisementVideos;

    Runnable bannerRunnable =
            new Runnable() {
                @Override
                public void run() {
                    if (!isViewActive() || activeAdvertisements.size() <= 1) {
                        return;
                    }

                    currentMediaIndex = (currentMediaIndex + 1) % activeAdvertisements.size();
                    showBanner(currentMediaIndex);
                    mediaHandler.postDelayed(this, BANNER_CHANGE_DELAY);
                }
            };

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity())
                .get(ProductViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        if (!TemplateManager.getInstance().isOption2()) {
            /*
             * V1 is currently disabled.
             * Inflate its real layout here when it is enabled.
             */
            return inflater.inflate(R.layout.home_fragment_v2, container, false);
        }

        return inflater.inflate(R.layout.home_fragment_v2, container, false
        );
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        setupListeners();
        setupObservers();
    }

    private void initializeViews(View root) {
        startButton = root.findViewById(R.id.btnTapToStart);
        configButton = root.findViewById(R.id.config_btn);
        logoImage = root.findViewById(R.id.imgLogo);
        bannerImage = root.findViewById(R.id.imgBanner);
        videoView = root.findViewById(R.id.videoView);
    }

    private void setupListeners() {

        startButton.setOnClickListener(view -> animateClick(view, this::navigateToProducts));
        bannerImage.setOnClickListener(view -> navigateToProducts());
        videoView.setOnClickListener(view -> navigateToProducts());
        logoImage.setOnClickListener(view -> toggleTemplate());
        configButton.setOnClickListener(view -> {
                configTapCount++;

                if (configTapCount >= 7) {
                    OpenPinPopup.showPinPopup(
                            requireContext()
                    );

                    configTapCount = 0;
                }
            });

    }

    private void setupObservers() {
        viewModel.getAdvertisements().observe(getViewLifecycleOwner(), this::updateAdvertisementTheme);
    }

    private void updateAdvertisementTheme(List<AdvertisementModel> advertisements) {
        stopAllMedia();

        if (advertisements == null || advertisements.isEmpty()) {
            AppConstants.ADVERTISEMENT_TYPE = 0;
            showDefaultUI();
            return;
        }

        AdvertisementModel firstAdvertisement = advertisements.get(0);

        int firstFileType = parseFileType(firstAdvertisement.getFileType());

        AppConstants.ADVERTISEMENT_TYPE = firstFileType;

        List<AdvertisementModel> sameTypeAdvertisements = filterAdvertisementsByType(advertisements, firstFileType);

        if (sameTypeAdvertisements.isEmpty()) {
            showDefaultUI();
            return;
        }

        if (firstFileType == AppConstants.BANNER_ONLY) {
            showBanners(sameTypeAdvertisements);
        } else if (firstFileType == AppConstants.VIDEO_ONLY) {
            playVideos(sameTypeAdvertisements);
        } else {
            showDefaultUI();
        }
    }

    private List<AdvertisementModel> filterAdvertisementsByType(List<AdvertisementModel> advertisements, int requiredType) {
        List<AdvertisementModel> result = new ArrayList<>();

        for (AdvertisementModel advertisement : advertisements) {

            if (advertisement == null || TextUtils.isEmpty(advertisement.getFileUrl())) {
                continue;
            }

            int fileType = parseFileType(advertisement.getFileType());

            if (fileType == requiredType) {
                result.add(advertisement);
            }
        }

        return result;
    }

    private int parseFileType(String fileType) {
        if (TextUtils.isEmpty(fileType)) {
            return 0;
        }

        try {
            int parsedType = Integer.parseInt(fileType.trim());
            return parsedType == AppConstants.BANNER_ONLY || parsedType == AppConstants.VIDEO_ONLY ? parsedType : 0;

        } catch (NumberFormatException exception) {
            return 0;
        }
    }

    private void showDefaultUI() {
        stopAllMedia();

        setVisible(logoImage, true);
        setVisible(bannerImage, true);
        setVisible(videoView, false);
        setVisible(startButton, true);
    }

    private void showBanners(
            List<AdvertisementModel> advertisements
    ) {
        stopAllMedia();

        activeAdvertisements.clear();
        activeAdvertisements.addAll(advertisements);

        currentMediaIndex = 0;

        setVisible(logoImage, false);
        setVisible(bannerImage, true);
        setVisible(videoView, false);
        setVisible(startButton, false);

        showBanner(currentMediaIndex);

        if (activeAdvertisements.size() > 1) {
            startBannerCarousel();
        }
    }

    private void showBanner(int position) {
        if (!isViewActive() || bannerImage == null || activeAdvertisements.isEmpty() || position < 0 || position >= activeAdvertisements.size()) {
            return;
        }

        String url = resolveMediaUrl(activeAdvertisements.get(position).getFileUrl());

        Glide.with(bannerImage).load(url).placeholder(R.drawable.home_screen_bg_v2)
                .error(R.drawable.home_screen_bg_v2).into(bannerImage);
    }

    private void startBannerCarousel() {
        stopBannerCarousel();
        mediaHandler.postDelayed(bannerRunnable, BANNER_CHANGE_DELAY);
    }

    private void stopBannerCarousel() {
        mediaHandler.removeCallbacks(bannerRunnable);
    }

    private void playVideos(List<AdvertisementModel> advertisements) {
        stopAllMedia();

        activeAdvertisements.clear();
        activeAdvertisements.addAll(advertisements);

        currentMediaIndex = 0;
        videoErrorCount = 0;

        setVisible(logoImage, false);
        setVisible(bannerImage, false);
        setVisible(videoView, true);
        setVisible(startButton, false);
        playCurrentVideo();
    }

    private void playCurrentVideo() {
        if (!isViewActive() || videoView == null || activeAdvertisements.isEmpty()) {
            return;
        }

        File videoDir = AdvertisementConstant.VIDEOS_FOLDER;
        if (!videoDir.exists()) {
            videoDir.mkdir();
        }

        setVideo(videoDir);

    }

    public void setVideo(File dir) {
        advertisementVideos = new ArrayList<>();

        if (dir == null || !dir.exists() || !dir.isDirectory()) {
            videoView.setVisibility(View.GONE);
            Log.d("VideoSetup", "Invalid directory provided.");
            return;
        }

        File[] files = dir.listFiles();
        if (files != null && files.length > 0) {
            Arrays.sort(files);
            for (File file : files) {
                String path = file.getAbsolutePath();
                if (file.isFile() && path.toLowerCase().endsWith(".mp4")) {
                    advertisementVideos.add(path);
                }
            }
        }

        if (!advertisementVideos.isEmpty()) {
            Log.d("VideoSetup", "Found " + advertisementVideos.size() + " video(s).");
            playVideoFromLocal(advertisementVideos.get(0));
        } else {
            videoView.setVisibility(View.GONE);
            Log.d("VideoSetup", "No videos found in directory.");
        }
    }

    public void playVideoFromLocal(String url) {
        if (TextUtils.isEmpty(url)) {
            Log.e("VideoPlayback", "URL is empty");
            return;
        }

        File videoFile = new File(url);
        if (!videoFile.exists()) {
            Log.e("VideoPlayback", "File not found: " + url);
            return;
        }

        if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    getActivity(),
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                    1
            );
            return;
        }

        Uri videoUri = Uri.fromFile(videoFile);
        videoView.setMediaController(null);
        videoView.setVideoURI(videoUri);
        videoView.requestFocus();

        videoView.setOnPreparedListener(mp -> videoView.start());

        videoView.setOnErrorListener((mp, what, extra) -> {
            Log.e("VideoPlayback", "Playback error: what=" + what + ", extra=" + extra);
            return true; // Consume the error
        });

        videoView.setOnCompletionListener(mp -> {
            videoView.stopPlayback();
            playNextVideo();
        });

    }

    private void playNextVideo() {
        if (advertisementVideos == null || advertisementVideos.isEmpty()) return;

        if (currentVideoCount >= advertisementVideos.size()) currentVideoCount = 0;

        String nextVideoPath = advertisementVideos.get(currentVideoCount++);
        playVideoFromLocal(nextVideoPath);
    }

    private String resolveMediaUrl(String fileUrl) {
        if (TextUtils.isEmpty(fileUrl)) {
            return "";
        }

        String cleanUrl = fileUrl.trim();
        return cleanUrl.startsWith("http://") || cleanUrl.startsWith("https://") ? cleanUrl : BASE_URL + cleanUrl;
    }

    private void stopVideo() {
        if (videoView == null) {
            return;
        }

        videoView.setOnPreparedListener(null);
        videoView.setOnCompletionListener(null);
        videoView.setOnErrorListener(null);

        try {
            videoView.stopPlayback();
        } catch (Exception ignored) {
        }
    }

    private void stopAllMedia() {
        stopBannerCarousel();
        stopVideo();

        activeAdvertisements.clear();
        currentMediaIndex = 0;
        videoErrorCount = 0;
    }

    private void navigateToProducts() {
        if (navController.getCurrentDestination() == null || navController.getCurrentDestination().getId() != R.id.homeFragment) {
            return;
        }

        String vendingId = LocalDataManager.getInstance().getString("machineId");

        if (TextUtils.isEmpty(vendingId) || vendingId.trim().isEmpty()) {
            UIHelper.showErrorDialog(requireContext(), "Configuration Error", "Please configure the vending machine.");
            return;
        }

        viewModel.resetState();
        Bundle bundle = new Bundle();
        bundle.putBoolean(ProductsFragment.ARG_REFRESH_FROM_TAP_TO_ORDER, true);

        navController.navigate(R.id.productsFragment, bundle);
    }

    private void animateClick(View view, Runnable endAction) {
        view.animate().scaleX(0.96f).scaleY(0.96f).setDuration(70)
                .withEndAction(() -> view.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(90)
                        .withEndAction(endAction)
                        .start()).start();
    }

    private void setVisible(View view, boolean visible) {
        if (view != null) {
            view.setVisibility(visible ? View.VISIBLE : View.GONE);
        }
    }

    private boolean isViewActive() {
        return isAdded() && getView() != null;
    }

    private void toggleTemplate() {
        // Template switching is currently disabled.
    }

    @Override
    public void onResume() {
        super.onResume();

        /*
         * Reload advertisements from SQLite each time Home
         * becomes visible. This picks up advertisements saved
         * by the latest API response.
         */
        viewModel.loadHomeMediaFromLocal();
    }

    @Override
    public void onPause() {
        stopAllMedia();
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        stopAllMedia();

        if (bannerImage != null) {
            Glide.with(bannerImage).clear(bannerImage);
        }

        startButton = null;
        configButton = null;
        logoImage = null;
        bannerImage = null;
        videoView = null;

        super.onDestroyView();
    }
}