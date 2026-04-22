package com.audioplayer;

import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.view.View;

/**
 * Main Activity - Launches the audio service and immediately hides/disables itself
 * to act as a hidden background app.
 */
public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Start the audio service
        Intent serviceIntent = new Intent(this, AudioService.class);
        startForegroundService(serviceIntent);
        
        // Immediately hide this activity from launcher by disabling its launcher component
        disableLauncherComponent();
        
        // Finish and remove from recent apps
        finish();
    }
    
    private void disableLauncherComponent() {
        // Disable the launcher activity so it doesn't appear in recent apps
        PackageManager pm = getPackageManager();
        ComponentName componentName = new ComponentName(this, MainActivity.class);
        
        // Disable the activity
        pm.setComponentEnabledSetting(
            componentName,
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP
        );
    }
}