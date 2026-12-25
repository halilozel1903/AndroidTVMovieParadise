package com.halil.ozel.movieparadise.ui.tv;

import android.content.Context;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.halil.ozel.movieparadise.R;
import com.halil.ozel.movieparadise.data.api.ImageUrls;
import com.halil.ozel.movieparadise.data.models.TvShow;
import com.halil.ozel.movieparadise.ui.base.BindableCardView;
import com.halil.ozel.movieparadise.ui.base.GlideUtils;
import com.halil.ozel.movieparadise.ui.common.MediaText;

/** Card view used for TV show items. */
public class TvShowCardView extends BindableCardView<TvShow> {

    private final ImageView posterImageView;
    private final TextView titleTextView;
    private final TextView ratingTextView;

    public TvShowCardView(Context context) {
        super(context);
        posterImageView = findViewById(R.id.poster_iv);
        titleTextView = findViewById(R.id.title_tv);
        ratingTextView = findViewById(R.id.rating_tv);
    }

    @Override
    protected void bind(TvShow show) {
        Glide.with(getContext())
                .load(ImageUrls.poster(show.getPosterPath()))
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(R.drawable.poster_placeholder)
                .error(R.drawable.poster_placeholder)
                .into(posterImageView);
        MediaText.setTextOrGone(ratingTextView, MediaText.rating(show.getVoteAverage()));
        titleTextView.setText(show.getName());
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
