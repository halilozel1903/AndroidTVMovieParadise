package com.halil.ozel.movieparadise.ui.detail;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.activity.OnBackPressedCallback;
import androidx.core.os.BundleCompat;

import com.halil.ozel.movieparadise.data.api.ImageUrls;
import com.halil.ozel.movieparadise.data.models.Movie;
import com.halil.ozel.movieparadise.data.models.TvShow;
import com.halil.ozel.movieparadise.ui.base.BaseTVActivity;
import com.halil.ozel.movieparadise.ui.base.GlideBackgroundManager;
import com.halil.ozel.movieparadise.ui.tv.TvDetailFragment;

public class MediaDetailActivity extends BaseTVActivity {

    private static final String TAG = "MediaDetailActivity";

    private GlideBackgroundManager glideBackgroundManager;
    private Movie movie;
    private TvShow tvShow;

    public static Intent newMovieIntent(Context context, Movie movie) {
        Intent intent = new Intent(context, MediaDetailActivity.class);
        intent.putExtra(Movie.class.getSimpleName(), movie);
        return intent;
    }

    public static Intent newTvIntent(Context context, TvShow tvShow) {
        Intent intent = new Intent(context, MediaDetailActivity.class);
        intent.putExtra(TvShow.class.getSimpleName(), tvShow);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finishAfterTransition();
            }
        });

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            movie = BundleCompat.getParcelable(extras, Movie.class.getSimpleName(), Movie.class);
            tvShow = BundleCompat.getParcelable(extras, TvShow.class.getSimpleName(), TvShow.class);
        }
        if (movie != null) {
            addFragment(DetailFragment.newInstance(movie));
        } else if (tvShow != null) {
            addFragment(TvDetailFragment.newInstance(tvShow));
        } else {
            Log.e(TAG, "Launched without a movie or TV show");
            finish();
            return;
        }

        glideBackgroundManager = new GlideBackgroundManager(this);
        updateBackground();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isFinishing() || isDestroyed()) {
            return;
        }
        updateBackground();
    }

    @Override
    protected void onDestroy() {
        if (glideBackgroundManager != null) {
            glideBackgroundManager.release();
            glideBackgroundManager = null;
        }
        super.onDestroy();
    }

    private void updateBackground() {
        if (glideBackgroundManager == null) {
            return;
        }
        String backdropPath = movie != null ? movie.getBackdropPath()
                : tvShow != null ? tvShow.getBackdropPath() : null;
        glideBackgroundManager.loadImage(ImageUrls.backdrop(backdropPath));
    }
}
