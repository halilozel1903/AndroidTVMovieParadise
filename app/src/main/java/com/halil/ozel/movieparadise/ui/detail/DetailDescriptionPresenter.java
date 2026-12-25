package com.halil.ozel.movieparadise.ui.detail;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.leanback.widget.Presenter;

import com.halil.ozel.movieparadise.R;

public class DetailDescriptionPresenter extends Presenter {

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.activity_detail, parent, false);
        return new DetailViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder viewHolder, Object item) {
        ((DetailViewHolder) viewHolder).bind(item);
    }

    @Override
    public void onUnbindViewHolder(@NonNull ViewHolder viewHolder) {}
}
