package com.halil.ozel.movieparadise.ui.detail;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import com.halil.ozel.movieparadise.data.models.Movie;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class PersonCreditsTest {

    private static List<String> idsOf(String json) {
        List<Movie> movies = json == null ? null
                : Arrays.asList(new Gson().fromJson(json, Movie[].class));
        return PersonCredits.bestKnownFirst(
                        movies, Movie::getId, Movie::getPosterPath, Movie::getVoteCount)
                .stream().map(Movie::getId).collect(Collectors.toList());
    }

    @Test
    public void sortsByVotesAndDropsDuplicatesAndMissingPosters() {
        assertEquals(Arrays.asList("2", "1"), idsOf("["
                + "{\"id\":\"1\",\"poster_path\":\"/a.jpg\",\"vote_count\":10},"
                + "{\"id\":\"2\",\"poster_path\":\"/b.jpg\",\"vote_count\":900},"
                + "{\"id\":\"2\",\"poster_path\":\"/b.jpg\",\"vote_count\":900},"
                + "{\"id\":\"3\",\"vote_count\":5000}"
                + "]"));
    }

    @Test
    public void acceptsAMissingList() {
        assertTrue(idsOf(null).isEmpty());
    }
}
