package com.halil.ozel.movieparadise.ui.movie;

import android.content.Context;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.halil.ozel.movieparadise.R;
import com.halil.ozel.movieparadise.data.api.ImageUrls;
import com.halil.ozel.movieparadise.data.models.Movie;
import com.halil.ozel.movieparadise.ui.base.BindableCardView;
import com.halil.ozel.movieparadise.ui.base.GlideUtils;
import com.halil.ozel.movieparadise.ui.common.MediaText;

public class MovieCardView extends BindableCardView<Movie> {

    private final ImageView posterImageView;
    private final TextView titleTextView;
    private final TextView ratingTextView;

    public MovieCardView(Context context) {
        super(context);
        posterImageView = findViewById(R.id.poster_iv);
        titleTextView = findViewById(R.id.title_tv);
        ratingTextView = findViewById(R.id.rating_tv);
    }

    @Override
    protected void bind(Movie movie) {
        Glide.with(getContext())
                .load(ImageUrls.poster(movie.getPosterPath()))
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(R.drawable.poster_placeholder)
                .error(R.drawable.poster_placeholder)
                .into(posterImageView);
        MediaText.setTextOrGone(ratingTextView, MediaText.rating(movie.getVoteAverage()));
        titleTextView.setText(movie.getTitle());
    }

    void unbind() {
        GlideUtils.clearImageView(posterImageView);
        titleTextView.setText(null);
    }

    public ImageView getPosterIV() {
        return posterImageView;
    }

    @Override
    protected int getLayoutResource() {
        return R.layout.card_movie;
    }
}
