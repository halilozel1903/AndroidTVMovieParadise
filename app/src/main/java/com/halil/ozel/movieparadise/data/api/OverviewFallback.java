package com.halil.ozel.movieparadise.data.api;

import androidx.annotation.Nullable;

import com.halil.ozel.movieparadise.data.models.MovieDetails;
import com.halil.ozel.movieparadise.data.models.Person;
import com.halil.ozel.movieparadise.data.models.TvShow;

import java.util.function.BiConsumer;
import java.util.function.Function;

import io.reactivex.rxjava3.core.Observable;

/**
 * Loads details in the device language and borrows the English text when TMDB has no
 * translation, because it returns an empty overview or biography in that case.
 */
public final class OverviewFallback {

    static final String FALLBACK_LANGUAGE = "en-US";

    private OverviewFallback() {
    }

    public static Observable<MovieDetails> movie(TheMovieDbAPI api, String id) {
        return load(language -> api.getMovieDetails(id, language),
                MovieDetails::getOverview, MovieDetails::setOverview);
    }

    public static Observable<TvShow> tvShow(TheMovieDbAPI api, String id) {
        return load(language -> api.getTvShowDetails(id, language),
                TvShow::getOverview, TvShow::setOverview);
    }

    public static Observable<Person> person(TheMovieDbAPI api, String id) {
        return load(language -> api.getPerson(id, language),
                Person::getBiography, Person::setBiography);
    }

    /** @param request takes the language to ask for; {@code null} means the device language. */
    static <T> Observable<T> load(Function<String, Observable<T>> request,
                                  Function<T, String> getText,
                                  BiConsumer<T, String> setText) {
        return request.apply(null).flatMap(localized -> {
            if (hasText(getText.apply(localized))) {
                return Observable.just(localized);
            }
            return request.apply(FALLBACK_LANGUAGE)
                    .map(english -> {
                        setText.accept(localized, getText.apply(english));
                        return localized;
                    })
                    // The text is a bonus: never lose the details that did load.
                    .onErrorReturnItem(localized);
        });
    }

    private static boolean hasText(@Nullable String value) {
        return value != null && !value.trim().isEmpty();
    }
}
