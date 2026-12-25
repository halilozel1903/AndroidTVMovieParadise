package com.halil.ozel.movieparadise.ui.detail;

import android.content.Context;
import android.content.Intent;

import androidx.annotation.Nullable;

import com.halil.ozel.movieparadise.data.models.Video;
import com.halil.ozel.movieparadise.data.models.VideoResponse;
import com.halil.ozel.movieparadise.ui.player.PlayerActivity;

import java.util.Comparator;
import java.util.Locale;

public final class TrailerHelper {

    public static final String EXTRA_VIDEO_ID = "videoId";

    private TrailerHelper() {
    }

    @Nullable
    public static String findYoutubeTrailerId(@Nullable VideoResponse response) {
        if (response == null || response.getResults() == null || response.getResults().isEmpty()) {
            return null;
        }
        // The type is reliable; names also match things like "Official Clip" or "Trailer Reaction".
        return response.getResults().stream()
                .filter(TrailerHelper::isYoutubeVideo)
                .filter(video -> trailerScore(video) > 0)
                // max() keeps the last of equal videos, min() the first: TMDB lists the best first.
                .min(Comparator.comparingInt(video -> -trailerScore(video)))
                .map(Video::getKey)
                .orElse(null);
    }

    public static Intent createPlayerIntent(Context context, String videoId) {
        Intent intent = new Intent(context, PlayerActivity.class);
        intent.putExtra(EXTRA_VIDEO_ID, videoId);
        return intent;
    }

    private static int trailerScore(Video video) {
        if (containsIgnoreCase(video.getType(), "trailer")) {
            return containsIgnoreCase(video.getName(), "official") ? 3 : 2;
        }
        return containsIgnoreCase(video.getName(), "trailer") ? 1 : 0;
    }

    private static boolean containsIgnoreCase(@Nullable String text, String keyword) {
        return text != null && text.toLowerCase(Locale.ROOT).contains(keyword);
    }

    private static boolean isYoutubeVideo(Video video) {
        return video != null
                && video.getKey() != null
                && video.getSite() != null
                && "youtube".equalsIgnoreCase(video.getSite());
    }
}
