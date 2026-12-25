package com.halil.ozel.movieparadise.ui.base;

import androidx.leanback.widget.FocusHighlight;
import androidx.leanback.widget.ListRowPresenter;
import androidx.leanback.widget.VerticalGridPresenter;

/**
 * Google TV focus guidance: built-in Leanback highlight with a subtle zoom (1.06x);
 * the cards add their own focus ring.
 */
public final class TvRows {

    private TvRows() {
    }

    public static ListRowPresenter listRowPresenter() {
        return rowPresenter(FocusHighlight.ZOOM_FACTOR_XSMALL);
    }

    /** Small chip/icon rows: outline only, no zoom (avoids flicker). */
    public static ListRowPresenter tagRowPresenter() {
        return rowPresenter(FocusHighlight.ZOOM_FACTOR_NONE);
    }

    private static ListRowPresenter rowPresenter(int zoomFactor) {
        ListRowPresenter presenter = new ListRowPresenter(zoomFactor);
        // Leanback dims unselected rows with a rectangle, which shows around rounded cards.
        presenter.setSelectEffectEnabled(false);
        return presenter;
    }

    public static VerticalGridPresenter verticalGridPresenter() {
        return new VerticalGridPresenter(FocusHighlight.ZOOM_FACTOR_XSMALL, false);
    }
}
