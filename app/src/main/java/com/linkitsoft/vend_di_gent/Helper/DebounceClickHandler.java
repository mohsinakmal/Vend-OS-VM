package com.linkitsoft.vend_di_gent.Helper;

public class DebounceClickHandler {
    private static final long MIN_CLICK_INTERVAL = 600;
    private long lastClickTime = 0;

    private static DebounceClickHandler instance;

    private DebounceClickHandler() {
    }

    public static DebounceClickHandler getInstance() {
        if (instance == null) {
            instance = new DebounceClickHandler();
        }
        return instance;
    }

    public boolean isAllowed() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastClickTime < MIN_CLICK_INTERVAL) {
            return false;
        }
        lastClickTime = currentTime;
        return true;
    }
}

