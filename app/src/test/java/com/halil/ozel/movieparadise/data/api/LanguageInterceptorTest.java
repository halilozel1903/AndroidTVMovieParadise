package com.halil.ozel.movieparadise.data.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.Collections;
import java.util.Locale;

import mockwebserver3.MockResponse;
import mockwebserver3.MockWebServer;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class LanguageInterceptorTest {

    private Locale previousLocale;
    private MockWebServer server;
    private OkHttpClient client;

    @Before
    public void setUp() throws IOException {
        previousLocale = Locale.getDefault();
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        server = new MockWebServer();
        server.start();
        client = new OkHttpClient.Builder().addInterceptor(new LanguageInterceptor()).build();
    }

    @After
    public void tearDown() {
        server.close();
        Locale.setDefault(previousLocale);
    }

    private String requestedLanguage(String path) throws Exception {
        server.enqueue(new MockResponse.Builder().code(200).body("{}").build());
        Request request = new Request.Builder().url(server.url(path)).build();
        try (Response response = client.newCall(request).execute()) {
            assertEquals(200, response.code());
        }
        return server.takeRequest().getUrl().queryParameter(LanguageInterceptor.LANGUAGE_PARAM);
    }

    @Test
    public void asksForTheDeviceLanguage() throws Exception {
        assertEquals("tr-TR", requestedLanguage("/3/movie/popular?page=2"));
    }

    @Test
    public void keepsAnExplicitLanguage() throws Exception {
        server.enqueue(new MockResponse.Builder().code(200).body("{}").build());
        Request request = new Request.Builder()
                .url(server.url("/3/movie/1?language=en-US")).build();
        client.newCall(request).execute().close();

        assertEquals(Collections.singletonList("en-US"),
                server.takeRequest().getUrl().queryParameterValues("language"));
    }

    @Test
    public void leavesVideosAndImagesUnfiltered() throws Exception {
        assertNull(requestedLanguage("/3/movie/1/videos"));
        assertNull(requestedLanguage("/3/person/1/images"));
    }

    @Test
    public void buildsTagsTmdbUnderstands() {
        assertEquals("tr", LanguageInterceptor.languageTag(Locale.forLanguageTag("tr")));
        assertEquals("zh-TW", LanguageInterceptor.languageTag(Locale.forLanguageTag("zh-Hant-TW")));
        // Java still calls Hebrew "iw" internally on some versions; TMDB only knows "he".
        assertEquals("he-IL", LanguageInterceptor.languageTag(Locale.forLanguageTag("he-IL")));
    }
}
