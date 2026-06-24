package com.audioplayer;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;

/**
 * Main Activity - Shows setup screen on first launch, then hides icon
 */
public class MainActivity extends Activity {

    private static final String TAG = "MainActivity";
    private static final String PREFS_NAME = "AudioPrefs";
    private static final String KEY_SETUP_COMPLETE = "setupComplete";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        Log.d(TAG, "MainActivity created");
        
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean setupComplete = prefs.getBoolean(KEY_SETUP_COMPLETE, false);
        
        if (!setupComplete) {
            showSetupScreen();
        } else {
            startServiceAndFinish();
        }
    }
    
    private void showSetupScreen() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 100, 50, 50);
        layout.setBackgroundColor(Color.BLACK);
        layout.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ));
        
        TextView title = new TextView(this);
        title.setText("Audio Service Setup");
        title.setTextSize(24);
        title.setTextColor(Color.WHITE);
        
        TextView desc = new TextView(this);
        desc.setText("This app runs as a background audio service.\n\nTap the button below to grant permissions.");
        desc.setTextSize(14);
        desc.setTextColor(Color.LTGRAY);
        
        Button setupBtn = new Button(this);
        setupBtn.setText("Grant Permissions & Start");
        setupBtn.setTextSize(18);
        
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
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        } catch (Exception e) {
            Log.e(TAG, "Battery error: " + e.getMessage());
        }
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        } catch (Exception e) {
            Log.e(TAG, "Alarm error: " + e.getMessage());
        }
        
        Intent serviceIntent = new Intent(this, AudioService.class);
        startForegroundService(serviceIntent);
        
        prefs.edit().putBoolean(KEY_SETUP_COMPLETE, true).apply();
        
        hideLauncherIcon();
        finish();
    }
    
    private void startServiceAndFinish() {
        Intent serviceIntent = new Intent(this, AudioService.class);
        startForegroundService(serviceIntent);
        finish();
    }
    
    private void hideLauncherIcon() {
        try {
            PackageManager pm = getPackageManager();
            ComponentName componentName = new ComponentName(this, MainActivity.class);
            pm.setComponentEnabledSetting(
                componentName,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            );
        } catch (Exception e) {
            Log.e(TAG, "Hide error: " + e.getMessage());
        }
    }
}
