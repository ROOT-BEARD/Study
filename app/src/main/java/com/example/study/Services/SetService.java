package com.example.study.Services;

import com.example.study.Database.Database;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

/*
 * CardService implements methods to easily preform
 * firebase queries relating to the card table
 * */

public class SetService {
    //firebase firestore reference
    private static final FirebaseFirestore db = FirebaseFirestore.getInstance();

    //adds a passed in set to the sets table
    public void addSet(Database.Set set){
        db.collection("Sets")
                .add(set);
    }
    //creates a function that can be called when the sets are loaded
    public interface onSetCallback{
        void onLoaded(List<Database.Set> sets);
        //void onError();
    }
    //deletes a set by a passed in setId
    public void deleteSet(String setId){
        db.collection("Sets")
                .document(setId)
                .delete();
    }
    //gets sets by user ID, passing in the function to call on success
    public void getSets(String userId, SetService.onSetCallback listener){
        db.collection("Sets")
                .whereEqualTo("UID", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    //list of sets that were fetched
                    List<Database.Set> sets = queryDocumentSnapshots.toObjects(Database.Set.class);
                    //pass in the sets and call on loaded
                    listener.onLoaded(sets);
                });
    }
}
