package com.halil.ozel.movieparadise.ui.detail;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.leanback.widget.DetailsOverviewLogoPresenter;
import androidx.leanback.widget.FullWidthDetailsOverviewRowPresenter;
import androidx.leanback.widget.HorizontalGridView;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.RowPresenter;
import androidx.recyclerview.widget.RecyclerView;

import com.halil.ozel.movieparadise.R;

/**
 * Details header drawn straight on the backdrop: poster, description, then the action buttons.
 * Positions live in {@code details_overview_row.xml}, so the state-driven Leanback layout is off.
 */
public class CustomDetailPresenter extends FullWidthDetailsOverviewRowPresenter {

    public CustomDetailPresenter(Presenter detailsPresenter) {
        super(detailsPresenter, new PosterPresenter());
        setSelectEffectEnabled(false);
    }

    @Override
    protected int getLayoutResourceId() {
        return R.layout.details_overview_row;
    }

    @Override
    protected RowPresenter.ViewHolder createRowViewHolder(ViewGroup parent) {
        ViewHolder holder = (ViewHolder) super.createRowViewHolder(parent);
        HorizontalGridView actions = (HorizontalGridView) holder.getActionsRow();
        // Actions arrive after the network calls. Until then the row itself holds the focus,
        // which has to move on to the first button or the buttons cannot be reached.
        actions.addOnChildAttachStateChangeListener(
                new RecyclerView.OnChildAttachStateChangeListener() {
                    @Override
                    public void onChildViewAttachedToWindow(@NonNull View view) {
                        if (holder.view.isFocused()) {
                            actions.post(actions::requestFocus);
                        }
                    }

                    @Override
                    public void onChildViewDetachedFromWindow(@NonNull View view) {
                        // no-op
                    }
                });
        return holder;
    }

    @Override
    protected void onLayoutLogo(ViewHolder viewHolder, int oldState, boolean logoChanged) {
        // Fixed position, see the class comment.
    }

    @Override
    protected void onLayoutOverviewFrame(ViewHolder viewHolder, int oldState, boolean logoChanged) {
        // Fixed position, see the class comment.
    }

    private static final class PosterPresenter extends DetailsOverviewLogoPresenter {

        @NonNull
        @Override
        public View onCreateView(@NonNull ViewGroup parent) {
            View poster = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.details_poster, parent, false);
            poster.setClipToOutline(true);
            return poster;
        }
    }
}
