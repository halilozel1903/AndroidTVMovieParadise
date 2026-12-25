package com.halil.ozel.movieparadise.ui.genre;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.core.os.BundleCompat;

import com.halil.ozel.movieparadise.data.api.ImageUrls;
import com.halil.ozel.movieparadise.data.models.Genre;
import com.halil.ozel.movieparadise.ui.base.BaseTVActivity;
import com.halil.ozel.movieparadise.ui.base.GlideBackgroundManager;

public class GenreMoviesActivity extends BaseTVActivity {

    private static final String EXTRA_GENRE = "extra_genre";
    private static final String EXTRA_TV_SHOWS = "extra_tv_shows";

    private GlideBackgroundManager glideBackgroundManager;

    /** @param tvShows whether to list TV shows; movie and TV genres have separate ids */
    public static Intent newIntent(Context context, Genre genre, boolean tvShows) {
        Intent intent = new Intent(context, GenreMoviesActivity.class);
        intent.putExtra(EXTRA_GENRE, genre);
        intent.putExtra(EXTRA_TV_SHOWS, tvShows);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Bundle extras = getIntent().getExtras();
        Genre genre = extras == null
                ? null
                : BundleCompat.getParcelable(extras, EXTRA_GENRE, Genre.class);

        if (genre == null) {
            // Nothing to browse without a genre; close instead of crashing in the fragment.
            finish();
            return;
        }
        addFragment(GenreMoviesFragment.newInstance(
                genre, getIntent().getBooleanExtra(EXTRA_TV_SHOWS, false)));
        glideBackgroundManager = new GlideBackgroundManager(this);
        glideBackgroundManager.loadImage(null);
    }

    void updateBackground(@Nullable String backdropPath) {
        if (glideBackgroundManager != null) {
            glideBackgroundManager.loadImage(ImageUrls.backdrop(backdropPath));
        }
    }

    @Override
    protected void onDestroy() {
        if (glideBackgroundManager != null) {
            glideBackgroundManager.release();
            glideBackgroundManager = null;
        }
        super.onDestroy();
    }
}
