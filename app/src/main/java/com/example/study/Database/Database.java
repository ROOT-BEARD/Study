package com.example.study.Database;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.PropertyName;

/*
* holds classes for different item types that will be
* present in the database, including: cards, sets, learned, and sessions
* */

public class Database {
    //card class
    public static class Card {
        //documentId means it is the id of the document in Firebase
        @DocumentId
        public String id;
        //property name is how it appears in firebase
        @PropertyName("Front")
        public String front;
        @PropertyName("Back")
        public String back;
        @PropertyName("Set_id")
        public String setId;
        @PropertyName("Learned")
        public boolean learned;

        // firebase needs a no argument constructor
        public Card(){}

        /*constructor to use when the id is known, good for when you fetch a card*/
        public Card(String id, String front, String back, String setId, boolean learned){
            this.id = id;
            this.front = front;
            this.back = back;
            this.setId = setId;
            this.learned = learned;
        }

        // used for when making a card without a known id
        public Card(String front, String back, String setId, boolean learned){
            this.front = front;
            this.back = back;
            this.setId = setId;
            this.learned = learned;
        }
    }
    //set class
    public static class Set {
        @DocumentId
        public String id;
        @PropertyName("Set_name")
        public String set_name;
        @PropertyName("UID")
        public String uid;

        //no argument constructor for firebase
        public Set() {}

        public Set(String set_name, String uid){
            this.set_name = set_name;
            this.uid = uid;
        }

        public Set(String id, String set_name, String uid){
            this.id = id;
            this.set_name = set_name;
            this.uid = uid;
        }
    }
//    //learned class
//    public static class Learned {
//        @DocumentId
//        public String id;
//        @PropertyName("UID")
//        public String user_id;
//        @PropertyName("Card_id")
//        public String card_id;
//        @PropertyName("Set_id")
//        public String set_id;
//
//        //no argument constructor for firebase
//        public Learned() {}
//
//        public Learned(String user_id, String set_id, String card_id){
//            this.card_id = card_id;
//            this.set_id = set_id;
//            this.user_id = user_id;
//        }
//
//        public Learned(String id, String user_id, String set_id, String card_id){
//            this.id = id;
//            this.card_id = card_id;
//            this.set_id = set_id;
//            this.user_id = user_id;
//        }
//    }
    //session class
    public static class Session {
        @DocumentId
        public String id;
        @PropertyName("UID")
        public String user_id;
        @PropertyName("Set_id")
        public String set_id;
        @PropertyName("Score")
        public String score;
        @PropertyName("Created_at")
        public Timestamp created_at;

        public Session() {}

        public Session(String user_id, String set_id, String score,
                       Timestamp created_at) {
            this.user_id = user_id;
            this.set_id = set_id;
            this.score = score;
            this.created_at = created_at;
        }

        public Session(String id, String user_id, String set_id, String score,
                       Timestamp created_at) {
            this.id = id;
            this.user_id = user_id;
            this.set_id = set_id;
            this.score = score;
            this.created_at = created_at;
        }
    }
}