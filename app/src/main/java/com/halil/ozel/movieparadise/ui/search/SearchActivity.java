package com.halil.ozel.movieparadise.ui.search;

import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;

import com.halil.ozel.movieparadise.R;
import com.halil.ozel.movieparadise.data.api.ImageUrls;
import com.halil.ozel.movieparadise.ui.base.BaseTVActivity;
import com.halil.ozel.movieparadise.ui.base.GlideBackgroundManager;

/**
 * Hosts the {@link SearchFragment} with TV styling and dynamic background.
 */
public class SearchActivity extends BaseTVActivity {

    private GlideBackgroundManager glideBackgroundManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        glideBackgroundManager = new GlideBackgroundManager(this);
        glideBackgroundManager.loadImage(null);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });

        if (getSupportFragmentManager().findFragmentById(R.id.tv_frame_content) == null) {
            addFragment(SearchFragment.newInstance());
        }
    }

    public void updateBackground(@Nullable String backdropPath) {
        if (glideBackgroundManager != null) {
            glideBackgroundManager.loadImage(ImageUrls.backdrop(backdropPath));
        }
    }

    @Override
    protected void onDestroy() {
        if (glideBackgroundManager != null) {
            glideBackgroundManager.release();
            glideBackgroundManager = null;
        }
        super.onDestroy();
    }
}
