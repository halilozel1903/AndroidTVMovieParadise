package com.halil.ozel.movieparadise.ui.base;

import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.leanback.app.BackgroundManager;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.halil.ozel.movieparadise.R;

import java.lang.ref.WeakReference;

/**
 * Shows the backdrop of the focused title behind a Leanback screen.
 */
public class GlideBackgroundManager {

    private static final int BACKGROUND_UPDATE_DELAY_MS = 200;
    private static final int BACKDROP_WIDTH = 1280;
    private static final int BACKDROP_HEIGHT = 720;

    private final WeakReference<Activity> mActivityRef;
    private final BackgroundManager mBackgroundManager;
    private final BackdropScrim mScrim;
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private final Runnable mUpdateRunnable = this::updateBackground;

    @Nullable
    private String mPendingBackgroundUrl;

    private final CustomTarget<Drawable> mTarget =
            new CustomTarget<Drawable>(BACKDROP_WIDTH, BACKDROP_HEIGHT) {
        @Override
        public void onResourceReady(@NonNull Drawable resource,
                                    @Nullable Transition<? super Drawable> transition) {
            setBackground(resource);
        }

        @Override
        public void onLoadFailed(@Nullable Drawable errorDrawable) {
            setBackground(defaultBackground());
        }

        @Override
        public void onLoadCleared(@Nullable Drawable placeholder) {
            // no-op
        }
    };

    public GlideBackgroundManager(Activity activity) {
        mActivityRef = new WeakReference<>(activity);
        mScrim = new BackdropScrim(ContextCompat.getColor(activity, R.color.primary_dark));
        mBackgroundManager = BackgroundManager.getInstance(activity);
        mBackgroundManager.attach(activity.getWindow());
    }

    /**
     * Schedules a backdrop change with a short delay, so moving quickly through a row does not
     * request every image on the way. {@code null} shows the default background; it takes the
     * same path so that it also replaces a backdrop that is still pending or loading.
     */
    public void loadImage(@Nullable String imageUrl) {
        mPendingBackgroundUrl = imageUrl;
        mHandler.removeCallbacks(mUpdateRunnable);
        mHandler.postDelayed(mUpdateRunnable, BACKGROUND_UPDATE_DELAY_MS);
    }

    /** Cancels pending updates and detaches Glide/background resources. */
    public void release() {
        mHandler.removeCallbacks(mUpdateRunnable);
        Activity activity = mActivityRef.get();
        if (activity != null && !activity.isDestroyed() && !activity.isFinishing()) {
            Glide.with(activity).clear(mTarget);
        }
        if (mBackgroundManager.isAttached()) {
            mBackgroundManager.release();
        }
    }

    private void updateBackground() {
        Activity activity = mActivityRef.get();
        if (activity == null || activity.isDestroyed()) {
            return;
        }
        if (mPendingBackgroundUrl == null) {
            Glide.with(activity).clear(mTarget);
            setBackground(defaultBackground());
            return;
        }
        Glide.with(activity)
                .load(mPendingBackgroundUrl)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .transform(mScrim)
                .into(mTarget);
    }

    @Nullable
    private Drawable defaultBackground() {
        Activity activity = mActivityRef.get();
        return activity == null ? null : ContextCompat.getDrawable(activity, R.drawable.bg_default);
    }

    private void setBackground(@Nullable Drawable drawable) {
        if (mBackgroundManager.isAttached()) {
            mBackgroundManager.setDrawable(drawable);
        }
    }
}
