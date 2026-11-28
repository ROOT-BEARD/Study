package com.example.study.Pages;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.study.Database.Database;
import com.example.study.R;
import com.example.study.Services.CardService;
import com.example.study.Adapters.cardOverviewAdapter;

import java.util.ArrayList;
import java.util.List;

public class CardOverviewActivity extends AppCompatActivity {


    private List<Database.Card> setCards = new ArrayList<>();
    private Button studyButton, newCardButton, confirmAddButton;
    private EditText frontText, backText;
    private ConstraintLayout cardPopup;
    private CardService cardService = new CardService();
    private TextView setNameText;

    private String setId, setName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_card_overview);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        setId = getIntent().getStringExtra("SetId");
        setName = getIntent().getStringExtra("SetName");
        setListeners();
        getCards();

        setNameText.setText(setName);
    }

    private void setListeners(){
        setNameText = findViewById(R.id.textSetName);
        cardPopup = findViewById(R.id.constraintCardPopup);
        confirmAddButton = findViewById(R.id.buttonConfirmAdd);
        studyButton = findViewById(R.id.buttonStudy);
        frontText = findViewById(R.id.editTextFront);
        backText = findViewById(R.id.editTextBack);
        newCardButton = findViewById(R.id.buttonNewCard);
        studyButton.setOnClickListener(v -> {
            Intent intent = new Intent(CardOverviewActivity.this, StudyActivity.class);
            intent.putExtra("setId", setId);
            startActivity(intent);
        });

        newCardButton.setOnClickListener(v -> {
            cardPopup.setVisibility(View.VISIBLE);
        });

        confirmAddButton.setOnClickListener(v->handleConfirm());
    }

    private void handleConfirm() {
        if(frontText.getText().toString().isEmpty() || frontText.getText().toString().isEmpty()){
            return;
        }

        Database.Card newCard = new Database.Card(frontText.getText().toString(), backText.getText().toString(), setId);
        cardService.addCard(newCard);

        cardPopup.setVisibility(View.GONE);
        frontText.setText(null);
        backText.setText(null);

        getCards();
    }

    private void getCards(){
        cardService.getCards(setId, new CardService.onCardCallback() {
            @Override
            public void onLoaded(List<Database.Card> cards) {
                setCards = cards;

                RecyclerView recyclerView = findViewById(R.id.recycler_view_cards);
                recyclerView.setLayoutManager(new LinearLayoutManager(CardOverviewActivity.this));

                cardOverviewAdapter adapter = new cardOverviewAdapter(setCards);
                recyclerView.setAdapter(adapter);
            }
        });
    }
}