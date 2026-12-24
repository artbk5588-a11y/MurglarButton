package com.artem.murglarbutton;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

public class ScreenTrackerService extends AccessibilityService {
    private static volatile String currentPackage = "";
    private static volatile String currentClass = "";

    public static String getCurrentPackage() { return currentPackage; }
    public static String getCurrentClass() { return currentClass; }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        CharSequence pkg = event.getPackageName();
        CharSequence cls = event.getClassName();
        currentPackage = pkg == null ? "" : pkg.toString();
        currentClass = cls == null ? "" : cls.toString();
    }

    @Override public void onInterrupt() {
        currentPackage = "";
        currentClass = "";
    }
}
