package com.halil.ozel.movieparadise.ui.detail;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.os.BundleCompat;
import androidx.leanback.app.DetailsSupportFragment;
import androidx.leanback.widget.ArrayObjectAdapter;
import androidx.leanback.widget.ClassPresenterSelector;
import androidx.leanback.widget.DetailsOverviewRow;
import androidx.leanback.widget.FullWidthDetailsOverviewSharedElementHelper;
import androidx.leanback.widget.HeaderItem;
import androidx.leanback.widget.ListRow;
import androidx.leanback.widget.OnItemViewClickedListener;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowPresenter;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.halil.ozel.movieparadise.App;
import com.halil.ozel.movieparadise.R;
import com.halil.ozel.movieparadise.data.api.ImageUrls;
import com.halil.ozel.movieparadise.data.api.OverviewFallback;
import com.halil.ozel.movieparadise.data.api.TheMovieDbAPI;
import com.halil.ozel.movieparadise.data.models.CastMember;
import com.halil.ozel.movieparadise.data.models.CreditsResponse;
import com.halil.ozel.movieparadise.data.models.CrewMember;
import com.halil.ozel.movieparadise.data.models.Genre;
import com.halil.ozel.movieparadise.data.models.Movie;
import com.halil.ozel.movieparadise.data.models.MovieDetails;
import com.halil.ozel.movieparadise.data.models.VideoResponse;
import com.halil.ozel.movieparadise.data.models.WatchProvider;
import com.halil.ozel.movieparadise.ui.base.TvRows;
import com.halil.ozel.movieparadise.ui.common.MediaNavigator;
import com.halil.ozel.movieparadise.ui.common.RowLoadingHelper;
import com.halil.ozel.movieparadise.ui.genre.GenreMoviesActivity;
import com.halil.ozel.movieparadise.ui.movie.MoviePresenter;

import java.util.List;
import java.util.stream.Collectors;

import javax.inject.Inject;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class DetailFragment extends DetailsSupportFragment implements OnItemViewClickedListener {

    public static final String TRANSITION_NAME = "poster_transition";
    private static final String TAG = "DetailFragment";
    private static final int CAST_SKELETON_COUNT = 6;
    private static final int RECOMMENDATIONS_SKELETON_COUNT = 6;

    @Inject
    TheMovieDbAPI theMovieDbAPI;

    private Movie movie;
    private MovieDetails movieDetails;
    private ArrayObjectAdapter arrayObjectAdapter;
    private DetailsOverviewRow detailsOverviewRow;
    private final RowLoadingHelper castLoadingHelper = new RowLoadingHelper();
    private final RowLoadingHelper recommendationsLoadingHelper = new RowLoadingHelper();
    private final ArrayObjectAdapter castAdapter = new ArrayObjectAdapter(
            castLoadingHelper.createSelector(new PersonPresenter(), CastMember.class));
    private final ArrayObjectAdapter mRecommendationsAdapter = new ArrayObjectAdapter(
            recommendationsLoadingHelper.createSelector(new MoviePresenter(), Movie.class));
    private final RecommendationRowHelper<Movie> recommendationsHelper =
            new RecommendationRowHelper<>(
                    mRecommendationsAdapter,
                    Movie::getId,
                    Movie::getPosterPath,
                    new RecommendationRowHelper.ResultListener() {
                        @Override
                        public void onRecommendationsReady() {
                            recommendationsLoadingHelper.clearLoading(mRecommendationsAdapter);
                            addRowIfMissing(mRecommendationsRow, getRecommendationsInsertIndex());
                        }

                        @Override
                        public void onRecommendationsEmpty() {
                            recommendationsLoadingHelper.clearLoading(mRecommendationsAdapter);
                            removeRow(mRecommendationsRow);
                        }
                    });
    private ListRow castRow;
    private ListRow mRecommendationsRow;
    private final DetailTagRowsHelper tagRowsHelper = new DetailTagRowsHelper();
    private final DetailActions actions = new DetailActions();
    private String youtubeID;
    private final CompositeDisposable disposables = new CompositeDisposable();

    public static DetailFragment newInstance(Movie movie) {
        Bundle args = new Bundle();
        args.putParcelable(Movie.class.getSimpleName(), movie);
        DetailFragment fragment = new DetailFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        App.instance().appComponent().inject(this);

        if (getArguments() == null || !getArguments().containsKey(Movie.class.getSimpleName())) {
            Log.e(TAG, "DetailFragment launched without required Movie argument");
            if (getActivity() != null) {
                // Close the host activity gracefully instead of crashing
                getActivity().finish();
            }
            return;
        }
        movie = BundleCompat.getParcelable(getArguments(), Movie.class.getSimpleName(), Movie.class);

        if (movie == null) {
            Log.e(TAG, "Movie parcelable is null in DetailFragment");
            if (getActivity() != null) getActivity().finish();
            return;
        }

        Log.d(TAG, "DetailFragment received movie: id=" + movie.getId() + " title=" + movie.getTitle());

        setUpAdapter();
        setUpDetailsOverviewRow();
        setUpCastMembers();
        setupRecommendationsRow();
        setOnItemViewClickedListener(this);
    }

    private void setUpAdapter() {
        CustomDetailPresenter customDetailPresenter =
                new CustomDetailPresenter(new DetailDescriptionPresenter());

        FullWidthDetailsOverviewSharedElementHelper helper = new FullWidthDetailsOverviewSharedElementHelper();
        helper.setSharedElementEnterTransition(getActivity(), TRANSITION_NAME);
        customDetailPresenter.setListener(helper);
        customDetailPresenter.setParticipatingEntranceTransition(false);

        customDetailPresenter.setOnActionClickedListener(action -> {
            int actionId = (int) action.getId();
            if (actionId == DetailActions.TRAILER && youtubeID != null && getActivity() != null) {
                startActivity(TrailerHelper.createPlayerIntent(requireActivity(), youtubeID));
            } else if (actionId == DetailActions.RETRY) {
                actions.setRetryVisible(requireContext(), false);
                fetchMovieDetails();
                fetchVideos();
                fetchWatchProviders();
            }
        });

        ClassPresenterSelector selector = new ClassPresenterSelector();
        selector.addClassPresenter(DetailsOverviewRow.class, customDetailPresenter);
        selector.addClassPresenter(TagListRow.class, TvRows.tagRowPresenter());
        selector.addClassPresenter(ListRow.class, TvRows.listRowPresenter());
        arrayObjectAdapter = new ArrayObjectAdapter(selector);
        setAdapter(arrayObjectAdapter);
    }

    private void setUpDetailsOverviewRow() {
        // Show basic movie info immediately by creating MovieDetails from the passed Movie.
        movieDetails = new MovieDetails(movie);
        detailsOverviewRow = new DetailsOverviewRow(movieDetails);
        detailsOverviewRow.setActionsAdapter(actions.getAdapter());
        arrayObjectAdapter.add(detailsOverviewRow);
        loadPoster();
        fetchMovieDetails();
        fetchVideos();
        fetchWatchProviders();
    }

    private void fetchWatchProviders() {
        if (movie == null || movie.getId() == null) {
            return;
        }
        disposables.add(theMovieDbAPI.getMovieWatchProviders(movie.getId())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(response -> {
                    if (movieDetails != null) {
                        movieDetails.setWatchProviders(WatchProvidersHelper.pickProviders(response));
                        refreshTagRows();
                    }
                }, e -> Log.e(TAG, "fetchWatchProviders error", e)));
    }

    private void fetchMovieDetails() {
        if (movie == null || movie.getId() == null) {
            Log.w(TAG, "fetchMovieDetails skipped: movie is null");
            return;
        }

        Log.d(TAG, "Fetching movie details for id=" + movie.getId());

        disposables.add(OverviewFallback.movie(theMovieDbAPI, movie.getId())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(this::bindMovieDetails, e -> {
                    Log.e(TAG, "fetchMovieDetails error", e);
                    actions.setRetryVisible(requireContext(), true);
                }));
    }

    private void fetchCastMembers() {
        if (movie == null || movie.getId() == null) {
            removeRow(castRow);
            return;
        }
        disposables.add(theMovieDbAPI.getCredits(movie.getId())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(this::bindCastMembers, e -> {
                    Log.e(TAG, "fetchCastMembers error", e);
                    castLoadingHelper.showError(
                            castAdapter,
                            getString(R.string.error_network),
                            this::fetchCastMembers);
                }));
    }

    private void setUpCastMembers() {
        castRow = new ListRow(new HeaderItem(0, getString(R.string.cast_label)), castAdapter);
        castLoadingHelper.showInitialLoading(castAdapter, CAST_SKELETON_COUNT);
        addRowIfMissing(castRow, getCastRowInsertIndex());
        fetchCastMembers();
    }

    private void bindCastMembers(CreditsResponse response) {
        castLoadingHelper.clearLoading(castAdapter);
        castLoadingHelper.clearState(castAdapter);
        castAdapter.clear();
        if (response != null && response.getCast() != null) {
            for (CastMember castMember : response.getCast()) {
                if (castMember.getName() != null) {
                    castAdapter.add(castMember);
                }
            }
        }
        if (castAdapter.size() > 0) {
            addRowIfMissing(castRow, getCastRowInsertIndex());
        } else {
            removeRow(castRow);
        }
        bindDirectors(response == null ? null : response.getCrew());
    }

    private void bindDirectors(@Nullable List<CrewMember> crew) {
        if (crew == null || movieDetails == null) {
            return;
        }
        String directors = crew.stream()
                .filter(member -> "Director".equals(member.getJob()) && member.getName() != null)
                .map(CrewMember::getName)
                .distinct()
                .collect(Collectors.joining(", "));
        if (!directors.isEmpty()) {
            movieDetails.setDirector(directors);
            notifyDetailsChanged();
        }
    }

    private void bindMovieDetails(MovieDetails details) {
        Log.d(TAG, "bindMovieDetails: details=" + (details == null ? "null" : details.getTitle()));
        if (details == null) {
            return;
        }
        String director = movieDetails == null ? null : movieDetails.getDirector();
        List<WatchProvider> watchProviders = movieDetails == null ? null : movieDetails.getWatchProviders();
        this.movieDetails = details;
        if (director != null) {
            this.movieDetails.setDirector(director);
        }
        if (watchProviders != null) {
            this.movieDetails.setWatchProviders(watchProviders);
        }
        detailsOverviewRow.setItem(this.movieDetails);
        refreshTagRows();
    }

    private void setupRecommendationsRow() {
        mRecommendationsRow = new ListRow(
                new HeaderItem(2, getString(R.string.recommendations_label)), mRecommendationsAdapter);
        fetchRecommendations();
    }

    private void fetchRecommendations() {
        if (movie == null || movie.getId() == null) {
            removeRow(mRecommendationsRow);
            return;
        }
        recommendationsHelper.cancel();
        recommendationsHelper.start(movie.getId(), 2);
        recommendationsLoadingHelper.showInitialLoading(mRecommendationsAdapter, RECOMMENDATIONS_SKELETON_COUNT);
        addRowIfMissing(mRecommendationsRow, getRecommendationsInsertIndex());

        disposables.add(theMovieDbAPI.getRecommendations(movie.getId())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        response -> {
                            recommendationsLoadingHelper.clearLoading(mRecommendationsAdapter);
                            recommendationsHelper.append(
                                    response == null ? null : response.getResults());
                        },
                        e -> {
                            Log.e(TAG, "fetchRecommendations error", e);
                            recommendationsHelper.finishRequest();
                        }));

        disposables.add(theMovieDbAPI.getSimilarMovies(movie.getId())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        response -> {
                            recommendationsLoadingHelper.clearLoading(mRecommendationsAdapter);
                            recommendationsHelper.append(
                                    response == null ? null : response.getResults());
                        },
                        e -> {
                            Log.e(TAG, "fetchSimilarMovies error", e);
                            recommendationsHelper.finishRequest();
                        }));
    }

    private void fetchVideos() {
        disposables.add(theMovieDbAPI.getMovieVideos(movie.getId())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(this::handleVideoResponse, e -> Log.e(TAG, "fetchVideos error", e)));
    }

    private void handleVideoResponse(VideoResponse response) {
        youtubeID = TrailerHelper.findYoutubeTrailerId(response);
        actions.setTrailerVisible(requireContext(), youtubeID != null);
    }

    private int getCastRowInsertIndex() {
        return tagRowsHelper.getCastInsertIndex(arrayObjectAdapter);
    }

    private int getRecommendationsInsertIndex() {
        int castIndex = arrayObjectAdapter.indexOf(castRow);
        return castIndex >= 0 ? castIndex + 1 : getCastRowInsertIndex();
    }

    private void addRowIfMissing(ListRow row, int index) {
        if (row == null || arrayObjectAdapter.indexOf(row) >= 0) {
            return;
        }
        int safeIndex = Math.max(0, Math.min(index, arrayObjectAdapter.size()));
        arrayObjectAdapter.add(safeIndex, row);
    }

    private void removeRow(ListRow row) {
        if (row != null && arrayObjectAdapter.indexOf(row) >= 0) {
            arrayObjectAdapter.remove(row);
        }
    }

    private final CustomTarget<Drawable> mGlideTarget = new CustomTarget<Drawable>() {
        @Override
        public void onResourceReady(@NonNull Drawable resource,
                                    @Nullable Transition<? super Drawable> transition) {
            detailsOverviewRow.setImageDrawable(resource);
        }

        @Override
        public void onLoadStarted(@Nullable Drawable placeholder) {
            detailsOverviewRow.setImageDrawable(placeholder);
        }

        @Override
        public void onLoadFailed(@Nullable Drawable errorDrawable) {
            detailsOverviewRow.setImageDrawable(errorDrawable);
        }

        @Override
        public void onLoadCleared(@Nullable Drawable placeholder) {
            // no-op
        }
    };

    private void loadPoster() {
        Glide.with(requireActivity())
                .load(ImageUrls.poster(movie.getPosterPath()))
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(R.drawable.poster_placeholder)
                .error(R.drawable.poster_placeholder)
                .into(mGlideTarget);
    }

    /** Rebinds the header after its item was changed in place. */
    private void notifyDetailsChanged() {
        int index = arrayObjectAdapter.indexOf(detailsOverviewRow);
        if (index >= 0) {
            arrayObjectAdapter.notifyArrayItemRangeChanged(index, 1);
        }
    }

    private void refreshTagRows() {
        if (movieDetails == null || getContext() == null) {
            return;
        }
        tagRowsHelper.updateGenres(arrayObjectAdapter, requireContext(), movieDetails.getGenres());
        tagRowsHelper.updateProviders(arrayObjectAdapter, requireContext(), movieDetails.getWatchProviders());
    }

    private void openGenreMovies(Genre genre) {
        if (genre == null || getActivity() == null) {
            return;
        }
        Intent intent = GenreMoviesActivity.newIntent(requireActivity(), genre, false);
        startActivity(intent);
    }

    @Override
    public void onItemClicked(Presenter.ViewHolder itemVH, Object item,
                              RowPresenter.ViewHolder rowVH, Row row) {
        if (item instanceof Genre) {
            openGenreMovies((Genre) item);
        } else {
            MediaNavigator.open(requireActivity(), itemVH, item);
        }
    }

    @Override
    public void onDestroy() {
        disposables.clear();
        super.onDestroy();
    }
}
