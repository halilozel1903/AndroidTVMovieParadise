package com.halil.ozel.movieparadise.data.api;

import androidx.annotation.Nullable;

import com.halil.ozel.movieparadise.dagger.modules.HttpClientModule;
import com.halil.ozel.movieparadise.data.models.CreditsResponse;
import com.halil.ozel.movieparadise.data.models.MovieDetails;
import com.halil.ozel.movieparadise.data.models.MovieResponse;
import com.halil.ozel.movieparadise.data.models.TvShow;
import com.halil.ozel.movieparadise.data.models.TvCreditsResponse;
import com.halil.ozel.movieparadise.data.models.TvShowResponse;
import com.halil.ozel.movieparadise.data.models.VideoResponse;
import com.halil.ozel.movieparadise.data.models.Person;
import com.halil.ozel.movieparadise.data.models.PersonImagesResponse;
import com.halil.ozel.movieparadise.data.models.MovieCreditsResponse;
import com.halil.ozel.movieparadise.data.models.WatchProvidersResponse;

import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;
import io.reactivex.rxjava3.core.Observable;

public interface TheMovieDbAPI {

    /** TMDB rejects higher pages, even when {@code total_pages} promises more. */
    int MAX_PAGE = 500;

    @GET(HttpClientModule.NOW_PLAYING)
    Observable<MovieResponse> getNowPlayingMovies(@Query("page") int page);

    @GET(HttpClientModule.TOP_RATED)
    Observable<MovieResponse> getTopRatedMovies(@Query("page") int page);

    @GET(HttpClientModule.UPCOMING)
    Observable<MovieResponse> getUpcomingMovies(@Query("page") int page);

    @GET(HttpClientModule.POPULAR)
    Observable<MovieResponse> getPopularMovies(@Query("page") int page);

    @GET(HttpClientModule.TV_ON_THE_AIR)
    Observable<TvShowResponse> getOnTheAir(@Query("page") int page);

    @GET(HttpClientModule.TV_AIRING_TODAY)
    Observable<TvShowResponse> getAiringToday(@Query("page") int page);

    @GET(HttpClientModule.TV_POPULAR)
    Observable<TvShowResponse> getPopularTv(@Query("page") int page);

    @GET(HttpClientModule.TV_TOP_RATED)
    Observable<TvShowResponse> getTopRatedTv(@Query("page") int page);

    @GET(HttpClientModule.TV + "{id}")
    Observable<TvShow> getTvShowDetails(@Path("id") String tvShowId,
                                        @Nullable @Query("language") String language);

    @GET(HttpClientModule.TV + "{id}/credits")
    Observable<CreditsResponse> getTvCredits(@Path("id") String tvShowId);

    @GET(HttpClientModule.TV + "{id}/recommendations")
    Observable<TvShowResponse> getTvRecommendations(@Path("id") String tvShowId);

    @GET(HttpClientModule.TV + "{id}/similar")
    Observable<TvShowResponse> getSimilarTvShows(@Path("id") String tvShowId);

    @GET(HttpClientModule.MOVIE + "{id}/recommendations")
    Observable<MovieResponse> getRecommendations(@Path("id") String movieId);

    @GET(HttpClientModule.MOVIE + "{id}/similar")
    Observable<MovieResponse> getSimilarMovies(@Path("id") String movieId);

    @GET(HttpClientModule.MOVIE + "{id}/credits")
    Observable<CreditsResponse> getCredits(@Path("id") String movieId);

    @GET(HttpClientModule.MOVIE + "{id}")
    Observable<MovieDetails> getMovieDetails(@Path("id") String movieId,
                                             @Nullable @Query("language") String language);

    @GET(HttpClientModule.MOVIE + "{id}/videos")
    Observable<VideoResponse> getMovieVideos(@Path("id") String movieId);

    @GET(HttpClientModule.TV + "{id}/videos")
    Observable<VideoResponse> getTvVideos(@Path("id") String tvShowId);

    @GET(HttpClientModule.SEARCH_MOVIE)
    Observable<MovieResponse> getSearchMovies(@Query("query") String query, @Query("include_adult") Boolean include_adult);

    @GET(HttpClientModule.SEARCH_TV)
    Observable<TvShowResponse> getSearchTvShows(@Query("query") String query, @Query("include_adult") Boolean includeAdult);

    @GET(HttpClientModule.DISCOVER_MOVIE)
    Observable<MovieResponse> getMoviesByGenre(@Query("with_genres") int genreId,
                                               @Query("sort_by") String sortBy,
                                               @Query("include_adult") Boolean includeAdult,
                                               @Query("page") int page);

    @GET(HttpClientModule.DISCOVER_TV)
    Observable<TvShowResponse> getTvShowsByGenre(@Query("with_genres") int genreId,
                                                 @Query("sort_by") String sortBy,
                                                 @Query("include_adult") Boolean includeAdult,
                                                 @Query("page") int page);

    @GET(HttpClientModule.PERSON + "{id}")
    Observable<Person> getPerson(@Path("id") String personId,
                                 @Nullable @Query("language") String language);

    @GET(HttpClientModule.MOVIE + "{id}/watch/providers")
    Observable<WatchProvidersResponse> getMovieWatchProviders(@Path("id") String movieId);

    @GET(HttpClientModule.TV + "{id}/watch/providers")
    Observable<WatchProvidersResponse> getTvWatchProviders(@Path("id") String tvShowId);

    @GET(HttpClientModule.PERSON + "{id}/movie_credits")
    Observable<MovieCreditsResponse> getPersonMovieCredits(@Path("id") String personId);

    @GET(HttpClientModule.PERSON + "{id}/tv_credits")
    Observable<TvCreditsResponse> getPersonTvCredits(@Path("id") String personId);

    @GET(HttpClientModule.PERSON + "{id}/images")
    Observable<PersonImagesResponse> getPersonImages(@Path("id") String personId);

}
