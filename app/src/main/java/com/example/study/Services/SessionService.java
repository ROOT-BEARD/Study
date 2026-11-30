package com.example.study.Services;

import com.example.study.Database.Database;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

/*
 * SessionService implements methods to easily preform
 * firebase query relating to the Sessions table
 * */

public class SessionService {
    //firebase firestore reference
    private static final FirebaseFirestore db = FirebaseFirestore.getInstance();

    //calls when sessions are loaded
    public interface onCardCallback{
        void onLoaded(List<Database.Session> sessions);
        //void onError();
    }

    //adds a new session to the sessions table
    public void addSession(Database.Session session){
        db.collection("Sessions")
                .add(session);
    }
    //get sessions by user id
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
