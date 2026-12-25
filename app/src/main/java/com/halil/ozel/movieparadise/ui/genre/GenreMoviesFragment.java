package com.halil.ozel.movieparadise.ui.genre;

import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.os.BundleCompat;
import androidx.leanback.app.VerticalGridSupportFragment;
import androidx.leanback.widget.ArrayObjectAdapter;
import androidx.leanback.widget.OnItemViewClickedListener;
import androidx.leanback.widget.OnItemViewSelectedListener;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowPresenter;
import androidx.leanback.widget.VerticalGridPresenter;

import com.halil.ozel.movieparadise.App;
import com.halil.ozel.movieparadise.R;
import com.halil.ozel.movieparadise.data.models.Genre;
import com.halil.ozel.movieparadise.data.models.Movie;
import com.halil.ozel.movieparadise.data.models.TvShow;
import com.halil.ozel.movieparadise.ui.base.TvRows;
import com.halil.ozel.movieparadise.ui.common.MediaNavigator;
import com.halil.ozel.movieparadise.ui.common.RowLoadingHelper;
import com.halil.ozel.movieparadise.ui.movie.MoviePresenter;
import com.halil.ozel.movieparadise.ui.tv.TvShowPresenter;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.inject.Inject;

public class GenreMoviesFragment extends VerticalGridSupportFragment
        implements OnItemViewClickedListener, OnItemViewSelectedListener, GenreMoviesContract.View {

    private static final String TAG = "GenreMoviesFragment";
    private static final String ARG_GENRE = "arg_genre";
    private static final String ARG_TV_SHOWS = "arg_tv_shows";
    private static final int GRID_COLUMNS = 5;
    private static final int LOAD_MORE_THRESHOLD = 8;
    private static final int GRID_SKELETON_COUNT = 10;

    @Inject
    GenreMoviesPresenter presenter;

    private Genre genre;
    private boolean tvShows;
    private ArrayObjectAdapter itemsAdapter;
    private final Set<String> shownIds = new HashSet<>();
    private final RowLoadingHelper rowLoadingHelper = new RowLoadingHelper();

    public static GenreMoviesFragment newInstance(Genre genre, boolean tvShows) {
        Bundle args = new Bundle();
        args.putParcelable(ARG_GENRE, genre);
        args.putBoolean(ARG_TV_SHOWS, tvShows);
        GenreMoviesFragment fragment = new GenreMoviesFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        App.instance().appComponent().inject(this);
        presenter.attachView(this);

        if (getArguments() == null || !getArguments().containsKey(ARG_GENRE)) {
            throw new IllegalArgumentException("A genre is necessary for GenreMoviesFragment");
        }
        genre = BundleCompat.getParcelable(getArguments(), ARG_GENRE, Genre.class);
        if (genre == null) {
            throw new IllegalArgumentException("A genre is necessary for GenreMoviesFragment");
        }

        tvShows = getArguments().getBoolean(ARG_TV_SHOWS);

        setTitle(getString(R.string.genre_grid_title, genre.getName(),
                getString(tvShows ? R.string.series_label : R.string.movies_label)));
        setupGrid();
        presenter.loadNextPage(genre.getId(), tvShows);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Leanback puts titles at the end; there is no search button here to make room for.
        View title = view.findViewById(androidx.leanback.R.id.title_text);
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) title.getLayoutParams();
        params.gravity = Gravity.START | Gravity.CENTER_VERTICAL;
        params.setMarginStart(getResources().getDimensionPixelSize(R.dimen.grid_title_margin_start));
        title.setLayoutParams(params);
    }

    private void setupGrid() {
        VerticalGridPresenter gridPresenter = TvRows.verticalGridPresenter();
        gridPresenter.setNumberOfColumns(GRID_COLUMNS);
        setGridPresenter(gridPresenter);

        itemsAdapter = new ArrayObjectAdapter(
                tvShows
                        ? rowLoadingHelper.createSelector(new TvShowPresenter(), TvShow.class)
                        : rowLoadingHelper.createSelector(new MoviePresenter(), Movie.class));
        setAdapter(itemsAdapter);
        setOnItemViewClickedListener(this);
        setOnItemViewSelectedListener(this);
    }

    @Override
    public void onLoadStarted(boolean isFirstPage) {
        if (isFirstPage) {
            rowLoadingHelper.showInitialLoading(itemsAdapter, GRID_SKELETON_COUNT);
        } else {
            rowLoadingHelper.showPaginationLoading(itemsAdapter, RowLoadingHelper.PAGINATION_SKELETON_COUNT);
        }
    }

    @Override
    public void showItems(List<?> items) {
        rowLoadingHelper.clearLoading(itemsAdapter);
        rowLoadingHelper.clearState(itemsAdapter);
        for (Object item : items) {
            // Popularity shifts between two page requests, so a title can come back twice.
            if (hasPoster(item) && shownIds.add(idOf(item))) {
                itemsAdapter.add(item);
            }
        }
    }

    private static boolean hasPoster(Object item) {
        return item instanceof Movie ? ((Movie) item).getPosterPath() != null
                : item instanceof TvShow && ((TvShow) item).getPosterPath() != null;
    }

    private static String idOf(Object item) {
        return item instanceof Movie ? ((Movie) item).getId() : ((TvShow) item).getId();
    }

    @Override
    public void showEmpty() {
        rowLoadingHelper.clearLoading(itemsAdapter);
        rowLoadingHelper.showEmpty(itemsAdapter, getString(R.string.empty_genre));
    }

    @Override
    public void showLoadError(Throwable throwable) {
        rowLoadingHelper.showError(
                itemsAdapter,
                getString(R.string.error_network),
                () -> presenter.loadNextPage(genre.getId(), tvShows));
        Log.e(TAG, "fetchMoviesByGenre error", throwable);
    }

    @Override
    public void onItemSelected(Presenter.ViewHolder itemVH, Object item,
                               RowPresenter.ViewHolder rowVH, Row row) {
        boolean isMovie = item instanceof Movie;
        if (!isMovie && !(item instanceof TvShow)) {
            return;
        }
        if (getActivity() instanceof GenreMoviesActivity) {
            ((GenreMoviesActivity) getActivity()).updateBackground(isMovie
                    ? ((Movie) item).getBackdropPath() : ((TvShow) item).getBackdropPath());
        }
        if (itemsAdapter.indexOf(item) >= rowLoadingHelper.getContentSize(itemsAdapter) - LOAD_MORE_THRESHOLD
                && presenter.canLoadMore()) {
            presenter.loadNextPage(genre.getId(), tvShows);
        }
    }

    @Override
    public void onItemClicked(Presenter.ViewHolder itemVH, Object item,
                              RowPresenter.ViewHolder rowVH, Row row) {
        MediaNavigator.open(requireActivity(), itemVH, item);
    }

    @Override
    public void onDestroy() {
        presenter.detachView();
        super.onDestroy();
    }
}
