package com.example.pokedex.ui;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pokedex.R;

import java.util.List;
import java.util.Map;

public class FilterAdapter extends RecyclerView.Adapter<FilterAdapter.ViewHolder> {

    private List<String> items;

    Map<String, String> colors = Map.ofEntries(

            Map.entry("Normal", "#A8A77A"),
            Map.entry("Todas", "#FFFFFF"),
            Map.entry("Todos", "#FFFFFF"),
            Map.entry("Gen 1", "#FFFFFF"),
            Map.entry("Gen 2", "#FFFFFF"),
            Map.entry("Gen 3", "#FFFFFF"),
            Map.entry("Gen 4", "#FFFFFF"),
            Map.entry("Gen 5", "#FFFFFF"),
            Map.entry("Gen 6", "#FFFFFF"),
            Map.entry("Gen 7", "#FFFFFF"),
            Map.entry("Gen 8", "#FFFFFF"),
            Map.entry("Gen 9", "#FFFFFF"),
            Map.entry("Fogo", "#EE8130"),
            Map.entry("Água", "#6390F0"),
            Map.entry("Elétrico", "#F7D02C"),
            Map.entry("Planta", "#7AC74C"),
            Map.entry("Gelo", "#96D9D6"),
            Map.entry("Lutador", "#C22E28"),
            Map.entry("Venenoso", "#A33EA1"),
            Map.entry("Terrestre", "#E2BF65"),
            Map.entry("Voador", "#A98FF3"),
            Map.entry("Psíquico", "#F95587"),
            Map.entry("Inseto", "#A6B91A"),
            Map.entry("Pedra", "#B6A136"),
            Map.entry("Fantasma", "#735797"),
            Map.entry("Dragão", "#6F35FC"),
            Map.entry("Sombrio", "#705746"),
            Map.entry("Aço", "#B7B7CE"),
            Map.entry("Fada", "#D685AD")
    );
    private OnItemClick listener;

    public interface OnItemClick {
        void onClick(String item);
    }

    public FilterAdapter(List<String> items, OnItemClick listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_option, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String option = items.get(position);
        holder.tvOption.setText(option);

        holder.tvOption.setBackgroundColor(Color.parseColor(colors.get(option)));


        holder.itemView.setOnClickListener(v -> listener.onClick(option));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOption;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOption = itemView.findViewById(R.id.tvOption);
        }
    }
}

