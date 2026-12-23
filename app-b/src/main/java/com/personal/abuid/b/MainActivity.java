package com.personal.abuid.b;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Process;
import android.util.Log;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Arrays;

public class MainActivity extends Activity {
    private static final String TAG = "AbUidProbeB";
    private TextView info;
    private final android.os.Handler handler = new android.os.Handler();
    private final Runnable refresh = new Runnable() {
        @Override public void run() {
            int uid = Process.myUid();
            String[] packages = getPackageManager().getPackagesForUid(uid);
            info.setText("APP B\\nPackage: " + getPackageName()
                + "\\nUID: " + uid + "\\nPID: " + Process.myPid()
                + "\\nPackages sharing this UID:\\n"
                + (packages == null ? "null" : Arrays.toString(packages))
                + "\\n\\nHeartbeat service: check notification / logcat.");
            handler.postDelayed(this, 2000);
        }
    };

    private void runTest(String name, Runnable action) {
        try {
            action.run();
            Log.i(TAG, "SELF_TEST " + name + " RESULT=CALL_RETURNED");
            Toast.makeText(this, name + ": call returned", Toast.LENGTH_SHORT).show();
        } catch (Throwable e) {
            Log.e(TAG, "SELF_TEST " + name + " RESULT=FAILED", e);
            Toast.makeText(this, name + ": " + e.getClass().getSimpleName(),
                Toast.LENGTH_LONG).show();
        }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 32, 24, 24);
        info = new TextView(this);
        info.setTextSize(17);
        layout.addView(info);

        Button start = new Button(this);
        start.setText("Start heartbeat");
        start.setOnClickListener(v -> startService(new Intent(this, HeartbeatService.class)));
        layout.addView(start);
        Button stop = new Button(this);
        stop.setText("Stop heartbeat");
        stop.setOnClickListener(v -> stopService(new Intent(this, HeartbeatService.class)));
        layout.addView(stop);

        Button enableApp = new Button(this);
        enableApp.setText("Test: enable Test A");
        enableApp.setOnClickListener(v -> runTest("enable-target-app", () ->
            getPackageManager().setApplicationEnabledSetting("com.personal.abuid.a",
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP)));
        layout.addView(enableApp);

        Button disableApp = new Button(this);
        disableApp.setText("Test: disable Test A");
        disableApp.setOnClickListener(v -> runTest("disable-target-app", () ->
            getPackageManager().setApplicationEnabledSetting("com.personal.abuid.a",
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER,
                PackageManager.DONT_KILL_APP)));
        layout.addView(disableApp);

        Button enableComponent = new Button(this);
        enableComponent.setText("Test: enable Test A MainActivity");
        enableComponent.setOnClickListener(v -> runTest("enable-own-component", () ->
            getPackageManager().setComponentEnabledSetting(
                new ComponentName("com.personal.abuid.a", "com.personal.abuid.a.MainActivity"),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP)));
        layout.addView(enableComponent);

        Button disableComponent = new Button(this);
        disableComponent.setText("Test: disable Test A MainActivity");
        disableComponent.setOnClickListener(v -> runTest("disable-own-component", () ->
            getPackageManager().setComponentEnabledSetting(
                new ComponentName("com.personal.abuid.a", "com.personal.abuid.a.MainActivity"),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP)));
        layout.addView(disableComponent);

        Button clearData = new Button(this);
        clearData.setText("Test: clear own app data (last)");
        clearData.setOnClickListener(v -> runTest("clear-own-data", () -> {
            ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
            boolean accepted = am.clearApplicationUserData();
            Log.i(TAG, "SELF_TEST clear-own-data accepted=" + accepted);
        }));
        layout.addView(clearData);

        setContentView(layout);
        handler.post(refresh);
    }

    @Override protected void onDestroy() {
        handler.removeCallbacks(refresh);
        super.onDestroy();
    }
}
