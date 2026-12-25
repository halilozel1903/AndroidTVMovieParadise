package com.halil.ozel.movieparadise.data.api;

import static org.junit.Assert.assertEquals;

import com.halil.ozel.movieparadise.data.models.MovieDetails;

import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import io.reactivex.rxjava3.core.Observable;

public class OverviewFallbackTest {

    private final List<String> requestedLanguages = new ArrayList<>();

    private static Observable<MovieDetails> details(String overview) {
        MovieDetails details = new MovieDetails();
        details.setOverview(overview);
        return Observable.just(details);
    }

    private String load(Observable<MovieDetails> localized, Observable<MovieDetails> english) {
        return OverviewFallback.load(language -> {
            requestedLanguages.add(language);
            return language == null ? localized : english;
        }, MovieDetails::getOverview, MovieDetails::setOverview).blockingFirst().getOverview();
    }

    @Test
    public void asksOnlyOnceWhenTheTextIsTranslated() {
        assertEquals("Türkçe özet", load(details("Türkçe özet"), details("English")));
        assertEquals(1, requestedLanguages.size());
    }

    @Test
    public void borrowsTheEnglishTextWhenThereIsNoTranslation() {
        assertEquals("English", load(details(""), details("English")));
        assertEquals("en-US", requestedLanguages.get(1));
    }

    @Test
    public void keepsTheDetailsWhenTheSecondRequestFails() {
        assertEquals("", load(details(""), Observable.error(new IOException("offline"))));
    }
}
