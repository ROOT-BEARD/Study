package com.example.study.Services;

import com.example.study.Database.Database;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class SessionService {
    private static final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public interface onCardCallback{
        void onLoaded(List<Database.Session> sessions);
        //void onError();
    }

    public void addSession(Database.Session session){
        db.collection("Sessions")
                .add(session);
    }

    public void getSessions(String userId, onCardCallback listener){
        db.collection("Cards")
                .whereEqualTo("UID", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Database.Session> sessions = queryDocumentSnapshots.toObjects(Database.Session.class);
                    listener.onLoaded(sessions);
                });
    }
}
