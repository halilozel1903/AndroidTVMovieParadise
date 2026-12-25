package com.halil.ozel.movieparadise.ui.main;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.leanback.widget.HeaderItem;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowHeaderPresenter;

import com.halil.ozel.movieparadise.R;

/**
 * An entry of the home navigation: an icon that tells movies from series, and a pill on focus.
 */
final class NavigationHeaderPresenter extends RowHeaderPresenter {

    @NonNull
    @Override
    public Presenter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.navigation_header, parent, false);
        ViewHolder viewHolder = new ViewHolder(view);
        setSelectLevel(viewHolder, 0);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull Presenter.ViewHolder viewHolder, @Nullable Object item) {
        super.onBindViewHolder(viewHolder, item);
        HeaderItem header = item == null ? null : ((Row) item).getHeaderItem();
        int icon = 0;
        if (header != null) {
            icon = header.getId() >= MainContract.TV_ON_THE_AIR ? R.drawable.ic_tv : R.drawable.ic_movie;
        }
        ((TextView) viewHolder.view).setCompoundDrawablesRelativeWithIntrinsicBounds(icon, 0, 0, 0);
    }
}
