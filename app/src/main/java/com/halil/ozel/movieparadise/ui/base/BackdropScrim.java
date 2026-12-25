package com.halil.ozel.movieparadise.ui.base;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;

import androidx.annotation.NonNull;

import com.bumptech.glide.load.engine.bitmap_recycle.BitmapPool;
import com.bumptech.glide.load.resource.bitmap.BitmapTransformation;
import com.bumptech.glide.load.resource.bitmap.TransformationUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Crops a backdrop to the screen and fades it into the app background towards the left and the
 * bottom, where titles and rows are drawn. Bright images are darkened as a whole, so that white
 * text stays readable on them.
 */
public final class BackdropScrim extends BitmapTransformation {

    /** Bump the version whenever the gradients change, or Glide keeps serving cached results. */
    private static final String ID = "com.halil.ozel.movieparadise.BackdropScrim.v2";
    private static final byte[] ID_BYTES = ID.getBytes(StandardCharsets.UTF_8);

    private final int scrimColor;

    public BackdropScrim(int scrimColor) {
        this.scrimColor = scrimColor;
    }

    @Override
    protected Bitmap transform(@NonNull BitmapPool pool, @NonNull Bitmap toTransform,
                               int outWidth, int outHeight) {
        Bitmap cropped = TransformationUtils.centerCrop(pool, toTransform, outWidth, outHeight);
        Bitmap result = pool.get(outWidth, outHeight, Bitmap.Config.ARGB_8888);
        result.setHasAlpha(false);

        Canvas canvas = new Canvas(result);
        canvas.drawBitmap(cropped, 0, 0, null);
        canvas.drawColor(withAlpha(veilAlpha(averageLuminance(cropped))));
        Paint paint = new Paint(Paint.DITHER_FLAG);
        paint.setShader(new LinearGradient(0, 0, outWidth * 0.85f, 0,
                new int[]{withAlpha(0xF2), withAlpha(0xC8), withAlpha(0x33)},
                new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, outWidth, outHeight, paint);
        paint.setShader(new LinearGradient(0, outHeight * 0.3f, 0, outHeight,
                withAlpha(0x00), withAlpha(0xF5), Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, outWidth, outHeight, paint);
        canvas.setBitmap(null);

        if (cropped != toTransform) {
            pool.put(cropped);
        }
        return result;
    }

    /** Dark images stay vivid; the brighter one is, the more it needs to be toned down. */
    static int veilAlpha(float luminance) {
        return Math.round(255 * Math.max(0f, Math.min(0.65f, (luminance - 0.25f) * 1.2f)));
    }

    /** @return perceived brightness of the image, from 0 (black) to 1 (white) */
    private static float averageLuminance(Bitmap bitmap) {
        int samples = 24;
        float sum = 0;
        for (int row = 0; row < samples; row++) {
            for (int column = 0; column < samples; column++) {
                int pixel = bitmap.getPixel(bitmap.getWidth() * column / samples,
                        bitmap.getHeight() * row / samples);
                sum += 0.299f * Color.red(pixel) + 0.587f * Color.green(pixel)
                        + 0.114f * Color.blue(pixel);
            }
        }
        return sum / (255f * samples * samples);
    }

    private int withAlpha(int alpha) {
        return (scrimColor & 0x00FFFFFF) | (alpha << 24);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof BackdropScrim && ((BackdropScrim) other).scrimColor == scrimColor;
    }

    @Override
    public int hashCode() {
        return ID.hashCode() * 31 + scrimColor;
    }

    @Override
    public void updateDiskCacheKey(@NonNull MessageDigest messageDigest) {
        messageDigest.update(ID_BYTES);
        messageDigest.update(Integer.toHexString(scrimColor).getBytes(StandardCharsets.UTF_8));
    }
}
