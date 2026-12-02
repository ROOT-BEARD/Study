package com.example.study.Services;

import com.example.study.Database.Database;
import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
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
                .update("Front", card.front, "Back", card.back, "Learned", card.learned);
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

    public void markLearnedCards(List<String> card_ids){
        for(String id: card_ids){
            db.collection("Cards")
                    .document(id)
                    .update("Learned", true);
        }
    }


    //marks cards as learned
//    public static void markLearnedCards(List<String> card_ids, String userId, String setId){
//        //loops for each card
//        for(String id : card_ids){
//            //create a card with the user id and carId
//            Database.Learned learned = new Database.Learned(userId, id, setId);
//            //get the learned from the database
//            db.collection("Learned")
//                    .whereEqualTo("UID", learned.user_id)
//                    .whereEqualTo("Card_id", learned.card_id)
//                    .whereEqualTo("Set_id", learned.set_id)
//                    .get()
//                    //if the learned does not exist, add it
//                    .addOnSuccessListener(queryDocumentSnapshots -> {
//                        if(queryDocumentSnapshots.isEmpty()){
//                            db.collection("Learned")
//                                    .add(learned);
//                        }
//                    });
//        }
//    }

}
