package com.linkitsoft.vend_di_gent.Service;

import android.app.Application;
import android.content.Context;
import com.android.volley.toolbox.Volley;
import com.linkitsoft.vend_di_gent.Helper.LocalDataManager;
import com.linkitsoft.vend_di_gent.Logger.TopExceptionHandler;

public class VMRequest extends Application {

    private static VMRequest instance;
    private com.android.volley.RequestQueue requestQueue;
    public static Context context;


    @Override public void onCreate() {
        super.onCreate();
        context = VMRequest.this;
        LocalDataManager.createInstance(this);
        instance = this;
        Thread.setDefaultUncaughtExceptionHandler(new TopExceptionHandler(instance));
        requestQueue = Volley.newRequestQueue(getApplicationContext());

    }

    public static synchronized VMRequest getInstance() {
        return instance;
    }

    public com.android.volley.RequestQueue getRequestQueue() {
        return requestQueue;
    }
}
