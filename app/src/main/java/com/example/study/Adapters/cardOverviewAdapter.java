package com.example.study.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.study.Database.Database;
import com.example.study.R;

import java.util.List;

public class cardOverviewAdapter extends RecyclerView.Adapter<cardOverviewAdapter.ViewHolder> {

    //list of cards
    private final List<Database.Card> cardList;

    //used to call a function when the card is clicked
    public interface OnCardClickListener {
        //when clicked, onCardClick will pass in the clicked card and it's position
        void onCardClick(Database.Card card, int position);
    }

    //create the card click listener
    private final OnCardClickListener listener;

    //constructor
    public cardOverviewAdapter(List<Database.Card> cardList, OnCardClickListener listener){
        this.cardList = cardList;
        this.listener = listener;
    }

    //the recycler view holder class
    public static class ViewHolder extends RecyclerView.ViewHolder {
        // each card has front and back text, gets the textview for both
        TextView frontText, backText;

        //constructor
        public ViewHolder(@NonNull View view){
            super(view);
            frontText = view.findViewById(R.id.textViewFront);
            backText = view.findViewById(R.id.textViewBack);
        }
    }

    //inflate the viewHolder
    @NonNull
    @Override
    public cardOverviewAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.card_overview, parent, false);
        return new ViewHolder(view);
    }

    //when it is bound
    @Override
    public void onBindViewHolder(@NonNull cardOverviewAdapter.ViewHolder holder, int position) {
        //set the text to the current card
        Database.Card curCard = cardList.get(position);
        holder.frontText.setText(curCard.front);
        holder.backText.setText(curCard.back);

        //set the onclick listener for the card
        holder.itemView.setOnClickListener(v->{
            if(listener != null){
                listener.onCardClick(curCard, holder.getAdapterPosition());
            }
        });

        return;
    }

    // returns the size of the cardlist
    @Override
    public int getItemCount() {
        return cardList == null ? 0 : cardList.size();
    }
}
