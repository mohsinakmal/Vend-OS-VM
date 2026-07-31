package com.linkitsoft.vend_di_gent.Advertisement;

import android.os.Environment;

import java.io.File;

public class AdvertisementConstant {
    public static File VIDEOS_FOLDER = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES) + "/VENDIGENT/");
    public static String RemoveContainPath = "VENDIGENT";
}
