package com.personal.abuid.a;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Process;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Arrays;

public class MainActivity extends Activity {
    private TextView info;
    private final android.os.Handler handler = new android.os.Handler();
    private final Runnable refresh = new Runnable() {
        @Override public void run() {
            int uid = Process.myUid();
            String[] packages = getPackageManager().getPackagesForUid(uid);
            info.setText("APP A\nPackage: " + getPackageName()
                + "\nUID: " + uid + "\nPID: " + Process.myPid()
                + "\nPackages sharing this UID:\n"
                + (packages == null ? "null" : Arrays.toString(packages))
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
