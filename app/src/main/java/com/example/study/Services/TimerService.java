package com.example.study.Services;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.core.app.NotificationCompat;

import com.example.study.Pages.TimerActivity;

import java.util.Locale;

public class TimerService extends Service {

    public static final String ACTION_START = "com.example.study.action.START";
    public static final String ACTION_PAUSE = "com.example.study.action.PAUSE";
    public static final String ACTION_RESUME = "com.example.study.action.RESUME";

    public static final String EXTRA_SESSION_MILLIS = "session_millis";
    public static final String EXTRA_SHORT_BREAK_MILLIS = "short_break_millis";
    public static final String EXTRA_LONG_BREAK_MILLIS = "long_break_millis";

    private static final String CHANNEL_ID = "pomodoro_timer";
    private static final int NOTIFICATION_ID = 1;
    private static final String PREFS_NAME = "pomodoro_timer_state";

    private static final long DEFAULT_SESSION = 25 * 60 * 1000L;
    private static final long DEFAULT_SHORT_BREAK = 5 * 60 * 1000L;
    private static final long DEFAULT_LONG_BREAK = 15 * 60 * 1000L;
    private static final long MAX_DURATION = 9999 * 60 * 1000L;

    private enum Phase { SESSION, SHORT_BREAK, LONG_BREAK }

    public static class TimerState {
        public final String phaseLabel;
        public final long remainingMillis;
        public final boolean running;
        public final boolean started;
        public final int completedSessions;

        public TimerState(String label, long remaining, boolean running,
                          boolean started, int completed) {
            phaseLabel = label;
            remainingMillis = remaining;
            this.running = running;
            this.started = started;
            completedSessions = completed;
        }
    }

    public interface Listener {
        void onTimerStateChanged(TimerState state);
    }

    public class LocalBinder extends Binder {
        public TimerService getService() {
            return TimerService.this;
        }
    }

    private final IBinder binder = new LocalBinder();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private Phase phase = Phase.SESSION;
    private long sessionMillis = DEFAULT_SESSION;
    private long shortBreakMillis = DEFAULT_SHORT_BREAK;
    private long longBreakMillis = DEFAULT_LONG_BREAK;
    private long remainingMillis = DEFAULT_SESSION;
    private long endTimeWallClock;
    private int completedSessions;
    private boolean running;
    private boolean started;
    private boolean foreground;

    private Listener listener;
    private ToneGenerator toneGenerator;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            if (!running) return;

            remainingMillis = getRemainingTime();
            if (remainingMillis <= 0) {
                finishPhase();
            } else {
                saveState();
                publishState();
                handler.postDelayed(this, 1000);
            }
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        toneGenerator = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100);
        loadState();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        ensureForeground();

        String action = intent == null ? null : intent.getAction();

        if (ACTION_START.equals(action)) {
            long session = intent.getLongExtra(EXTRA_SESSION_MILLIS, DEFAULT_SESSION);
            long shortBreak = intent.getLongExtra(EXTRA_SHORT_BREAK_MILLIS, DEFAULT_SHORT_BREAK);
            long longBreak = intent.getLongExtra(EXTRA_LONG_BREAK_MILLIS, DEFAULT_LONG_BREAK);

            if (isValidDuration(session) && isValidDuration(shortBreak)
                    && isValidDuration(longBreak)) {
                sessionMillis = session;
                shortBreakMillis = shortBreak;
                longBreakMillis = longBreak;
                startNewSession();
            } else {
                publishState();
            }
        } else if (ACTION_PAUSE.equals(action)) {
            pause();
        } else if (ACTION_RESUME.equals(action)) {
            resume();
        } else if (running) {
            if (getRemainingTime() <= 0) {
                finishPhase();
            } else {
                scheduleTicker();
                publishState();
            }
        } else {
            publishState();
        }

        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    public void setListener(Listener listener) {
        this.listener = listener;
        if (listener != null) listener.onTimerStateChanged(getTimerState());
    }

    public void clearListener() {
        listener = null;
    }

    public long getSessionMillis() {
        return sessionMillis;
    }

    public long getShortBreakMillis() {
        return shortBreakMillis;
    }

    public long getLongBreakMillis() {
        return longBreakMillis;
    }

    public TimerState getTimerState() {
        return new TimerState(
                getPhaseLabel(), getRemainingTime(), running, started, completedSessions);
    }

    public void resume() {
        if (running) return;

        if (remainingMillis <= 0) remainingMillis = getDuration();

        started = true;
        running = true;
        endTimeWallClock = System.currentTimeMillis() + remainingMillis;

        saveState();
        scheduleTicker();
        publishState();
    }

    public void pause() {
        if (!running) return;

        remainingMillis = getRemainingTime();
        running = false;
        endTimeWallClock = 0;
        handler.removeCallbacks(ticker);

        saveState();
        publishState();
    }

    public void reset() {
        handler.removeCallbacks(ticker);

        running = false;
        started = false;
        phase = Phase.SESSION;
        completedSessions = 0;
        sessionMillis = DEFAULT_SESSION;
        shortBreakMillis = DEFAULT_SHORT_BREAK;
        longBreakMillis = DEFAULT_LONG_BREAK;
        remainingMillis = sessionMillis;
        endTimeWallClock = 0;

        saveState();
        publishState();
    }

    private void startNewSession() {
        handler.removeCallbacks(ticker);
        phase = Phase.SESSION;
        completedSessions = 0;
        remainingMillis = sessionMillis;
        started = false;
        running = false;
        resume();
    }

    private long getRemainingTime() {
        return running
                ? Math.max(0, endTimeWallClock - System.currentTimeMillis())
                : remainingMillis;
    }

    private long getDuration() {
        switch (phase) {
            case SHORT_BREAK: return shortBreakMillis;
            case LONG_BREAK: return longBreakMillis;
            default: return sessionMillis;
        }
    }

    private void finishPhase() {
        handler.removeCallbacks(ticker);
        running = false;
        endTimeWallClock = 0;
        remainingMillis = 0;

        if (toneGenerator != null) {
            toneGenerator.startTone(ToneGenerator.TONE_PROP_ACK, 500);
        }

        if (phase == Phase.SESSION) {
            completedSessions++;
            phase = completedSessions % 4 == 0 ? Phase.LONG_BREAK : Phase.SHORT_BREAK;
        } else {
            phase = Phase.SESSION;
        }

        remainingMillis = getDuration();
        saveState();
        publishState();
    }

    private String getPhaseLabel() {
        switch (phase) {
            case SHORT_BREAK: return "Break";
            case LONG_BREAK: return "Long Break";
            default: return "Session";
        }
    }

    private void scheduleTicker() {
        handler.removeCallbacks(ticker);
        handler.post(ticker);
    }

    private void publishState() {
        TimerState state = getTimerState();

        if (foreground) {
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.notify(NOTIFICATION_ID, buildNotification(state));
        }

        if (listener != null) listener.onTimerStateChanged(state);
    }

    private void ensureForeground() {
        if (foreground) return;
        startForeground(NOTIFICATION_ID, buildNotification(getTimerState()));
        foreground = true;
    }

    private Notification buildNotification(TimerState state) {
        Intent openIntent = new Intent(this, TimerActivity.class);
        openIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        PendingIntent contentIntent = PendingIntent.getActivity(
                this, 0, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        boolean isRunning = state.running;
        Intent actionIntent = new Intent(this, TimerService.class)
                .setAction(isRunning ? ACTION_PAUSE : ACTION_RESUME);

        PendingIntent actionPendingIntent = PendingIntent.getService(
                this, isRunning ? 1 : 2, actionIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(state.phaseLabel + " · " + formatTime(state.remainingMillis))
                .setContentText(isRunning ? "Timer running" : "Paused or ready")
                .setContentIntent(contentIntent)
                .addAction(0, isRunning ? "Pause" : "Resume", actionPendingIntent)
                .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .build();
    }

    private String formatTime(long millis) {
        long seconds = (millis + 999) / 1000;
        return String.format(Locale.getDefault(), "%02d:%02d", seconds / 60, seconds % 60);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;

        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, "Pomodoro timer", NotificationManager.IMPORTANCE_LOW);
        channel.setDescription("Shows the running Pomodoro timer");

        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) manager.createNotificationChannel(channel);
    }

    private boolean isValidDuration(long duration) {
        return duration > 0 && duration <= MAX_DURATION;
    }

    private void saveState() {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit()
                .putString("phase", phase.name())
                .putLong("sessionMillis", sessionMillis)
                .putLong("shortBreakMillis", shortBreakMillis)
                .putLong("longBreakMillis", longBreakMillis)
                .putLong("remainingMillis", remainingMillis)
                .putLong("endTimeWallClock", endTimeWallClock)
                .putInt("completedSessions", completedSessions)
                .putBoolean("running", running)
                .putBoolean("started", started)
                .apply();
    }

    private void loadState() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        try {
            phase = Phase.valueOf(prefs.getString("phase", Phase.SESSION.name()));
        } catch (IllegalArgumentException | NullPointerException e) {
            phase = Phase.SESSION;
        }

        sessionMillis = prefs.getLong("sessionMillis", DEFAULT_SESSION);
        shortBreakMillis = prefs.getLong("shortBreakMillis", DEFAULT_SHORT_BREAK);
        longBreakMillis = prefs.getLong("longBreakMillis", DEFAULT_LONG_BREAK);
        remainingMillis = prefs.getLong("remainingMillis", sessionMillis);
        completedSessions = Math.max(0, prefs.getInt("completedSessions", 0));
        started = prefs.getBoolean("started", false);
        running = prefs.getBoolean("running", false);

        if (!isValidDuration(sessionMillis)) sessionMillis = DEFAULT_SESSION;
        if (!isValidDuration(shortBreakMillis)) shortBreakMillis = DEFAULT_SHORT_BREAK;
        if (!isValidDuration(longBreakMillis)) longBreakMillis = DEFAULT_LONG_BREAK;

        if (running && prefs.contains("endTimeWallClock")) {
            endTimeWallClock = prefs.getLong("endTimeWallClock", 0);
            remainingMillis = Math.max(0, endTimeWallClock - System.currentTimeMillis());
        } else {
            // Older saved state has no reboot-safe deadline; restore it paused.
            running = false;
            endTimeWallClock = 0;
        }
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(ticker);
        saveState();

        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
        }

        super.onDestroy();
    }
}
