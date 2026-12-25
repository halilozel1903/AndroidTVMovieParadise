package com.halil.ozel.movieparadise.ui.detail;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.ToIntFunction;

/**
 * Cleans up a filmography: TMDB returns it unordered, with one entry per role.
 */
final class PersonCredits {

    private PersonCredits() {
    }

    /** @return titles with a poster, each once, the ones with the most votes first */
    static <T> List<T> bestKnownFirst(@Nullable List<T> credits,
                                      Function<T, String> getId,
                                      Function<T, String> getPoster,
                                      ToIntFunction<T> getVoteCount) {
        List<T> result = new ArrayList<>();
        if (credits == null) {
            return result;
        }
        Set<String> ids = new HashSet<>();
        for (T credit : credits) {
            if (credit != null && getPoster.apply(credit) != null && ids.add(getId.apply(credit))) {
                result.add(credit);
            }
        }
        result.sort(Comparator.comparingInt(getVoteCount).reversed());
        return result;
    }
}
