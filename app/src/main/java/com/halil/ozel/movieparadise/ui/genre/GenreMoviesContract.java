package com.halil.ozel.movieparadise.ui.genre;


import java.util.List;

public interface GenreMoviesContract {

    interface View {
        void onLoadStarted(boolean isFirstPage);
        /** @param items movies or TV shows */
        void showItems(List<?> items);
        void showEmpty();
        void showLoadError(Throwable throwable);
    }

    interface Presenter {
        void attachView(View view);
        void detachView();
        void loadNextPage(int genreId, boolean tvShows);
        boolean canLoadMore();
    }
}
