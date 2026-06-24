package com.audioplayer;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.util.Log;

/**
 * Monitors package changes to ensure service stays running
 */
public class PackageReceiver extends BroadcastReceiver {
    private static final String TAG = "PackageReceiver";
    
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        Log.d(TAG, "Package action: " + action);
        
        // Restart service if our package was updated or removed/reinstalled
        if (Intent.ACTION_PACKAGE_REPLACED.equals(action)) {
            Intent serviceIntent = new Intent(context, AudioService.class);
            context.startForegroundService(serviceIntent);
        }
    }
}