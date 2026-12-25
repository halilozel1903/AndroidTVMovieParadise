package com.halil.ozel.movieparadise.ui.search;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.leanback.widget.ArrayObjectAdapter;
import androidx.leanback.widget.HeaderItem;
import androidx.leanback.widget.ListRow;
import androidx.leanback.widget.ObjectAdapter;
import androidx.leanback.widget.OnItemViewClickedListener;
import androidx.leanback.widget.OnItemViewSelectedListener;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowPresenter;

import com.halil.ozel.movieparadise.App;
import com.halil.ozel.movieparadise.R;
import com.halil.ozel.movieparadise.data.models.Movie;
import com.halil.ozel.movieparadise.data.models.TvShow;
import com.halil.ozel.movieparadise.ui.base.TvRows;
import com.halil.ozel.movieparadise.ui.common.MediaNavigator;
import com.halil.ozel.movieparadise.ui.common.RowLoadingHelper;
import com.halil.ozel.movieparadise.ui.movie.MoviePresenter;
import com.halil.ozel.movieparadise.ui.tv.TvShowPresenter;

import java.util.List;

import javax.inject.Inject;

public class SearchFragment extends androidx.leanback.app.SearchSupportFragment
        implements androidx.leanback.app.SearchSupportFragment.SearchResultProvider,
                   OnItemViewClickedListener,
                   OnItemViewSelectedListener,
                   SearchContract.View {

    private static final String TAG = "SearchFragment";
    private static final String STATE_QUERY = "state_query";
    private static final int SEARCH_SKELETON_COUNT = 4;

    @Inject
    SearchPresenter presenter;

    private ArrayObjectAdapter rowsAdapter;
    private final RowLoadingHelper rowLoadingHelper = new RowLoadingHelper();
    /** Holds the skeletons and the empty or error card; replaced by the result rows. */
    private final ArrayObjectAdapter statusAdapter = new ArrayObjectAdapter(
            rowLoadingHelper.createSelector(new MoviePresenter(), Movie.class));
    private final ArrayObjectAdapter moviesAdapter = new ArrayObjectAdapter(new MoviePresenter());
    private final ArrayObjectAdapter showsAdapter = new ArrayObjectAdapter(new TvShowPresenter());
    private ListRow statusRow;
    private ListRow moviesRow;
    private ListRow showsRow;
    private String pendingQuery;
    private String currentQuery = "";

    public static SearchFragment newInstance() {
        SearchFragment fragment = new SearchFragment();
        fragment.setArguments(new Bundle());
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            pendingQuery = savedInstanceState.getString(STATE_QUERY);
        }
        App.instance().appComponent().inject(this);
        presenter.attachView(this);

        rowsAdapter = new ArrayObjectAdapter(TvRows.listRowPresenter());
        statusRow = new ListRow(new HeaderItem(0, getString(R.string.search_results_label)), statusAdapter);
        moviesRow = new ListRow(new HeaderItem(1, getString(R.string.movies_label)), moviesAdapter);
        showsRow = new ListRow(new HeaderItem(2, getString(R.string.series_label)), showsAdapter);

        setSearchResultProvider(this);
        setOnItemViewClickedListener(this);
        setOnItemViewSelectedListener(this);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setTitle(getString(R.string.search_title));

        if (pendingQuery != null && !pendingQuery.isEmpty()) {
            setSearchQuery(pendingQuery, true);
            pendingQuery = null;
        }
    }

    @Override
    public ObjectAdapter getResultsAdapter() {
        return rowsAdapter;
    }

    @Override
    public boolean onQueryTextChange(String query) {
        currentQuery = query == null ? "" : query.trim();
        presenter.search(query);
        return true;
    }

    @Override
    public boolean onQueryTextSubmit(String query) {
        return true;
    }

    @Override
    public void onSearchStarted() {
        showStatusRow();
        rowLoadingHelper.showInitialLoading(statusAdapter, SEARCH_SKELETON_COUNT);
    }

    @Override
    public void clearResults() {
        rowsAdapter.clear();
        rowLoadingHelper.clearLoading(statusAdapter);
        rowLoadingHelper.clearState(statusAdapter);
        moviesAdapter.clear();
        showsAdapter.clear();
    }

    @Override
    public void showResults(List<Movie> movies, List<TvShow> shows) {
        clearResults();
        if (!movies.isEmpty()) {
            moviesAdapter.addAll(0, movies);
            rowsAdapter.add(moviesRow);
        }
        if (!shows.isEmpty()) {
            showsAdapter.addAll(0, shows);
            rowsAdapter.add(showsRow);
        }
    }

    @Override
    public void showEmpty() {
        showStatusRow();
        rowLoadingHelper.showEmpty(statusAdapter, getString(R.string.empty_search));
    }

    @Override
    public void showSearchError(Throwable throwable) {
        showStatusRow();
        rowLoadingHelper.showError(
                statusAdapter,
                getString(R.string.error_network),
                () -> presenter.retryLastSearch());
        Log.e(TAG, "Search error", throwable);
    }

    private void showStatusRow() {
        if (rowsAdapter.indexOf(statusRow) < 0) {
            rowsAdapter.add(statusRow);
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (!currentQuery.isEmpty()) {
            outState.putString(STATE_QUERY, currentQuery);
        }
    }

    @Override
    public void onDestroy() {
        presenter.detachView();
        super.onDestroy();
    }

    @Override
    public void onItemSelected(Presenter.ViewHolder itemViewHolder, Object item,
                               RowPresenter.ViewHolder rowViewHolder, Row row) {
        if (!(getActivity() instanceof SearchActivity activity)) {
            return;
        }
        if (item instanceof Movie movie) {
            activity.updateBackground(movie.getBackdropPath());
        } else if (item instanceof TvShow show) {
            activity.updateBackground(show.getBackdropPath());
        }
    }

    @Override
    public void onItemClicked(Presenter.ViewHolder viewHolder, Object item,
                              RowPresenter.ViewHolder rowVH, Row row) {
        MediaNavigator.open(requireActivity(), viewHolder, item);
    }
}
