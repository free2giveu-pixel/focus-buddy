package com.focus.buddy;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.SharedPreferences;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;
import java.util.HashSet;

public class BlockerService extends AccessibilityService {
    @Override
    protected void onServiceConnected() {
        AccessibilityServiceInfo info = new AccessibilityServiceInfo();
        info.eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED;
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC;
        setServiceInfo(info);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        CharSequence pkg = event.getPackageName();
        if (pkg == null) return;
        SharedPreferences prefs = getSharedPreferences("fb", MODE_PRIVATE);
        if (System.currentTimeMillis() < prefs.getLong("end", 0)
                && prefs.getStringSet("apps", new HashSet<String>()).contains(pkg.toString())) {
            performGlobalAction(GLOBAL_ACTION_HOME);
            Toast.makeText(this, "Blocked. Stay focused!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onInterrupt() { }
}
