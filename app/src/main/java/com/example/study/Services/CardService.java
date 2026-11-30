package com.example.study.Services;

import com.example.study.Database.Database;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;


/*
* CardService implements methods to easily preform
* firebase query relating to the card table
* */

public class CardService {
    //instance of the firebase firestore
    private static final FirebaseFirestore db = FirebaseFirestore.getInstance();

    //adds a passed in card to the database
    public void addCard(Database.Card card){
        db.collection("Cards")
                .add(card);
    }

    //updates a passed in card by id in the database
    public void updateCard(Database.Card card){
        db.collection("Cards")
                .document(card.id)
                .update("Front", card.front, "Back", card.back);
    }

    //interface that can be called when cards are loaded
    public interface onCardCallback{
        void onLoaded(List<Database.Card> cards);
        //void onError();
    }

    //gets cards by set_id
    public void getCards(String setId, onCardCallback listener){
        db.collection("Cards")
                .whereEqualTo("Set_id", setId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Database.Card> cards = queryDocumentSnapshots.toObjects(Database.Card.class);
                    listener.onLoaded(cards);
                });
    }

    //deletes card by card id
    public void deleteCard(String cardId){
        db.collection("Cards")
                .document(cardId)
                .delete();
    }
    //marks cards as learned
    public static void markLearnedCards(List<String> card_ids){
        for(String id : card_ids){
            Database.Learned learned = new Database.Learned("1", id);
            db.collection("Learned")
                    .add(learned);
        }
    }

}
