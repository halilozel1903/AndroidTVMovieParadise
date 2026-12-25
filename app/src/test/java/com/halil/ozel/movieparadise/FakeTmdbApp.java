package com.halil.ozel.movieparadise;

import android.app.Application;

import com.halil.ozel.movieparadise.dagger.modules.HttpClientModule;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Response;
import okhttp3.ResponseBody;

/** The real app and dependency graph, with canned TMDB answers instead of a network. */
public class FakeTmdbApp extends App {

    /** Path below {@code /3/} to JSON body. Unknown paths answer with an empty result page. */
    public final Map<String, String> responses = new ConcurrentHashMap<>();
    /** Paths that answer with a server error. */
    public final Set<String> failures = new HashSet<>();

    @Override
    protected HttpClientModule createHttpClientModule() {
        return new HttpClientModule() {
            @Override
            public OkHttpClient provideOkHttpClient(Application app) {
                return new OkHttpClient.Builder().addInterceptor(chain -> {
                    String path = chain.request().url().encodedPath().substring("/3/".length());
                    boolean failed = failures.contains(path);
                    String body = responses.getOrDefault(path,
                            "{\"page\":1,\"results\":[],\"total_pages\":1}");
                    return new Response.Builder()
                            .request(chain.request())
                            .protocol(Protocol.HTTP_1_1)
                            .code(failed ? 500 : 200)
                            .message(failed ? "Server Error" : "OK")
                            .body(ResponseBody.create(body, MediaType.get("application/json")))
                            .build();
                }).build();
            }
        };
    }
}
