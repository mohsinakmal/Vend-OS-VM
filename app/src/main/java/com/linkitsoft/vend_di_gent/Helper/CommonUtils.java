package com.linkitsoft.vend_di_gent.Helper;

import android.os.Build;
import android.util.Log;
import android.view.View;

import androidx.annotation.RequiresApi;

import java.io.DataOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;

public class CommonUtils {

    @RequiresApi(api = Build.VERSION_CODES.O)
    public static String getDateISO() {
        ZonedDateTime utcDateTime = ZonedDateTime.now(ZoneOffset.UTC);
        DateTimeFormatter formatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
        Log.d("umar lis ", " ISO format " + utcDateTime.format(formatter).toString());
        return utcDateTime.format(formatter);
    }

    public static String getDate() {
        DateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        String date = df.format(Calendar.getInstance().getTime());
        return date;
    }


    public static String formatTwoDecimal(double value) {
        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(2, RoundingMode.DOWN);
        return  bd.toPlainString();
    }


    public static String formatPhoneNumber(String rawNumber) {
        // Only add "1" if the rawNumber doesn't start with "1" and has less than 10 digits
        if (!rawNumber.startsWith("1") && rawNumber.length() <= 10) {
            rawNumber = "1" + rawNumber;
        }

        StringBuilder formatted = new StringBuilder("+");

        // Add the country code
        formatted.append(rawNumber.substring(0, 1));

        // Format for 3-3-4 digits
        if (rawNumber.length() >= 2) {
            formatted.append("-").append(rawNumber.substring(1, Math.min(4, rawNumber.length())));
        }

        if (rawNumber.length() >= 5) {
            formatted.append("-").append(rawNumber.substring(4, Math.min(7, rawNumber.length())));
        }

        if (rawNumber.length() >= 8) {
            formatted.append("-").append(rawNumber.substring(7, Math.min(11, rawNumber.length())));
        }

        return formatted.toString();
    }
    public static int hide_system_bars(View view) {
        return view.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | view.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | view.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | view.SYSTEM_UI_FLAG_FULLSCREEN
                | view.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
    }

    public static String getErrorMessageForStatusCode(int statusCode) {
        switch (statusCode) {
            case 400:
                return "Invalid request. Please check your input.";
            case 401:
                return "Unauthorized. Please log in again.";
            case 403:
                return "You don’t have permission to perform this action.";
            case 404:
                return "Requested resource not found.";
            case 500:
                return "Server error. Please try again later.";
            default:
                return "An unexpected error occurred.";
        }
    }

    public static String getSequenceNo(){
        long sequenceNo = 0;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            sequenceNo = Instant.now().toEpochMilli();
        }
        return String.valueOf(sequenceNo);
    }



    public static void restartVM() {
        try {
            Process process = Runtime.getRuntime().exec("su");
            DataOutputStream os = new DataOutputStream(process.getOutputStream());
            os.writeBytes("reboot\n");
            os.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}
