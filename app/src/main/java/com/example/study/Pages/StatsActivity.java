package com.example.study.Pages;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.study.databinding.ActivityStatsBinding;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

public class StatsActivity extends AppCompatActivity {

    private static final String SESSIONS_COLLECTION = "Sessions";

    private ActivityStatsBinding binding;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityStatsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        binding.statsBackButton.setOnClickListener(v -> finish());

        loadStats();
    }

    private void loadStats() {
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Please log in to view statistics.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection(SESSIONS_COLLECTION)
                .whereEqualTo("user_id", userId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    Set<Long> studyDays = new TreeSet<>();
                    Timestamp latestSession = null;

                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        Timestamp createdAt =
                                document.get("created_at", Timestamp.class);

                        if (createdAt == null) {
                            continue;
                        }

                        studyDays.add(getDayStartMillis(createdAt.toDate()));

                        if (latestSession == null
                                || createdAt.compareTo(latestSession) > 0) {
                            latestSession = createdAt;
                        }
                    }

                    displayStats(studyDays, latestSession);
                })
                .addOnFailureListener(error ->
                        Toast.makeText(this, "Couldn't load statistics.",
                                Toast.LENGTH_SHORT).show());
    }

    private void displayStats(Set<Long> studyDays,
                              @Nullable Timestamp latestSession) {
        binding.currentStreakText.setText(
                String.valueOf(calculateCurrentStreak(studyDays)));
        binding.longestStreakText.setText(
                String.valueOf(calculateLongestStreak(studyDays)));

        if (latestSession == null) {
            binding.lastSessionDayText.setText("No sessions");
            binding.lastSessionDateText.setText("");
            return;
        }

        Date date = latestSession.toDate();
        SimpleDateFormat weekdayFormat =
                new SimpleDateFormat("EEEE", Locale.getDefault());
        SimpleDateFormat dateFormat =
                new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());

        binding.lastSessionDayText.setText(weekdayFormat.format(date));
        binding.lastSessionDateText.setText(dateFormat.format(date));
    }

    private int calculateCurrentStreak(Set<Long> studyDays) {
        if (studyDays.isEmpty()) {
            return 0;
        }

        long today = getDayStartMillis(new Date());
        long yesterday = addDays(today, -1);
        long mostRecentDay = ((TreeSet<Long>) studyDays).last();

        if (mostRecentDay != today && mostRecentDay != yesterday) {
            return 0;
        }

        int streak = 0;
        long dayToCheck = mostRecentDay;

        while (studyDays.contains(dayToCheck)) {
            streak++;
            dayToCheck = addDays(dayToCheck, -1);
        }

        return streak;
    }

    private int calculateLongestStreak(Set<Long> studyDays) {
        int longest = 0;
        int current = 0;
        Long previousDay = null;

        for (Long day : studyDays) {
            if (previousDay != null && day == addDays(previousDay, 1)) {
                current++;
            } else {
                current = 1;
            }

            longest = Math.max(longest, current);
            previousDay = day;
        }

        return longest;
    }

    private long getDayStartMillis(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    private long addDays(long dayStartMillis, int amount) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(dayStartMillis);
        calendar.add(Calendar.DAY_OF_MONTH, amount);
        return calendar.getTimeInMillis();
    }
}
