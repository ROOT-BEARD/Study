package com.example.study.Services;

import com.example.study.Database.Database;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class SetService {
    private static final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public void addSet(Database.Set set){
        db.collection("Sets")
                .add(set);
    }

    public interface onSetCallback{
        void onLoaded(List<Database.Set> sets);
        //void onError();
    }

    public void deleteSet(String setId){
        db.collection("Sets")
                .document(setId)
                .delete();
    }
    public void getSets(String userId, SetService.onSetCallback listener){
        db.collection("Sets")
                .whereEqualTo("UID", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Database.Set> sets = queryDocumentSnapshots.toObjects(Database.Set.class);
                    listener.onLoaded(sets);
                });
    }
}
