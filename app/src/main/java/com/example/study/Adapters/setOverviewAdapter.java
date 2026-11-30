package com.example.study.Adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.study.Database.Database;
import com.example.study.Pages.CardOverviewActivity;
import com.example.study.R;

import java.util.List;

public class setOverviewAdapter extends RecyclerView.Adapter<setOverviewAdapter.ViewHolder> {

    //list of sets
    private final List<Database.Set> setList;

    //function to call when set card is clicked
    public interface OnSetClickListener {
        void onSetClick(Database.Set set, int position);
    }
    //create a set click listener
    private final OnSetClickListener listener;
    //constructor
    public setOverviewAdapter(List<Database.Set> setList, OnSetClickListener listener) {
        this.listener = listener;
        this.setList = setList;
    }
    //view holder class
    public static class ViewHolder extends RecyclerView.ViewHolder {
        //the title of the set
        TextView frontText;
        public ViewHolder(@NonNull View view){
            super(view);

            frontText = view.findViewById(R.id.textViewFront);
        }
    }

    //inflates the overview adapter
    @NonNull
    @Override
    public setOverviewAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.set_overview, parent, false);
        return new ViewHolder(view);
    }
    //runs when bound
    @Override
    public void onBindViewHolder(@NonNull setOverviewAdapter.ViewHolder holder, int position) {
        //set the title of the set card
        Database.Set curSet = setList.get(position);
        holder.frontText.setText(curSet.set_name);
        //sets up the listener
        holder.itemView.setOnClickListener(v->{
            if(listener != null){
                listener.onSetClick(curSet, holder.getAdapterPosition());
            }
        });
    }
    //returns the number of sets in setList
    @Override
    public int getItemCount() {
        return setList == null ? 0 : setList.size();
    }
}
