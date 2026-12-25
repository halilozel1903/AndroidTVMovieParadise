package com.halil.ozel.movieparadise.data.api;

import androidx.annotation.NonNull;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Asks TMDB for titles, overviews and genre names in the device language.
 */
public final class LanguageInterceptor implements Interceptor {

    public static final String LANGUAGE_PARAM = "language";

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request original = chain.request();
        HttpUrl url = original.url();
        if (url.queryParameter(LANGUAGE_PARAM) != null || filtersByLanguage(url)) {
            return chain.proceed(original);
        }
        // Read per request: the user can change the system language while the app is alive.
        HttpUrl localized = url.newBuilder()
                .addQueryParameter(LANGUAGE_PARAM, languageTag(Locale.getDefault()))
                .build();
        return chain.proceed(original.newBuilder().url(localized).build());
    }

    /**
     * On these endpoints {@code language} drops results instead of translating them, so a
     * localized request would lose most trailers and photos.
     */
    private static boolean filtersByLanguage(HttpUrl url) {
        List<String> segments = url.pathSegments();
        String last = segments.get(segments.size() - 1);
        return "videos".equals(last) || "images".equals(last);
    }

    /** TMDB expects {@code language-COUNTRY}, without the script or variant parts. */
    static String languageTag(Locale locale) {
        String language = locale.toLanguageTag().split("-", 2)[0];
        return locale.getCountry().isEmpty() ? language : language + "-" + locale.getCountry();
    }
}
