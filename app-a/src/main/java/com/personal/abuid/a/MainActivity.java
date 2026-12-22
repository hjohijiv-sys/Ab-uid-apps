package com.personal.abuid.a;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Process;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Arrays;

public class MainActivity extends Activity {
    private static final String TARGET_PACKAGE = "com.google.android.calculator";
    private TextView info;
    private final android.os.Handler handler = new android.os.Handler();
    private final Runnable refresh = new Runnable() {
        @Override public void run() {
            int uid = Process.myUid();
            String[] packages = getPackageManager().getPackagesForUid(uid);
            String targetResult;
            try {
                ApplicationInfo target = getPackageManager().getApplicationInfo(TARGET_PACKAGE, 0);
                targetResult = "FOUND — UID " + target.uid;
            } catch (PackageManager.NameNotFoundException e) {
                targetResult = "NOT FOUND (possibly filtered by AppList Hider)";
            } catch (RuntimeException e) {
                targetResult = "QUERY ERROR: " + e.getClass().getSimpleName()
                    + ": " + e.getMessage();
            }

            info.setText("APP A\nPackage: " + getPackageName()
                + "\nUID: " + uid + "\nPID: " + Process.myPid()
                + "\nProcess: " + android.app.Application.getProcessName()
                + "\n\nPackages sharing this UID:\n"
                + (packages == null ? "null" : Arrays.toString(packages))
                + "\n\nCalculator visibility (" + TARGET_PACKAGE + "):\n"
                + targetResult
                + "\n\nHeartbeat service: check notification / logcat.");
            handler.postDelayed(this, 2000);
        }
    };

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
        setContentView(layout);
        handler.post(refresh);
    }

    @Override protected void onDestroy() {
        handler.removeCallbacks(refresh);
        super.onDestroy();
    }
}