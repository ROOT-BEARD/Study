package com.example.study.Pages;

import android.Manifest;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.widget.EditText;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.study.R;
import com.example.study.Services.TimerService;
import com.example.study.databinding.ActivityTimerBinding;

import java.util.Locale;

public class TimerActivity extends AppCompatActivity {

    private ActivityTimerBinding binding;
    private TimerService timerService;
    private boolean bound;
    private boolean pendingResume;
    private ActivityResultLauncher<String> notificationPermissionLauncher;

    private final ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            timerService = ((TimerService.LocalBinder) service).getService();
            bound = true;

            updateDurationFields();
            timerService.setListener(TimerActivity.this::showTimerState);
            showTimerState(timerService.getTimerState());
            setControlsEnabled(true);
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            timerService = null;
            bound = false;
            setControlsEnabled(false);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTimerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setControlsEnabled(false);
        setDurationFieldsEnabled(true);

        notificationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (granted) startTimer();
                }
        );

        binding.startStopButton.setOnClickListener(v -> {
            if (timerService == null) return;

            TimerService.TimerState state = timerService.getTimerState();
            pendingResume = state.started && !state.running;

            if (state.running) {
                timerService.pause();
            } else {
                requestNotificationPermission();
            }
        });

        binding.resetButton.setOnClickListener(v -> {
            if (timerService != null) {
                timerService.reset();
                updateDurationFields();
            }
        });

        binding.timerBackButton.setOnClickListener(v -> finish());
    }

    @Override
    protected void onStart() {
        super.onStart();
        bindService(new Intent(this, TimerService.class), serviceConnection, BIND_AUTO_CREATE);
    }

    @Override
    protected void onStop() {
        if (bound) {
            timerService.clearListener();
            unbindService(serviceConnection);
            timerService = null;
            bound = false;
        }
        super.onStop();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        } else {
            startTimer();
        }
    }

    private void startTimer() {
        Intent intent = new Intent(this, TimerService.class);

        if (pendingResume) {
            intent.setAction(TimerService.ACTION_RESUME);
        } else {
            long session = readDurationMillis(binding.sessionInput);
            long shortBreak = readDurationMillis(binding.breakInput);
            long longBreak = readDurationMillis(binding.longBreakInput);

            if (session <= 0 || shortBreak <= 0 || longBreak <= 0) return;

            intent.setAction(TimerService.ACTION_START);
            intent.putExtra(TimerService.EXTRA_SESSION_MILLIS, session);
            intent.putExtra(TimerService.EXTRA_SHORT_BREAK_MILLIS, shortBreak);
            intent.putExtra(TimerService.EXTRA_LONG_BREAK_MILLIS, longBreak);
        }

        ContextCompat.startForegroundService(this, intent);
    }

    private void showTimerState(TimerService.TimerState state) {
        binding.timerLabel.setText(state.phaseLabel);
        binding.timerView.setText(formatDuration(state.remainingMillis));
        binding.startStopButton.setText(state.running
                ? R.string._timer_pause
                : state.started ? R.string.timer_resume : R.string._timer_start);
        setDurationFieldsEnabled(!state.started);
    }

    private void updateDurationFields() {
        binding.sessionInput.setText(formatDuration(timerService.getSessionMillis()));
        binding.breakInput.setText(formatDuration(timerService.getShortBreakMillis()));
        binding.longBreakInput.setText(formatDuration(timerService.getLongBreakMillis()));
    }

    private void setControlsEnabled(boolean enabled) {
        binding.startStopButton.setEnabled(enabled);
        binding.resetButton.setEnabled(enabled);
    }

    private void setDurationFieldsEnabled(boolean enabled) {
        for (EditText field : new EditText[]{
                binding.sessionInput, binding.breakInput, binding.longBreakInput}) {
            field.setEnabled(enabled);
            field.setFocusable(enabled);
            field.setFocusableInTouchMode(enabled);
            field.setClickable(enabled);
        }
    }

    private long readDurationMillis(EditText input) {
        try {
            String[] parts = input.getText().toString().trim().split(":", -1);
            long minutes = Long.parseLong(parts[0].trim());
            long seconds = parts.length == 2 ? Long.parseLong(parts[1].trim()) : 0;

            if (parts.length > 2 || minutes < 0 || minutes > 9999
                    || seconds < 0 || seconds > 59 || (minutes == 0 && seconds == 0)) {
                throw new NumberFormatException();
            }

            input.setError(null);
            return (minutes * 60 + seconds) * 1000;
        } catch (NumberFormatException e) {
            input.setError("Enter a duration like 25:00");
            return 0;
        }
    }

    private String formatDuration(long millis) {
        long totalSeconds = (millis + 999) / 1000;
        return String.format(Locale.getDefault(), "%02d:%02d",
                totalSeconds / 60, totalSeconds % 60);
    }

    @Override
    protected void onDestroy() {
        binding = null;
        super.onDestroy();
    }
}
