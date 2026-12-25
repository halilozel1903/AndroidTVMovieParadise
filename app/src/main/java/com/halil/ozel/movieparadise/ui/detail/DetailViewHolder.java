package com.halil.ozel.movieparadise.ui.detail;

import android.content.res.Resources;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.leanback.widget.Presenter;

import com.halil.ozel.movieparadise.R;
import com.halil.ozel.movieparadise.data.models.MovieDetails;
import com.halil.ozel.movieparadise.data.models.TvShow;
import com.halil.ozel.movieparadise.ui.common.MediaText;

public class DetailViewHolder extends Presenter.ViewHolder {

    private final TextView titleTv;
    private final TextView taglineTv;
    private final TextView metaTv;
    private final TextView directorTv;
    private final TextView overviewTv;

    public DetailViewHolder(View view) {
        super(view);
        titleTv = view.findViewById(R.id.movie_title);
        taglineTv = view.findViewById(R.id.tagline);
        metaTv = view.findViewById(R.id.meta);
        directorTv = view.findViewById(R.id.director_tv);
        overviewTv = view.findViewById(R.id.overview);
    }

    public void bind(Object item) {
        if (item instanceof MovieDetails) {
            bindMovie((MovieDetails) item);
        } else if (item instanceof TvShow) {
            bindTvShow((TvShow) item);
        }
    }

    private void bindMovie(MovieDetails movie) {
        Resources resources = view.getResources();
        titleTv.setText(MediaText.hasText(movie.getTitle())
                ? movie.getTitle() : movie.getOriginalTitle());
        MediaText.setTextOrGone(taglineTv, movie.getTagline());
        MediaText.setTextOrGone(metaTv, MediaText.meta(view.getContext(),
                movie.getVoteAverage(), movie.getReleaseDate(),
                MediaText.runtime(resources, movie.getRuntime())));
        MediaText.setTextOrGone(directorTv, MediaText.hasText(movie.getDirector())
                ? resources.getString(R.string.director_format, movie.getDirector()) : null);
        MediaText.setTextOrGone(overviewTv, movie.getOverview());
    }

    private void bindTvShow(TvShow show) {
        Resources resources = view.getResources();
        titleTv.setText(MediaText.hasText(show.getName())
                ? show.getName() : show.getOriginalName());
        MediaText.setTextOrGone(taglineTv, show.getTagline());
        MediaText.setTextOrGone(metaTv, MediaText.meta(view.getContext(),
                show.getVoteAverage(), show.getFirstAirDate(),
                quantity(resources, R.plurals.seasons, show.getNumberOfSeasons()),
                quantity(resources, R.plurals.episodes, show.getNumberOfEpisodes()),
                episodeRuntime(resources, show)));
        MediaText.setTextOrGone(directorTv, null);
        MediaText.setTextOrGone(overviewTv, show.getOverview());
    }

    @Nullable
    private static String quantity(Resources resources, int pluralRes, int count) {
        return count > 0 ? resources.getQuantityString(pluralRes, count, count) : null;
    }

    @Nullable
    private static String episodeRuntime(Resources resources, TvShow show) {
        if (show.getEpisodeRunTime() == null || show.getEpisodeRunTime().isEmpty()) {
            return null;
        }
        Integer minutes = show.getEpisodeRunTime().get(0);
        return minutes == null || minutes <= 0
                ? null : resources.getString(R.string.runtime_per_episode, minutes);
    }
}
