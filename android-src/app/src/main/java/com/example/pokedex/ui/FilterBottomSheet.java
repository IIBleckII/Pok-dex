package com.example.pokedex.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pokedex.R;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.List;

public class FilterBottomSheet extends BottomSheetDialogFragment {

    private String title;
    private List<String> options;
    private OnOptionSelected listener;

    public interface OnOptionSelected {
        void onSelected(String option);
    }

    public FilterBottomSheet(String title, List<String> options, OnOptionSelected listener) {
        this.title = title;
        this.options = options;
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.bottomsheet_filter, container, false);

        TextView tvTitle = view.findViewById(R.id.tvTitle);
        tvTitle.setText(title);

        RecyclerView rv = view.findViewById(R.id.rvOptions);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        rv.setAdapter(new FilterAdapter(options, option -> {
            listener.onSelected(option);
            dismiss();
        }));

        return view;
    }
}

