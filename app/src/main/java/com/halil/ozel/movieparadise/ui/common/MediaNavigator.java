package com.halil.ozel.movieparadise.ui.common;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityOptionsCompat;
import androidx.leanback.widget.Presenter;

import com.halil.ozel.movieparadise.data.models.CastMember;
import com.halil.ozel.movieparadise.data.models.Movie;
import com.halil.ozel.movieparadise.data.models.TvShow;
import com.halil.ozel.movieparadise.ui.detail.DetailFragment;
import com.halil.ozel.movieparadise.ui.detail.MediaDetailActivity;
import com.halil.ozel.movieparadise.ui.detail.PersonDetailActivity;
import com.halil.ozel.movieparadise.ui.movie.MovieCardView;
import com.halil.ozel.movieparadise.ui.tv.TvShowCardView;

/**
 * Opens the detail screen of a clicked card, morphing its poster into the detail poster.
 */
public final class MediaNavigator {

    private MediaNavigator() {
    }

    public static void open(Activity activity, Presenter.ViewHolder viewHolder, Object item) {
        if (item instanceof Movie) {
            activity.startActivity(
                    MediaDetailActivity.newMovieIntent(activity, (Movie) item),
                    posterTransition(activity, viewHolder));
        } else if (item instanceof TvShow) {
            activity.startActivity(
                    MediaDetailActivity.newTvIntent(activity, (TvShow) item),
                    posterTransition(activity, viewHolder));
        } else if (item instanceof CastMember) {
            Intent intent = new Intent(activity, PersonDetailActivity.class);
            intent.putExtra(CastMember.class.getSimpleName(), (CastMember) item);
            activity.startActivity(intent);
        }
    }

    @Nullable
    private static Bundle posterTransition(Activity activity, Presenter.ViewHolder viewHolder) {
        ImageView poster = null;
        if (viewHolder.view instanceof MovieCardView) {
            poster = ((MovieCardView) viewHolder.view).getPosterIV();
        } else if (viewHolder.view instanceof TvShowCardView) {
            poster = ((TvShowCardView) viewHolder.view).getPosterIV();
        }
        return poster == null ? null : ActivityOptionsCompat.makeSceneTransitionAnimation(
                activity, poster, DetailFragment.TRANSITION_NAME).toBundle();
    }
}
