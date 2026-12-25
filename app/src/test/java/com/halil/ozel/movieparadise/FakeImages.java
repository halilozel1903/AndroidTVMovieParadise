package com.halil.ozel.movieparadise;

import android.content.Context;

import com.bumptech.glide.Glide;
import com.bumptech.glide.Priority;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.Options;
import com.bumptech.glide.load.data.DataFetcher;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.ModelLoader;
import com.bumptech.glide.load.model.ModelLoaderFactory;
import com.bumptech.glide.load.model.MultiModelLoaderFactory;

import java.io.InputStream;
import java.util.function.Function;

/** Feeds Glide from the test instead of the TMDB image server. */
public final class FakeImages {

    private FakeImages() {
    }

    /** @param open returns the image for a URL; it may throw to simulate a missing one */
    public static void install(Context context, Function<String, InputStream> open) {
        Glide.get(context).getRegistry().replace(GlideUrl.class, InputStream.class,
                new ModelLoaderFactory<GlideUrl, InputStream>() {
                    @Override
                    public ModelLoader<GlideUrl, InputStream> build(MultiModelLoaderFactory factory) {
                        return new Loader(open);
                    }

                    @Override
                    public void teardown() {
                        // no-op
                    }
                });
    }

    private static final class Loader implements ModelLoader<GlideUrl, InputStream> {

        private final Function<String, InputStream> open;

        Loader(Function<String, InputStream> open) {
            this.open = open;
        }

        @Override
        public LoadData<InputStream> buildLoadData(GlideUrl url, int width, int height, Options options) {
            return new LoadData<>(url, new Fetcher(url.toStringUrl(), open));
        }

        @Override
        public boolean handles(GlideUrl url) {
            return true;
        }
    }

    private static final class Fetcher implements DataFetcher<InputStream> {

        private final String url;
        private final Function<String, InputStream> open;

        Fetcher(String url, Function<String, InputStream> open) {
            this.url = url;
            this.open = open;
        }

        @Override
        public void loadData(Priority priority, DataCallback<? super InputStream> callback) {
            try {
                callback.onDataReady(open.apply(url));
            } catch (RuntimeException e) {
                callback.onLoadFailed(e);
            }
        }

        @Override
        public void cleanup() {
            // no-op
        }

        @Override
        public void cancel() {
            // no-op
        }

        @Override
        public Class<InputStream> getDataClass() {
            return InputStream.class;
        }

        @Override
        public DataSource getDataSource() {
            return DataSource.LOCAL;
        }
    }
}
