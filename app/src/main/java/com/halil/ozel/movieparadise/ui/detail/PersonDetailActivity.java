package com.halil.ozel.movieparadise.ui.detail;

import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.core.os.BundleCompat;

import com.halil.ozel.movieparadise.data.api.ImageUrls;
import com.halil.ozel.movieparadise.data.models.CastMember;
import com.halil.ozel.movieparadise.ui.base.BaseTVActivity;
import com.halil.ozel.movieparadise.ui.base.GlideBackgroundManager;

public class PersonDetailActivity extends BaseTVActivity implements PersonBackgroundHost {

    private GlideBackgroundManager glideBackgroundManager;
    private CastMember castMember;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finishAfterTransition();
            }
        });

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            castMember = BundleCompat.getParcelable(
                    extras, CastMember.class.getSimpleName(), CastMember.class);
        }

        if (castMember == null) {
            finish();
            return;
        }
        addFragment(PersonDetailFragment.newInstance(castMember));
        glideBackgroundManager = new GlideBackgroundManager(this);
        glideBackgroundManager.loadImage(null);
    }

    @Override
    protected void onDestroy() {
        if (glideBackgroundManager != null) {
            glideBackgroundManager.release();
            glideBackgroundManager = null;
        }
        super.onDestroy();
    }

    @Override
    public void updatePersonBackground(@Nullable String backdropPath) {
        if (glideBackgroundManager == null || isFinishing() || isDestroyed()) {
            return;
        }
        glideBackgroundManager.loadImage(ImageUrls.backdrop(backdropPath));
    }
}
