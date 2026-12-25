package com.halil.ozel.movieparadise.ui.genre;

import androidx.annotation.Nullable;

import com.halil.ozel.movieparadise.data.api.TheMovieDbAPI;
import com.halil.ozel.movieparadise.data.models.MovieResponse;
import com.halil.ozel.movieparadise.data.models.TvShowResponse;
import com.halil.ozel.movieparadise.ui.base.BaseRxPresenter;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.ToIntFunction;

import javax.inject.Inject;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class GenreMoviesPresenter extends BaseRxPresenter implements GenreMoviesContract.Presenter {

    private static final String SORT_BY = "popularity.desc";

    private final TheMovieDbAPI theMovieDbAPI;
    private GenreMoviesContract.View view;
    private int page = 1;
    private int totalPages = 1;
    private boolean loading;

    @Inject
    public GenreMoviesPresenter(TheMovieDbAPI theMovieDbAPI) {
        this.theMovieDbAPI = theMovieDbAPI;
    }

    @Override
    public void attachView(GenreMoviesContract.View view) {
        this.view = view;
    }

    @Override
    public void detachView() {
        view = null;
        clear();
    }

    @Override
    public void loadNextPage(int genreId, boolean tvShows) {
        if (!canLoadMore()) {
            return;
        }
        loading = true;
        if (view != null) {
            view.onLoadStarted(page == 1);
        }
        if (tvShows) {
            subscribe(theMovieDbAPI.getTvShowsByGenre(genreId, SORT_BY, false, page),
                    TvShowResponse::getResults, TvShowResponse::getTotalPages);
        } else {
            subscribe(theMovieDbAPI.getMoviesByGenre(genreId, SORT_BY, false, page),
                    MovieResponse::getResults, MovieResponse::getTotalPages);
        }
    }

    private <T> void subscribe(Observable<T> request, Function<T, List<?>> getResults,
                               ToIntFunction<T> getTotalPages) {
        disposables.add(request
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        response -> onPageLoaded(
                                getResults.apply(response), getTotalPages.applyAsInt(response)),
                        throwable -> {
                            loading = false;
                            if (view != null) {
                                view.showLoadError(throwable);
                            }
                        }));
    }

    private void onPageLoaded(@Nullable List<?> results, int responseTotalPages) {
        boolean isFirstPage = page == 1;
        boolean isEmpty = results == null || results.isEmpty();
        loading = false;
        page++;
        // An empty page ends the list, whatever total_pages says.
        totalPages = isEmpty ? 0 : Math.min(responseTotalPages, TheMovieDbAPI.MAX_PAGE);
        if (view == null) {
            return;
        }
        if (isEmpty && isFirstPage) {
            view.showEmpty();
        } else {
            view.showItems(isEmpty ? Collections.emptyList() : results);
        }
    }

    @Override
    public boolean canLoadMore() {
        return !loading && page <= totalPages;
    }
}
