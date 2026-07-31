package com.linkitsoft.vend_di_gent.Constants;

import android.os.Environment;

import java.io.File;

public class AppConstants {

    public static String TAG_LOGIN = "login vm: ";
    public static String API_ERROR_MSG = "Server error. Please try again later.";
    public static String pinText = "9856";

    public static String PAYMENT_TYPE_NAME_CARD = "Card";
    public static int PAYMENT_TYPE_CARD = 2;

    public static File ssFolder = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES) + "/VEND-DI-GENT_screenshort/");

    public static File DOWNLOAD_APK_FOLDER = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);


    public static int ADVERTISEMENT_TYPE = 0;
    public static int BANNER_ONLY = 1;
    public static int VIDEO_ONLY = 2;

}
