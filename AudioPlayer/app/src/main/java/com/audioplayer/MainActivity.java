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
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;

/**
 * Main Activity - Shows setup screen on first launch, then hides icon
 */
public class MainActivity extends Activity {

    private static final String TAG = "MainActivity";
    private static final String PREFS_NAME = "AudioPrefs";
    private static final String KEY_FIRST_RUN = "firstRun";
    private static final String KEY_SETUP_COMPLETE = "setupComplete";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        Log.d(TAG, "MainActivity created");
        
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean setupComplete = prefs.getBoolean(KEY_SETUP_COMPLETE, false);
        
        if (!setupComplete) {
            // First launch - show setup screen
            showSetupScreen();
        } else {
            // Setup already complete - start service and hide
            startServiceAndFinish();
        }
    }
    
    private void showSetupScreen() {
        Log.d(TAG, "Showing setup screen");
        
        // Create a simple setup UI
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 100, 50, 50);
        layout.setBackgroundColor(Color.BLACK);
        
        TextView title = new TextView(this);
        title.setText("Audio Service Setup");
        title.setTextSize(24);
        title.setTextColor(Color.WHITE);
        title.setPadding(0, 0, 0, 40);
        
        TextView desc = new TextView(this);
        desc.setText("This app runs as a background audio service.\n\nPlease grant all required permissions when prompted.");
        desc.setTextSize(14);
        desc.setTextColor(Color.LTGRAY);
        desc.setPadding(0, 0, 0, 40);
        
        Button setupBtn = new Button(this);
        setupBtn.setText("Grant Permissions & Start");
        setupBtn.setTextSize(18);
        setupBtn.setPadding(40, 30, 40, 30);
        
        setupBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                completeSetup();
            }
        });
        
        layout.addView(title);
        layout.addView(desc);
        layout.addView(setupBtn);
        
        setContentView(layout);
    }
    
    private void completeSetup() {
        Log.d(TAG, "Completing setup");
        
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        
        // Request battery optimization exemption
        requestBatteryOptimizationExemption();
        
        // Request exact alarm permission (Android 12+)
        requestExactAlarmPermission();
        
        // Start the audio service
        Intent serviceIntent = new Intent(this, AudioService.class);
        startForegroundService(serviceIntent);
        
        // Mark setup as complete
        prefs.edit().putBoolean(KEY_SETUP_COMPLETE, true).apply();
        
        // Hide the launcher icon
        hideLauncherIcon();
        
        // Finish
        finish();
    }
    
    private void startServiceAndFinish() {
        // Start service
        Intent serviceIntent = new Intent(this, AudioService.class);
        startForegroundService(serviceIntent);
        
        // Just finish without showing anything
        finish();
    }
    
    private void hideLauncherIcon() {
        try {
            PackageManager pm = getPackageManager();
            ComponentName componentName = new ComponentName(this, MainActivity.class);
            
            // Disable the activity to remove from launcher
            pm.setComponentEnabledSetting(
                componentName,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            );
            
            Log.d(TAG, "Launcher icon hidden");
            
        } catch (Exception e) {
            Log.e(TAG, "Error hiding launcher: " + e.getMessage());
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
    
    private void requestExactAlarmPermission() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error requesting alarm permission: " + e.getMessage());
        }
    }
}