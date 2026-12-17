package com.personal.abuid.a;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Process;
import android.util.Log;

public class HeartbeatService extends Service {
    private static final String TAG = "AbUidProbeA";
    private static final String CHANNEL = "ab_uid_probe";
    private final Handler handler = new Handler();
    private final Runnable beat = new Runnable() {
        @Override public void run() {
            Log.i(TAG, "HEARTBEAT package=" + getPackageName()
                + " uid=" + Process.myUid() + " pid=" + Process.myPid());
            handler.postDelayed(this, 3000);
        }
    };

    @Override public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = getSystemService(NotificationManager.class);
            nm.createNotificationChannel(new NotificationChannel(CHANNEL, "UID probe", NotificationManager.IMPORTANCE_LOW));
            Notification n = new Notification.Builder(this, CHANNEL)
                .setSmallIcon(android.R.drawable.stat_notify_sync)
                .setContentTitle("UID Test A running")
                .setContentText("Heartbeat active")
                .build();
            startForeground(1, n);
        }
        handler.post(beat);
    }
    @Override public int onStartCommand(Intent i, int f, int id) { return START_STICKY; }
    @Override public void onDestroy() { handler.removeCallbacks(beat); super.onDestroy(); }
    @Override public IBinder onBind(Intent i) { return null; }
}
