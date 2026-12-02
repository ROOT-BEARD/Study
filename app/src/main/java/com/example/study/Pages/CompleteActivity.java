package com.example.study.Pages;

import android.content.Intent;
import android.icu.util.LocaleData;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.study.Database.Database;
import com.example.study.R;
import com.example.study.Services.AuthService;
import com.example.study.Services.CardService;
import com.example.study.Services.SessionService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import com.google.firebase.Timestamp;

public class CompleteActivity extends AppCompatActivity {

    Button continueButton, retryButton;
    TextView totalText, timeText, percentText;
    String setId, setName, timeString;
    int total, score;
    boolean unlearned;

    private final SessionService sessionService = new SessionService();
    private final AuthService authService = new AuthService();
    private final CardService cardService = new CardService();

    List<String> learned = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.complete_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        //gets the passed in intent extras
        total = getIntent().getIntExtra("totalCards", 0);
        learned = getIntent().getStringArrayListExtra("learned");
        setId = getIntent().getStringExtra("setId");
        setName = getIntent().getStringExtra("SetName");
        unlearned = getIntent().getBooleanExtra("Unlearned", false);
        //mark the learned cards
        cardService.markLearnedCards(learned);
        getScore();

        setUiComponents();

        addSession();
        getTime();
    }

    //adds the session to the database
    private void addSession() {
        if (authService.getCurrentUser() == null) {
            return; // Or show an error / require login
        }

        Database.Session newSession = new Database.Session(
                authService.getCurrentUser().getUid(),
                setId,
                Integer.toString(score),
                Timestamp.now()
        );

        sessionService.addSession(newSession);
    }

    //gets the components from the XML and sets up on click listeners
    private void setUiComponents() {
        percentText = findViewById(R.id.textPercent);
        continueButton = findViewById(R.id.buttonContinue);
        retryButton = findViewById(R.id.buttonRetry);
        totalText = findViewById(R.id.textviewTotal);
        timeText = findViewById(R.id.textTime);
        //set the percent text and the learned text
        percentText.setText(Integer.toString(score) + "%");
        totalText.setText((learned.size()) + "/" + total);


        //set on click listeners

        //continue button, take you back to the overview
        continueButton.setOnClickListener((e)->{
            Intent intent = new Intent(this, CardOverviewActivity.class);
            intent.putExtra("SetId", setId);
            intent.putExtra("SetName", setName);
            startActivity(intent);
            finish();
        });
        //restart the study activity
        retryButton.setOnClickListener((e)->{
            Intent intent = new Intent(this, StudyActivity.class);
            intent.putExtra("SetId", setId);
            intent.putExtra("SetName", setName);
            intent.putExtra("Unlearned", unlearned);
            startActivity(intent);
        });
    }

    //gets the score, (learn cards/total cards) * 100
    private void getScore() {
        score = Math.round(((float)learned.size()/total) * 100);
    }

    //get the time
    private void getTime(){
        //get the second from the intent
        int seconds = getIntent().getIntExtra("seconds", 0);
        //get the time in minutes and seconds
        int minutes = seconds / 60;
        seconds = seconds % 60;
        //format a time string
        timeString = String.format("%02d:%02d", minutes, seconds);
        //set the time text
        timeText.setText(timeString);
    }
}