package com.halil.ozel.movieparadise.ui.detail;

import android.content.Context;

import androidx.core.content.ContextCompat;
import androidx.leanback.widget.Action;
import androidx.leanback.widget.ObjectAdapter;
import androidx.leanback.widget.SparseArrayObjectAdapter;

import com.halil.ozel.movieparadise.R;

/**
 * Buttons of a detail screen. A single adapter is updated in place, so a button that appears late
 * does not take the focus away from one that is already there.
 */
public final class DetailActions {

    public static final int TRAILER = 0;
    public static final int RETRY = 1;

    private final SparseArrayObjectAdapter adapter = new SparseArrayObjectAdapter();

    public ObjectAdapter getAdapter() {
        return adapter;
    }

    public void setTrailerVisible(Context context, boolean visible) {
        toggle(TRAILER, visible, new Action(TRAILER, context.getString(R.string.watch_trailer),
                null, ContextCompat.getDrawable(context, R.drawable.ic_play)));
    }

    public void setRetryVisible(Context context, boolean visible) {
        toggle(RETRY, visible, new Action(RETRY, context.getString(R.string.retry_action)));
    }

    private void toggle(int id, boolean visible, Action action) {
        boolean shown = adapter.lookup(id) != null;
        if (visible && !shown) {
            adapter.set(id, action);
        } else if (!visible && shown) {
            adapter.clear(id);
        }
    }
}
