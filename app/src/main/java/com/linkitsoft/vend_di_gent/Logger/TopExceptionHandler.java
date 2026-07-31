package com.linkitsoft.vend_di_gent.Logger;

import android.content.Context;
import android.content.Intent;

public class TopExceptionHandler implements Thread.UncaughtExceptionHandler {
    private Thread.UncaughtExceptionHandler defaultUEH;
    private Context app = null;
    Exception ex1 ;

    public TopExceptionHandler(Context app) {
        this.defaultUEH = Thread.getDefaultUncaughtExceptionHandler();
        this.app = app;

    }

    public void uncaughtException(Thread t, Throwable e) {
        Exception ex = new Exception(e);
        Logger.writeError(ex);

        restartApp(t,e);
    }
    private void restartApp(Thread t,Throwable e) {
        Intent intent = app.getPackageManager()
                .getLaunchIntentForPackage(app.getPackageName());
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_CLEAR_TASK
                    | Intent.FLAG_ACTIVITY_NEW_TASK);
            app.startActivity(intent);
        }
        defaultUEH.uncaughtException(t, e);
        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(0);
    }
}