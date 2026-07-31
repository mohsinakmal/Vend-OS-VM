package com.linkitsoft.vend_di_gent.Advertisement;

import static android.content.Context.DOWNLOAD_SERVICE;

import android.annotation.SuppressLint;
import android.app.DownloadManager;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;
import android.webkit.CookieManager;

import com.linkitsoft.vend_di_gent.Connectivity.HttpWeb;
import com.linkitsoft.vend_di_gent.DbModels.AdvertisementModel;
import com.linkitsoft.vend_di_gent.DbModels.VideosIdentifierListDbModel;
import com.linkitsoft.vend_di_gent.Dialog.VideoDownloadDialog;
import com.linkitsoft.vend_di_gent.Helper.AppExecutors;
import com.linkitsoft.vend_di_gent.Helper.LocalDataManager;
import com.linkitsoft.vend_di_gent.SqlLiteDb.VendingDatabase;

import java.io.File;
import java.util.List;
import java.util.UUID;

public class DownloadVideoTask {

    private final Context context;
    private final List<AdvertisementModel> videoUrl;
    private final boolean fromConfig;
    private final String kioskId;
    private final VendingDatabase db;

    private int dl_progress;
    private double downloadedMB;
    private VideoDownloadDialog downloadDialog;
    private onDownloadListener onDownloadListener;
    private onDownloadListenerBackground onDownloadListenerBackground;
    private int currentIndex = 0;
    private int videoIndex = 1;

    public DownloadVideoTask(List<AdvertisementModel> videoUrl, Context context, boolean fromConfig) {
        this.videoUrl = videoUrl;
        this.context = context;
        this.fromConfig = fromConfig;
        this.kioskId = LocalDataManager.getInstance().getString("machineId");
        this.db = new VendingDatabase(context);
    }

    public void execute(onDownloadListener listener) {
        this.onDownloadListener = listener;
        if (fromConfig) {
            AppExecutors.getInstance().mainThread().execute(() -> {
                downloadDialog = new VideoDownloadDialog(context, 1);
                downloadDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
                downloadDialog.show();
                startDownloadProcess();
            });
        } else {
            startDownloadProcess();
        }
    }

    public void executeBg(onDownloadListenerBackground listener) {
        this.onDownloadListenerBackground = listener;
        startDownloadProcess();
    }

    private void startDownloadProcess() {
        AppExecutors.getInstance().diskIO().execute(() -> {
            updateVideosIdentifiers();
            if (fromConfig) {
                downloadVideo(videoUrl);
            } else {
                downloadVideoInBackground(videoUrl);
            }
        });
    }

    private void downloadVideo(List<AdvertisementModel> downloadUrl) {
        String randomId = UUID.randomUUID().toString();
        db.addVideoIdentifier(randomId, 1);

        AppExecutors.getInstance().mainThread().execute(() -> {
            if (downloadDialog != null) {
                downloadDialog.updateVideoDownload("0%");
                downloadDialog.updateProgress(0);
                downloadDialog.showVideoCount(videoIndex + "/" + downloadUrl.size());
            }
        });

        DownloadManager.Request request = createDownloadRequest(downloadUrl.get(currentIndex).getFileUrl(), randomId);
        DownloadManager downloadManager = (DownloadManager) context.getSystemService(DOWNLOAD_SERVICE);
        if (downloadManager == null) return;
        
        final long downloadId = downloadManager.enqueue(request);
        monitorDownload(downloadManager, downloadId, true, downloadUrl, randomId);
    }

    private void downloadVideoInBackground(List<AdvertisementModel> downloadUrl) {
        String randomId = UUID.randomUUID().toString();
        db.addVideoIdentifier(randomId, 1);

        DownloadManager.Request request = createDownloadRequest(downloadUrl.get(currentIndex).getFileUrl(), randomId);
        DownloadManager downloadManager = (DownloadManager) context.getSystemService(DOWNLOAD_SERVICE);
        if (downloadManager == null) return;

        final long downloadId = downloadManager.enqueue(request);
        monitorDownload(downloadManager, downloadId, false, downloadUrl, randomId);
    }

    private DownloadManager.Request createDownloadRequest(String url, String id) {
        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
        request.setTitle("Banner Video");
        request.setDescription("Downloading Banner Video...");
        String cookie = CookieManager.getInstance().getCookie(url);
        request.addRequestHeader("cookie", cookie);
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        String fileName = id + AdvertisementConstant.RemoveContainPath + ".mp4";
        File file = new File(AdvertisementConstant.VIDEOS_FOLDER, fileName);
        request.setDestinationUri(Uri.fromFile(file));
        return request;
    }

    @SuppressLint("Range")
    private void monitorDownload(DownloadManager dm, long id, boolean showUi, List<AdvertisementModel> urls, String randomId) {
        new Thread(() -> {
            boolean downloading = true;
            while (downloading) {
                DownloadManager.Query q = new DownloadManager.Query().setFilterById(id);
                try (Cursor cursor = dm.query(q)) {
                    if (cursor != null && cursor.moveToFirst()) {
                        int status = cursor.getInt(cursor.getColumnIndex(DownloadManager.COLUMN_STATUS));
                        long bytes_downloaded = cursor.getLong(cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
                        long bytes_total = cursor.getLong(cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));

                        if (status == DownloadManager.STATUS_SUCCESSFUL) downloading = false;

                        if (showUi && status == DownloadManager.STATUS_RUNNING && bytes_total > 0) {
                            double fileSizeMB = (double) bytes_total / (1024 * 1024);
                            downloadedMB = (double) bytes_downloaded / (1024 * 1024);
                            String sizeText = String.format("%.2f MB / %.2f MB ", downloadedMB, fileSizeMB);
                            AppExecutors.getInstance().mainThread().execute(() -> {
                                if (downloadDialog != null) downloadDialog.showFileSize(sizeText);
                            });
                        }

                        if (status == DownloadManager.STATUS_PAUSED || status == DownloadManager.STATUS_FAILED || !HttpWeb.isConnectingToInternet(context)) {
                            dm.remove(id);
                            if (showUi) {
                                dismissDialog();
                                if (onDownloadListener != null) onDownloadListener.onVideoPause();
                            } else {
                                if (onDownloadListenerBackground != null) onDownloadListenerBackground.onVideoPause();
                            }
                            break;
                        }

                        if (bytes_total != 0) {
                            dl_progress = (int) ((bytes_downloaded * 100L) / bytes_total);
                        }

                        if (dl_progress == 100) {
                            AppExecutors.getInstance().mainThread().execute(() -> {
                                if (showUi && downloadDialog != null) {
                                    downloadDialog.updateProgress(100);
                                    downloadDialog.updateVideoDownload("100 % Completed");
                                }
                                nextDownload(showUi, urls, randomId);
                            });
                            break;
                        } else if (showUi) {
                            AppExecutors.getInstance().mainThread().execute(() -> {
                                if (downloadDialog != null) {
                                    downloadDialog.updateProgress(dl_progress);
                                    downloadDialog.updateVideoDownload(dl_progress + " % Completed");
                                }
                            });
                        }
                    }
                }
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            }
        }).start();
    }

    private void nextDownload(boolean showUi, List<AdvertisementModel> urls, String id) {
        currentIndex++;
        videoIndex++;
        if (currentIndex < urls.size()) {
            if (showUi) downloadVideo(urls);
            else downloadVideoInBackground(urls);
        } else {
            if (showUi) {
                dismissDialog();
                if (onDownloadListener != null) onDownloadListener.onVideoSuccess(id + AdvertisementConstant.RemoveContainPath + ".mp4");
            } else {
                if (onDownloadListenerBackground != null) onDownloadListenerBackground.onVideoSuccess(id + AdvertisementConstant.RemoveContainPath + ".mp4");
            }
            AdvertisementUtils.compareAndDeleteOldVideos(kioskId, db);
        }
    }

    private void dismissDialog() {
        AppExecutors.getInstance().mainThread().execute(() -> {
            if (downloadDialog != null) downloadDialog.dismiss();
        });
    }

    private void updateVideosIdentifiers() {
        List<VideosIdentifierListDbModel> oldList = db.getVideoIdentifiers();
        AdvertisementUtils.updateVideosIdentifiers(oldList, db);
    }

    public interface onDownloadListener {
        void onVideoSuccess(String fileName);
        void onVideoPause();
        void onVideoFail();
    }

    public interface onDownloadListenerBackground {
        void onVideoSuccess(String fileName);
        void onVideoPause();
        void onVideoFail();
    }
}
