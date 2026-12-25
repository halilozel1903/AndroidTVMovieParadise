package com.halil.ozel.movieparadise.ui.common;

import android.content.Context;
import android.content.res.Resources;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.halil.ozel.movieparadise.R;

import java.util.Locale;

/**
 * Text shared by the home hero, the cards and the detail screens.
 */
public final class MediaText {

    private static final String SEPARATOR = "   •   ";

    private MediaText() {
    }

    /** Joins the rating, the release year and any extra parts, skipping whatever is missing. */
    public static CharSequence meta(Context context, float rating, @Nullable String date,
                                    String... extras) {
        SpannableStringBuilder text = new SpannableStringBuilder();
        String ratingText = rating(rating);
        if (ratingText != null) {
            text.append(ratingText);
            text.setSpan(new ForegroundColorSpan(ContextCompat.getColor(context, R.color.rating_gold)),
                    0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        append(text, year(date));
        for (String extra : extras) {
            append(text, extra);
        }
        return text;
    }

    private static void append(SpannableStringBuilder text, @Nullable String part) {
        if (!hasText(part)) {
            return;
        }
        if (text.length() > 0) {
            text.append(SEPARATOR);
        }
        text.append(part);
    }

    /** @return {@code null} for unrated titles, which TMDB reports as 0. */
    @Nullable
    public static String rating(float rating) {
        return rating > 0f ? String.format(Locale.getDefault(), "★ %.1f", rating) : null;
    }

    @Nullable
    public static String year(@Nullable String date) {
        return date != null && date.length() >= 4 ? date.substring(0, 4) : null;
    }

    @Nullable
    public static String runtime(Resources resources, int minutes) {
        if (minutes <= 0) {
            return null;
        }
        int hours = minutes / 60;
        return hours == 0
                ? resources.getString(R.string.runtime_minutes, minutes)
                : resources.getString(R.string.runtime_hours_minutes, hours, minutes % 60);
    }

    public static void setTextOrGone(TextView view, @Nullable CharSequence text) {
        boolean visible = text != null && !text.toString().trim().isEmpty();
        view.setText(visible ? text : null);
        view.setVisibility(visible ? TextView.VISIBLE : TextView.GONE);
    }

    public static boolean hasText(@Nullable String value) {
        return value != null && !value.trim().isEmpty();
    }
}
