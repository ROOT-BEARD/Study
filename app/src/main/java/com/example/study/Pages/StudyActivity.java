package com.example.study.Pages;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.study.Database.Database;
import com.example.study.R;
import com.example.study.Services.CardService;

import java.util.ArrayList;
import java.util.List;

public class StudyActivity extends AppCompatActivity {

    //the name and id of the current set
    private String setId, setName;
    private TextView contentText, progressText, setNameText;
    private Button skipButton;
    private FrameLayout loadingFrame, unlearnedFrame, learnedFrame;
    private List<Database.Card> setCards = new ArrayList<>();
    private List<Database.Card> learnedCards = new ArrayList<>();
    private CardService cardService = new CardService();
    private int currentCard = 0;
    boolean front = true;
    boolean unlearned;
    private Handler handler = new Handler(Looper.getMainLooper());

    int complete = 0;
    int total = 0;
    int seconds = 0;
    float x = 0.0f;
    float y = 0.0f;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.study_page);

        //get the id and set name from the intent
        setId = getIntent().getStringExtra("SetId");
        setName = getIntent().getStringExtra("SetName");
        unlearned = getIntent().getBooleanExtra("Unlearned", false);

        //connect ui components
        setUiComponents();
        //set the loading screen to visible
        loadingFrame.setVisibility(View.VISIBLE);
        //set the text name
        setNameText.setText(setName);
        //start the stopwatch
        startStopwatch();

        //gets cards by the set id
        cardService.getCards(setId, new CardService.onCardCallback() {
            /*
            * when loaded, set the 'setCards' to the fetched cards,
            * get the amount of cards in the set, hide the loading frame,
            * */
            @Override
            public void onLoaded(List<Database.Card> cards) {
                if(unlearned){
                    for(Database.Card card : cards){
                        if(!card.learned){
                            setCards.add(card);
                        }
                    }
                } else {
                    setCards = cards;
                }
                contentText.setText(setCards.get(currentCard).front);
                total = setCards.size();
                progressText.setText((complete + 1) + "/" + total);
                loadingFrame.setVisibility(View.GONE);
            }
        });

        //set the onTouchListener for the card
        contentText.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                switch (motionEvent.getAction()){
                    case MotionEvent.ACTION_DOWN:

                        learnedFrame.setVisibility(View.VISIBLE);
                        unlearnedFrame.setVisibility(View.VISIBLE);

                        //when press down, get the x and y position
                        x = motionEvent.getRawX();
                        y = motionEvent.getRawY();
                        //animate the scale of the card smaller
                        contentText.animate()
                                .scaleX(0.8f)
                                .scaleY(0.8f)
                                .setDuration(100)
                                .start();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        learnedFrame.setPivotX(learnedFrame.getWidth());
                        unlearnedFrame.setPivotX(0);

                        //when moving, set the x and y of the card to the position of the press
                        contentText.setTranslationX(motionEvent.getRawX() - x);
                        contentText.setTranslationY(motionEvent.getRawY() - y);
                        //rotate the card by the amount the current x has moved from where it was pressed
                        contentText.setRotation((motionEvent.getRawX() - x) * 0.05f);

                        learnedFrame.setAlpha((motionEvent.getRawX() - x) * 0.001f);
                        learnedFrame.setScaleX(Math.max(0f, Math.min((motionEvent.getRawX() - x) * 0.002f, 1f)));
                        unlearnedFrame.setAlpha((x - motionEvent.getRawX()) * 0.001f);
                        unlearnedFrame.setScaleX(Math.max(0f, Math.min((x - motionEvent.getRawX()) * 0.002f, 1f)));
                        return true;
                    //calls when the finger is lifted
                    case MotionEvent.ACTION_UP:
                        learnedFrame.setAlpha(0);
                        unlearnedFrame.setAlpha(0);
                        learnedFrame.setVisibility(View.GONE);
                        unlearnedFrame.setVisibility(View.GONE);

                        //if the position where the card was released minus a buffer is greater than
                        //where the card was first pressed, swipe it right
                        if(motionEvent.getRawX() - 200 > x){
                            swipeRight();
                            return true;
                        }
                        //otherwise, if the release point plus a buffer is less than x, swipe left
                        else if(motionEvent.getRawX() + 200 < x){
                            swipeLeft();
                            return true;
                        }
                        //otherwise, animate the cards position, scale, and rotation back to normal
                        else{
                            contentText.animate()
                            .scaleY(1.0f)
                            .scaleX(1.0f)
                            .translationX(0.0f)
                            .translationY(0.0f)
                            .rotation(0.0f)
                            .setDuration(100)
                            .start();
                        }
                        //if the touch was not moved, then flip the card
                        if(motionEvent.getRawX() == x){
                            front = !front;
                            if(front){
                                contentText.setText(setCards.get(currentCard).front);
                            } else {
                                contentText.setText(setCards.get(currentCard).back);
                            }
                        }
                        return true;
                    default:
                        return false;
                }
            }
        });
    }

    //gets the components from the xml and find by id
    private void setUiComponents(){
        contentText = findViewById(R.id.textViewContent);
        progressText = findViewById(R.id.textProgress);
        setNameText = findViewById(R.id.textSetName);
        skipButton = findViewById(R.id.buttonSkip);
        loadingFrame = findViewById(R.id.frameLoadingScreen);
        unlearnedFrame = findViewById(R.id.frameMarkUnlearned);
        learnedFrame = findViewById(R.id.frameMarkLearned);

        skipButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(setCards.isEmpty() || setCards == null) return;

                currentCard = (currentCard + 1) % setCards.size();

                front = true;
                contentText.setText(setCards.get(currentCard).front);
            }
        });
    }

    //swipe right, mark learned
    private void swipeRight(){
        swipeCard(true);
        deleteCard(true);
    }

    //swipe left, marked unlearned
    private void swipeLeft(){
        swipeCard(false);
        deleteCard(false);
    }

    //deletes a card from the local deck of cards
    private void deleteCard(boolean learned){
        /* if learned is true, add it to learnedCards, otherwise
        * check if it is not the last card and remove it, if it is the last card,
        * then call complete set and return
        * */
        if(learned) learnedCards.add(setCards.get(currentCard));
        if(setCards.size() > 1) setCards.remove(currentCard);
        else {
            setComplete();
            return;
        }
        //if the current card index if greater than the size of the total cards, loop back to the first
        if(currentCard >= setCards.size()) currentCard = 0;
        //flip the card to the front, set the text to the new card, add to the complete counter
        front = true;
        contentText.setText(setCards.get(currentCard).front);
        complete++;
        //change the progress text
        progressText.setText((complete + 1)+ "/" + total);
    }

    //call when the set is complete
    private void setComplete(){
        //create a string of the card ids in learnedCards
        ArrayList<String> learned_ids = new ArrayList<>();
        for(Database.Card card: learnedCards){
            learned_ids.add(card.id);
        }
        //create intent to go to complete activity
        Intent intent = new Intent(StudyActivity.this, CompleteActivity.class);
        //add extra of learned cards, set id, seconds, total cards, and the name of the set
        intent.putExtra("learned", learned_ids);
        intent.putExtra("setId", setId);
        intent.putExtra("seconds", seconds);
        intent.putExtra("totalCards", total);
        intent.putExtra("SetName", setName);
        intent.putExtra("Unlearned", unlearned);
        //start the new activity and end this one
        startActivity(intent);
        finish();
    }

    private void restockCard(){
        //reset the card attributes
        contentText.setAlpha(0.0f);
        contentText.setRotation(0.0f);
        contentText.setTranslationX(0.0f);
        contentText.setScaleX(1.0f);
        contentText.setScaleY(1.0f);
        front = true;
        //set the text to the new current card
        contentText.setText(setCards.get(currentCard).front);

        //get the height of the screen and set the y to the height
        int screenHeight = getResources().getDisplayMetrics().heightPixels;
        contentText.setTranslationY(screenHeight);
        //animate the card coming back from the bottom
        contentText.animate()
                .translationY(0.0f)
                .alpha(1.0f)
                .setDuration(400)
                .start();
    }

    //swipes the card, if right is true, swipes right otherwise left
    private void swipeCard(boolean right){
        //the width of the screen in pixels
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        //animate the card moving to screen width of -screen width based on the right boolean
        contentText.animate()
                .translationX(right?screenWidth:-screenWidth)
                .setDuration(100)
                //when it ends, restock the card after a small delay
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        contentText.postDelayed(()->{
                            restockCard();
                        }, 100);
                    }
                })
                .start();
    }

    //starts a stop watch which adds 1 to seconds every 1000ms(1 second)
    private void startStopwatch() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                seconds++;
                handler.postDelayed(this, 1000);
            }
        });
    }
    //when the instance gets destroyed, remover the handler being used for the stopwatch
    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
