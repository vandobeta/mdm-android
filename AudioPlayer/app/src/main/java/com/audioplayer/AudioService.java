package com.audioplayer;

import android.app.AlarmManager;
import android.app.KeyguardManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.IBinder;
import android.os.Handler;
import android.os.PowerManager;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import androidx.core.app.NotificationCompat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import java.util.Calendar;

/**
 * Foreground Service that plays audio continuously at maximum volume,
 * detects volume changes and forces full volume, persists even when app is closed.
 */
public class AudioService extends Service implements AudioManager.OnAudioFocusChangeListener {

    private static final String TAG = "AudioService";
    private static final String CHANNEL_ID = "AudioPlayerChannel";
    private static final int NOTIFICATION_ID = 1;
    
    // Available audio tracks for day (6 AM - 6 PM) - day2 first after boot
    private static final String[] DAY_AUDIO_FILES = {
        "day2.mp3",  // First after boot (index 0)
        "day1.mp3"   // Second after 2 hours (index 1)
    };
    
    // Available audio tracks for night (6 PM - 6 AM) - starts at 11 PM
    private static final String[] NIGHT_AUDIO_FILES = {
        "night1.mp3",
        "night2.mp3"
    };
    
    private String currentAudioFile;
    private Random random = new Random();
    
    // Track selection state
    private boolean isFirstBoot = true;
    private int dayTrackIndex = 0;  // 0=day1, 1=day2 (after 2hrs)
    private int nightTrackIndex = 0;  // 0=night1, 1=night2
    private long bootTime = 0;
    
    private static final String PREFS_NAME = "AudioPrefs";
    private static final String KEY_DAY_INDEX = "dayTrackIndex";
    private static final String KEY_NIGHT_INDEX = "nightTrackIndex";
    private static final String KEY_BOOT_TIME = "bootTime";

    private MediaPlayer mediaPlayer;
    private AudioManager audioManager;
    private AudioFocusRequest audioFocusRequest;
    private AudioManagerStreamController streamController;
    
    // User presence detection
    private KeyguardManager keyguardManager;
    private PowerManager powerManager;
    private boolean wasUserPresent = false;
    
    private int originalVolume = -1;
    private boolean isPlaying = false;

    @Override
    public void onCreate() {
        super.onCreate();
        
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        streamController = new AudioManagerStreamController(audioManager);
        
        // Initialize keyguard and power managers for user presence detection
        keyguardManager = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
        powerManager = (PowerManager) getSystemService(Context.POWER_SERVICE);
        
        // Load saved state
        loadState();
        
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // Start as foreground service with minimal notification
        startForeground(NOTIFICATION_ID, createNotification());
        
        // Record boot time on first start
        if (bootTime == 0) {
            bootTime = System.currentTimeMillis();
            saveState();
        }
        
        // Check if we should play based on time since boot
        long elapsedHours = (System.currentTimeMillis() - bootTime) / (1000 * 60 * 60);
        
        // For day: don't play immediately, wait for scheduled time
        // For night: play at 11 PM (23:00)
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        
        if (shouldPlayNow(hour, elapsedHours)) {
            if (requestAudioFocus()) {
                startPlayback();
            }
            // Start volume monitoring
            startVolumeMonitoring();
        }
        
        // Schedule next track change
        scheduleNextTrackChange();
        
        // Return START_STICKY to keep service running
        return START_STICKY;
    }
    

    /**
     * Continuous monitoring loop that handles playback based on user presence and time
     */
    private void startPlaybackMonitoring(int initialHour, long initialElapsedHours) {
        final Handler handler = new Handler();
        
        Runnable runnable = new Runnable() {
            int hour = initialHour;
            long elapsedHours = initialElapsedHours;
            
            @Override
            public void run() {
                try {
                    int currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
                    long currentElapsed = (System.currentTimeMillis() - bootTime) / (1000 * 60 * 60);
                    
                    boolean userPresent = isUserPresent();
                    boolean shouldPlay = shouldPlayNow(currentHour, currentElapsed);
                    
                    if (!userPresent && shouldPlay) {
                        if (!isPlaying) {
                            Log.d(TAG, "Starting playback - user away and time is right");
                            if (requestAudioFocus()) {
                                startPlayback();
                            }
                        }
                        enforceVolume();
                    } else {
                        if (isPlaying) {
                            Log.d(TAG, "Stopping playback - user present or wrong time");
                            pausePlayback();
                        }
                    }
                    
                } catch (Exception e) {
                    Log.e(TAG, "Error in monitoring: " + e.getMessage());
                }
                
                handler.postDelayed(this, 2000);
            }
        };
        
        handler.post(runnable);
    }

    /**
     * Check if user is present (device is unlocked)
     * User is considered NOT present when:
     * - Screen is off, OR
     * - Keyguard is showing (device is locked)
     */
    private boolean isUserPresent() {
        try {
            // Check if screen is on
            boolean isScreenOn = powerManager.isScreenOn();
            
            // Check if keyguard is locked
            boolean isKeyguardLocked = keyguardManager.isKeyguardLocked();
            
            // User is present if screen is on AND keyguard is not locked
            boolean userPresent = isScreenOn && !isKeyguardLocked;
            
            Log.d(TAG, "User presence check - screenOn=" + isScreenOn + ", keyguardLocked=" + isKeyguardLocked + ", userPresent=" + userPresent);
            
            return userPresent;
            
        } catch (Exception e) {
            Log.e(TAG, "Error checking user presence: " + e.getMessage());
            // Default to user present on error to be safe
            return true;
        }
    }
    
    private boolean shouldPlayNow(int hour, long elapsedHours) {
        // Never play when user is present
        if (isUserPresent()) {
            Log.d(TAG, "User is present - not playing");
            return false;
        }
        
        // Daytime (6 AM - 6 PM)
        if (hour >= 6 && hour < 18) {
            // Don't play immediately after boot during day
            // Only play if 2+ hours passed OR it's not the initial boot
            return elapsedHours >= 2 || !isFirstBoot;
        } else {
            // Night time (6 PM - 6 AM)
            // Play at 11 PM (23:00) if at night
            return hour >= 23 || hour < 6;
        }
    }
    
    private void loadState() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        dayTrackIndex = prefs.getInt(KEY_DAY_INDEX, 0);
        nightTrackIndex = prefs.getInt(KEY_NIGHT_INDEX, 0);
        bootTime = prefs.getLong(KEY_BOOT_TIME, 0);
        isFirstBoot = (bootTime == 0);
    }
    
    private void saveState() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
            .putInt(KEY_DAY_INDEX, dayTrackIndex)
            .putInt(KEY_NIGHT_INDEX, nightTrackIndex)
            .putLong(KEY_BOOT_TIME, bootTime)
            .apply();
    }
    
    private void scheduleNextTrackChange() {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, AudioService.class);
        intent.setAction("com.audioplayer.TRACK_CHANGE");
        PendingIntent pendingIntent = PendingIntent.getService(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        
        // Schedule based on time of day
        if (hour >= 6 && hour < 18) {
            // Day - schedule for next 2 hours
            calendar.add(Calendar.HOUR_OF_DAY, 2);
        } else {
            // Night - schedule for 11 PM or next occurrence
            if (hour < 23) {
                calendar.set(Calendar.HOUR_OF_DAY, 23);
                calendar.set(Calendar.MINUTE, 0);
            } else {
                // Next day at 11 PM
                calendar.add(Calendar.DAY_OF_MONTH, 1);
                calendar.set(Calendar.HOUR_OF_DAY, 23);
                calendar.set(Calendar.MINUTE, 0);
            }
        }
        
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.getTimeInMillis(),
            pendingIntent
        );
        
        Log.d(TAG, "Scheduled next track change: " + calendar.getTime());
    }

    private void startPlayback() {
        try {
            // Release any existing player
            if (mediaPlayer != null) {
                mediaPlayer.release();
                mediaPlayer = null;
            }

            mediaPlayer = new MediaPlayer();
            
            // Set audio attributes for music playback
            mediaPlayer.setAudioAttributes(
                new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            );

            // Select a random track
            currentAudioFile = getRandomTrack();
            Log.d(TAG, "Selected track: " + currentAudioFile);

            // Open audio from assets
            android.content.res.AssetFileDescriptor afd = getAssets().openFd(currentAudioFile);
            mediaPlayer.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            afd.close();

            // Set up looping
            mediaPlayer.setLooping(true);

            // Set volume to maximum
            setMaxVolume();

            // Prepare and start
            mediaPlayer.prepare();
            mediaPlayer.start();
            isPlaying = true;

            Log.d(TAG, "Audio playback started: " + currentAudioFile);

        } catch (Exception e) {
            Log.e(TAG, "Error starting playback: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private String getRandomTrack() {
        // Get current time to determine day or night
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        
        String track;
        
        // Day: 6 AM to 6 PM, Night: 6 PM to 6 AM
        if (hour >= 6 && hour < 18) {
            // Daytime - use dayTrackIndex
            track = DAY_AUDIO_FILES[dayTrackIndex];
            // Increment for next time (loop back to 0 after last track)
            dayTrackIndex = (dayTrackIndex + 1) % DAY_AUDIO_FILES.length;
        } else {
            // Night time - use nightTrackIndex
            track = NIGHT_AUDIO_FILES[nightTrackIndex];
            // Increment for next time (loop back to 0 after last track)
            nightTrackIndex = (nightTrackIndex + 1) % NIGHT_AUDIO_FILES.length;
        }
        
        // Save updated index
        saveState();
        
        Log.d(TAG, "Selected track: " + track + " (dayIndex=" + dayTrackIndex + ", nightIndex=" + nightTrackIndex + ")");
        return track;
    }

    private void setMaxVolume() {
        try {
            // Save original volume if not saved
            if (originalVolume < 0) {
                originalVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
            }
            
            // Get maximum volume
            int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            
            // Set to maximum volume
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maxVolume, 0);
            
            // Also set volume on media player itself
            if (mediaPlayer != null) {
                mediaPlayer.setVolume(1.0f, 1.0f);
            }
            
            Log.d(TAG, "Volume set to maximum");
            
        } catch (Exception e) {
            Log.e(TAG, "Error setting volume: " + e.getMessage());
        }
    }

    private void startVolumeMonitoring() {
        // Use a handler to periodically check and enforce volume
        new android.os.Handler(getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isPlaying) {
                    // Check if user is now present - pause playback if they return
                    if (isUserPresent()) {
                        pausePlayback();
                        Log.d(TAG, "User returned - paused playback");
                    } else {
                        enforceVolume();
                    }
                    // Check every 500ms
                    new android.os.Handler(getMainLooper()).postDelayed(this, 500);
                }
            }
        }, 500);
    }
    
    private void pausePlayback() {
        try {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                Log.d(TAG, "Playback paused");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error pausing: " + e.getMessage());
        }
    }
    
    private void resumePlayback() {
        try {
            if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
                mediaPlayer.start();
                Log.d(TAG, "Playback resumed");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error resuming: " + e.getMessage());
        }
    }

    private void enforceVolume() {
        try {
            int currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
            int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            
            // If volume is not at maximum, force it back
            if (currentVolume < maxVolume) {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maxVolume, 0);
                Log.d(TAG, "Volume enforced to maximum");
            }
            
            // Also ensure media player volume is at max
            if (mediaPlayer != null) {
                mediaPlayer.setVolume(1.0f, 1.0f);
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error enforcing volume: " + e.getMessage());
        }
    }

    private boolean requestAudioFocus() {
        audioFocusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(
                    new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setOnAudioFocusChangeListener(this)
                .setWillPauseWhenDucked(false)
                .build();

        int result = audioManager.requestAudioFocus(audioFocusRequest);
        return result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
    }

    @Override
    public void onAudioFocusChange(int focusChange) {
        switch (focusChange) {
            case AudioManager.AUDIOFOCUS_GAIN:
                // Regained focus - restart if needed
                if (mediaPlayer != null && !isPlaying) {
                    mediaPlayer.start();
                    isPlaying = true;
                }
                // Reset volume to max on focus gain
                setMaxVolume();
                break;
                
            case AudioManager.AUDIOFOCUS_LOSS:
                // Lost focus - restart playback (continue playing)
                if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
                    mediaPlayer.start();
                    isPlaying = true;
                }
                setMaxVolume();
                break;
                
            case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT:
            case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK:
                // Temporary loss - restart playback
                if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
                    mediaPlayer.start();
                    isPlaying = true;
                }
                setMaxVolume();
                break;
        }
    }

    private void createNotificationChannel() {
        // Create a secret channel that's hidden from the user
        NotificationChannel channel = new NotificationChannel(
            CHANNEL_ID,
            "System Service",
            NotificationManager.IMPORTANCE_LOW
        );
        channel.setDescription("System service");
        channel.setShowBadge(false);
        channel.setSound(null, null);
        channel.enableVibration(false);
        channel.setImportance(NotificationManager.IMPORTANCE_LOW);
        
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.createNotificationChannel(channel);
        }
    }

    private Notification createNotification() {
        // Create a completely invisible notification
        // Use a system icon that won't be visible
        Intent notificationIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("")
                .setContentText("")
                .setSmallIcon(android.R.color.transparent)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_MIN)
                .setOngoing(true)
                .setCategory(NotificationCompat.CATEGORY_SERVICE)
                .setVisibility(NotificationCompat.VISIBILITY_SECRET)
                .setSound(null)
                .build();
    }

    @Override
    public void onDestroy() {
        isPlaying = false;
        
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
            } catch (Exception e) {
                Log.e(TAG, "Error releasing media player: " + e.getMessage());
            }
            mediaPlayer = null;
        }

        if (audioFocusRequest != null) {
            try {
                audioManager.abandonAudioFocusRequest(audioFocusRequest);
            } catch (Exception e) {
                Log.e(TAG, "Error abandoning audio focus: " + e.getMessage());
            }
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}

/**
 * Helper class to manage audio stream volume control
 */
class AudioManagerStreamController {
    private final AudioManager audioManager;
    
    public AudioManagerStreamController(AudioManager audioManager) {
        this.audioManager = audioManager;
    }
    
    public void setStreamVolumeToMax() {
        int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maxVolume, 0);
    }
    
    public int getCurrentVolume() {
        return audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
    }
    
    public int getMaxVolume() {
        return audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
    }
}