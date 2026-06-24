package com.audioplayer;

import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.util.Log;
import android.view.View;

/**
 * Main Activity - Launches the audio service and immediately hides/disables itself
 * to act as a hidden background app. No launcher icon.
 */
public class MainActivity extends Activity {

    private static final String TAG = "MainActivity";
    private static final String PREFS_NAME = "AudioPrefs";
    private static final String KEY_FIRST_RUN = "firstRun";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        Log.d(TAG, "MainActivity created");
        
        // Start the audio service
        Intent serviceIntent = new Intent(this, AudioService.class);
        startForegroundService(serviceIntent);
        
        // Check if this is first run
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean firstRun = prefs.getBoolean(KEY_FIRST_RUN, true);
        
        if (firstRun) {
            // Disable launcher icon on first run
            disableLauncherComponent();
            prefs.edit().putBoolean(KEY_FIRST_RUN, false).apply();
            
            // Request battery optimization exemption
            requestBatteryOptimizationExemption();
            
            Log.d(TAG, "First run - disabled launcher icon");
        }
        
        // Finish immediately
        finish();
    }
    
    private void disableLauncherComponent() {
        try {
            PackageManager pm = getPackageManager();
            ComponentName componentName = new ComponentName(this, MainActivity.class);
            
            // Disable the activity to remove from launcher
            pm.setComponentEnabledSetting(
                componentName,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            );
            
            Log.d(TAG, "Launcher component disabled");
            
        } catch (Exception e) {
            Log.e(TAG, "Error disabling launcher: " + e.getMessage());
        }
    }
    
    private void requestBatteryOptimizationExemption() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error requesting battery exemption: " + e.getMessage());
        }
    }
}