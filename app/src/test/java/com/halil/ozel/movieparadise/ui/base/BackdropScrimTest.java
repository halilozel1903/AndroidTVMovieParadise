package com.halil.ozel.movieparadise.ui.base;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.graphics.Bitmap;
import android.graphics.Color;

import androidx.core.graphics.ColorUtils;

import com.bumptech.glide.load.engine.bitmap_recycle.BitmapPoolAdapter;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, application = Application.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class BackdropScrimTest {

    private static final int SCRIM_COLOR = Color.rgb(8, 11, 18);
    private static final double READABLE_CONTRAST = 4.5;

    @Test
    public void whiteTextIsReadableOnAWhiteBackdrop() {
        Bitmap white = Bitmap.createBitmap(192, 108, Bitmap.Config.ARGB_8888);
        white.eraseColor(Color.WHITE);

        Bitmap result = new BackdropScrim(SCRIM_COLOR)
                .transform(new BitmapPoolAdapter(), white, 192, 108);

        // The overview of the detail screens ends at about 94% of the width.
        for (int x = 0; x < 192 * 0.94; x += 4) {
            double contrast = ColorUtils.calculateContrast(Color.WHITE, result.getPixel(x, 20));
            assertTrue("contrast at " + x + " is " + contrast, contrast >= READABLE_CONTRAST);
        }
    }

    @Test
    public void darkImagesAreNotVeiled() {
        assertEquals(0, BackdropScrim.veilAlpha(0.1f));
    }
}
