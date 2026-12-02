package com.example.study.Pages;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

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
import com.example.study.Services.AuthService;
import com.example.study.Services.CardService;
import com.example.study.Adapters.cardOverviewAdapter;
import com.example.study.Services.SetService;

import java.util.ArrayList;
import java.util.List;

public class CardOverviewActivity extends AppCompatActivity {

    private List<Database.Card> setCards = new ArrayList<>();
    private Button studyButton, newCardButton, confirmAddButton, confirmUpdateButton, deleteButton, deleteSetButton, backButton, studyUnlearnedButton, learnedButton;
    private EditText frontText, backText;
    private ConstraintLayout cardPopup;
    private CardService cardService = new CardService();
    private SetService setService = new SetService();
    private AuthService authService = new AuthService();
    private TextView setNameText, cardCountText, larnedCountText;
    private View backgroundTint;
    private Database.Card selectedCard;
    private String setId, setName;
    private FrameLayout loadingFrame;
    int learnedCards;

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

        setUiComponents();

        //set the loading frame to be visible
        loadingFrame.setVisibility(View.VISIBLE);

        getCards();

        setNameText.setText(setName);
    }

    //connects to the xml layout, and sets onclick listeners
    private void setUiComponents(){
        loadingFrame = findViewById(R.id.frameLoadingScreen);
        cardCountText = findViewById(R.id.textviewCardCount);
        larnedCountText = findViewById(R.id.textviewLearned);
        backButton = findViewById(R.id.buttonBack);
        backgroundTint = findViewById(R.id.viewBackgroundTint);
        confirmUpdateButton = findViewById(R.id.buttonConfirmUpdate);
        setNameText = findViewById(R.id.textSetName);
        cardPopup = findViewById(R.id.constraintCardPopup);
        confirmAddButton = findViewById(R.id.buttonConfirmAdd);
        studyButton = findViewById(R.id.buttonStudy);
        frontText = findViewById(R.id.editTextFront);
        backText = findViewById(R.id.editTextBack);
        newCardButton = findViewById(R.id.buttonNewCard);
        deleteButton = findViewById(R.id.buttonDelete);
        deleteSetButton = findViewById(R.id.buttonDeleteSet);
        studyUnlearnedButton = findViewById(R.id.buttonStudyUnlearned);
        learnedButton = findViewById(R.id.buttonLearned);

        deleteSetButton.setOnClickListener(v->handleDeleteSet());

        backgroundTint.setOnClickListener(v->closePopup());
        //when pressed start the study activity
        studyButton.setOnClickListener(v -> handleStudy(false));
        studyUnlearnedButton.setOnClickListener(v -> handleStudy(true));
        //when clicked, open the card in add mode
        newCardButton.setOnClickListener(v -> {
            openPopup(false);
        });

        backButton.setOnClickListener(v->handleBack());
        deleteButton.setOnClickListener(v->handleDelete());
        confirmUpdateButton.setOnClickListener(v->handleUpdate());
        confirmAddButton.setOnClickListener(v->handleAdd());
        learnedButton.setOnClickListener(v->handleToggleLearned());
    }

    private void handleToggleLearned() {
        if(selectedCard == null) return;
        selectedCard.learned = !selectedCard.learned;
        if(selectedCard.learned){
            learnedButton.setText("LEARNED");
        } else {
            learnedButton.setText("UNLEARNED");
        }
    }

    private void handleStudy(boolean unlearned) {
        if(setCards.size() <= 0){
            showMessage("No Cards in Set");
            return;
        }
        //check if there are any unlearned cards
        if(unlearned){
            int count = 0;
            for(Database.Card card : setCards){
                if(!card.learned) count++;
            }
            if(count <= 0){
                showMessage("No Unlearned Cards in Set");
                return;
            }
        }
        Intent intent = new Intent(CardOverviewActivity.this, StudyActivity.class);
        intent.putExtra("SetId", setId);
        intent.putExtra("SetName", setName);
        if(unlearned) intent.putExtra("Unlearned", true);
        startActivity(intent);
        finish();
    }

    //takes the user to the set over view activity
    private void handleBack() {
        Intent intent = new Intent(CardOverviewActivity.this, SetOverviewActivity.class);
        startActivity(intent);
        finish();
    }
    //deletes the set and goes back to the set over view activity
    private void handleDeleteSet() {
        Intent intent = new Intent(CardOverviewActivity.this, SetOverviewActivity.class);
        startActivity(intent);
        setService.deleteSet(setId);
        finish();
    }
    //deletes the currently selected card
    private void handleDelete(){
        closePopup();
        if(selectedCard == null) return;
        if(selectedCard.learned) {
            learnedCards--;
            larnedCountText.setText(String.valueOf(learnedCards));
        }
        cardService.deleteCard(selectedCard.id);
        getCards();
        selectedCard = null;
        return;
    }
    //updates the currently selected card
    private void handleUpdate(){
        if(selectedCard == null) return;

        selectedCard.front = frontText.getText().toString();
        selectedCard.back = backText.getText().toString();

        cardService.updateCard(selectedCard);

        getCards();

        closePopup();

        selectedCard = null;
    }
    // adds a new card
    private void handleAdd() {
        if(frontText.getText().toString().isEmpty() || frontText.getText().toString().isEmpty()){
            return;
        }
        Database.Card newCard = new Database.Card(frontText.getText().toString(), backText.getText().toString(), setId, false);
        cardService.addCard(newCard);
        getCards();

        closePopup();
    }
    //resets text, and hides popup and background tint
    private void closePopup(){
        frontText.setText(null);
        backText.setText(null);
        learnedButton.setVisibility(View.GONE);
        cardPopup.setVisibility(View.GONE);
        confirmAddButton.setVisibility(View.GONE);
        confirmUpdateButton.setVisibility(View.GONE);
        backgroundTint.setVisibility(View.GONE);
    }
    //opens the popup, with either the update or add button visible based on update boolean
    private void openPopup(boolean update){
        cardPopup.setVisibility(View.VISIBLE);
        backgroundTint.setVisibility(View.VISIBLE);
        if(update){
            learnedButton.setVisibility(View.VISIBLE);
            confirmUpdateButton.setVisibility(View.VISIBLE);
            if(selectedCard != null){
                if(selectedCard.learned == true) learnedButton.setText("LEARNED");
                else learnedButton.setText("UNLEARNED");
            }
        }else{
            confirmAddButton.setVisibility(View.VISIBLE);
        }
    }

    //gets the cards belonging to the current set id
    private void getCards(){
        cardService.getCards(setId, new CardService.onCardCallback() {
            //calls when the cards are loaded
            @Override
            public void onLoaded(List<Database.Card> cards) {
                //set the card list = to the fetched cards
                setCards = cards;

                learnedCards = 0;
                //set the learned card amount
                for(Database.Card card : cards){
                    if(card.learned){
                        learnedCards++;
                    }
                }
                larnedCountText.setText(String.valueOf(learnedCards));

                //set the loading frame to be gone
                loadingFrame.setVisibility(View.GONE);

                //set the card count text
                cardCountText.setText(String.valueOf(cards.size()));

                //set up recycler view
                RecyclerView recyclerView = findViewById(R.id.recycler_view_cards);
                recyclerView.setLayoutManager(new LinearLayoutManager(CardOverviewActivity.this));
                cardOverviewAdapter adapter = new cardOverviewAdapter(setCards, new cardOverviewAdapter.OnCardClickListener() {
                    //onclick for each card
                    @Override
                    public void onCardClick(Database.Card card, int position) {
                        //set the edit text to the cards text, set as selected card, and open popup
                        frontText.setText(card.front);
                        backText.setText(card.back);
                        selectedCard = card;
                        openPopup(true);
                    }
                });
                recyclerView.setAdapter(adapter);
            }
        });
    }

    private void showMessage(String message){
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}