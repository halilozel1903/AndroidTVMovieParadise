package com.halil.ozel.movieparadise.data.api;

import androidx.annotation.Nullable;

/**
 * Builds TMDB image URLs. Every method returns {@code null} when there is no image, so callers
 * show their placeholder instead of requesting a broken address.
 */
public final class ImageUrls {

    private static final String BASE_URL = "https://image.tmdb.org/t/p/";

    private ImageUrls() {
    }

    @Nullable
    public static String poster(@Nullable String path) {
        return build("w500", path);
    }

    @Nullable
    public static String backdrop(@Nullable String path) {
        return build("w1280", path);
    }

    @Nullable
    public static String profile(@Nullable String path) {
        return build("h632", path);
    }

    @Nullable
    public static String providerLogo(@Nullable String path) {
        return build("w154", path);
    }

    @Nullable
    private static String build(String size, @Nullable String path) {
        if (path == null || path.trim().isEmpty()) {
            return null;
        }
        return BASE_URL + size + (path.startsWith("/") ? path : "/" + path);
    }
}
