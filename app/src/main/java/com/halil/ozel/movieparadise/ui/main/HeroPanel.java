package com.halil.ozel.movieparadise.ui.main;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.halil.ozel.movieparadise.R;
import com.halil.ozel.movieparadise.data.models.Movie;
import com.halil.ozel.movieparadise.data.models.TvShow;
import com.halil.ozel.movieparadise.ui.common.MediaText;

/**
 * Title, rating and overview of the focused card, shown above the home rows.
 */
final class HeroPanel {

    private static final long SHIFT_DURATION_MS = 250L;
    private static final long FADE_DURATION_MS = 200L;

    private final View root;
    private final TextView titleTv;
    private final TextView metaTv;
    private final TextView overviewTv;
    private Object shownItem;

    /** Adds the panel behind the other children of {@code parent}. */
    HeroPanel(ViewGroup parent) {
        root = LayoutInflater.from(parent.getContext()).inflate(R.layout.view_hero, parent, false);
        titleTv = root.findViewById(R.id.hero_title);
        metaTv = root.findViewById(R.id.hero_meta);
        overviewTv = root.findViewById(R.id.hero_overview);
        parent.addView(root, 0);
    }

    /** Ignores items that are not titles (skeletons, errors), so the last title stays visible. */
    void show(Object item) {
        if (item == shownItem) {
            return;
        }
        if (item instanceof Movie) {
            Movie movie = (Movie) item;
            bind(movie.getTitle(), movie.getVoteAverage(), movie.getReleaseDate(),
                    R.string.type_movie, movie.getOverview());
        } else if (item instanceof TvShow) {
            TvShow show = (TvShow) item;
            bind(show.getName(), show.getVoteAverage(), show.getFirstAirDate(),
                    R.string.type_series, show.getOverview());
        } else {
            return;
        }
        shownItem = item;
        root.setAlpha(0f);
        root.animate().alpha(1f).setDuration(FADE_DURATION_MS);
    }

    /** Keeps the panel aligned with the rows, which move aside while the headers are open. */
    void setHeadersVisible(boolean visible, boolean animate) {
        float shift = visible
                ? root.getResources().getDimension(R.dimen.hero_headers_shift) : 0f;
        if (root.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) {
            shift = -shift;
        }
        if (animate) {
            root.animate().translationX(shift).setDuration(SHIFT_DURATION_MS);
        } else {
            root.setTranslationX(shift);
        }
    }

    private void bind(String title, float rating, String date, int typeRes, String overview) {
        titleTv.setText(title);
        metaTv.setText(MediaText.meta(root.getContext(), rating, date,
                root.getResources().getString(typeRes)));
        MediaText.setTextOrGone(overviewTv, overview);
    }
}
