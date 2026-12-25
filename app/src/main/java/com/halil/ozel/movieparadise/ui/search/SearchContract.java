package com.halil.ozel.movieparadise.ui.search;

import com.halil.ozel.movieparadise.data.models.Movie;
import com.halil.ozel.movieparadise.data.models.TvShow;

import java.util.List;

public interface SearchContract {

    interface View {
        void onSearchStarted();
        void clearResults();
        /** At least one of the lists has items; both hold only titles with a poster. */
        void showResults(List<Movie> movies, List<TvShow> shows);
        void showEmpty();
        void showSearchError(Throwable throwable);
    }

    interface Presenter {
        void attachView(View view);
        void detachView();
        void search(String query);
        void retryLastSearch();
    }
}
