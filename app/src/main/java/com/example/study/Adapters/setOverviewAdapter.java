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

    private final List<Database.Set> setList;

    public interface OnSetClickListener {
        void onSetClick(Database.Set set, int position);
    }

    private final OnSetClickListener listener;

    public setOverviewAdapter(List<Database.Set> setList, OnSetClickListener listener) {
        this.listener = listener;
        this.setList = setList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView frontText, backText;
        public ViewHolder(@NonNull View view){
            super(view);

            frontText = view.findViewById(R.id.textViewFront);
            backText = view.findViewById(R.id.textViewBack);
        }
    }

    @NonNull
    @Override
    public setOverviewAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.set_overview, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull setOverviewAdapter.ViewHolder holder, int position) {
        Database.Set curSet = setList.get(position);
        holder.frontText.setText(curSet.set_name);

        holder.itemView.setOnClickListener(v->{
            if(listener != null){
                listener.onSetClick(curSet, holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return setList == null ? 0 : setList.size();
    }
}
