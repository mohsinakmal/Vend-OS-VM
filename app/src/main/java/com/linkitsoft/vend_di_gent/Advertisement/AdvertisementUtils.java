package com.linkitsoft.vend_di_gent.Advertisement;

import android.util.Log;

import com.linkitsoft.vend_di_gent.DbModels.VideosIdentifierListDbModel;
import com.linkitsoft.vend_di_gent.Helper.AppExecutors;
import com.linkitsoft.vend_di_gent.SqlLiteDb.VendingDatabase;

import java.io.File;
import java.util.List;

public class AdvertisementUtils {

    private static final String TAG = "AdvertisementUtils";

    public static void updateVideosIdentifiers(List<VideosIdentifierListDbModel> oldVideosIdentifierListDbModels, VendingDatabase dbHandler) {
        if (oldVideosIdentifierListDbModels != null && !oldVideosIdentifierListDbModels.isEmpty()) {
            for (VideosIdentifierListDbModel vd : oldVideosIdentifierListDbModels) {
                vd.setIsDownloaded(0);
                dbHandler.updateVideoIdentifier(vd);
            }
        } else {
            Log.d(TAG, "no videos available in db");
        }
    }

    public static void compareAndDeleteOldVideos(File folder, List<VideosIdentifierListDbModel> videosFromDb) {
        AppExecutors.getInstance().diskIO().execute(() -> {
            try {
                String[] files = folder.list();
                if (files == null) return;

                for (String fileName : files) {
                    for (VideosIdentifierListDbModel dbVideo : videosFromDb) {
                        if (fileName.contains(dbVideo.getKey())) {
                            if (dbVideo.getIsDownloaded() == 0 && fileName.contains(AdvertisementConstant.RemoveContainPath)) {
                                File fileToDelete = new File(folder, fileName);
                                if (fileToDelete.exists() && fileToDelete.delete()) {
                                    Log.d(TAG, "Deleted old video: " + fileName);
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Error cleaning videos", e);
            }
        });
    }

    public static void deleteAllVideos(File folder) {
        AppExecutors.getInstance().diskIO().execute(() -> {
            String[] files = folder.list();
            if (files != null) {
                for (String fileName : files) {
                    if (fileName.contains(AdvertisementConstant.RemoveContainPath)) {
                        File file = new File(folder, fileName);
                        if (file.exists() && file.delete()) {
                            Log.d(TAG, "Deleted video: " + fileName);
                        }
                    }
                }
            }
        });
    }

    public static void compareAndDeleteOldVideos(String kioskId, VendingDatabase db) {
        List<VideosIdentifierListDbModel> dbVideos = db.getVideoIdentifiers();
        compareAndDeleteOldVideos(AdvertisementConstant.VIDEOS_FOLDER, dbVideos);
    }
}
