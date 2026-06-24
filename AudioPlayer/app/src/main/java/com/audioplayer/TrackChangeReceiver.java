package com.audioplayer;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/**
 * Receives scheduled track change alarms and restarts playback with next track
 */
public class TrackChangeReceiver extends BroadcastReceiver {
    private static final String TAG = "TrackChangeReceiver";
    
    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "Track change alarm received");
        
        // Start AudioService to play next track
        Intent serviceIntent = new Intent(context, AudioService.class);
        context.startForegroundService(serviceIntent);
    }
}