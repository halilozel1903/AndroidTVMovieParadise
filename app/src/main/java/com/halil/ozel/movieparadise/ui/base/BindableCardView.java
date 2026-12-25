package com.halil.ozel.movieparadise.ui.base;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.LayoutRes;
import androidx.core.content.ContextCompat;

import com.halil.ozel.movieparadise.R;

public abstract class BindableCardView<T> extends FrameLayout {

    public BindableCardView(Context context) {
        super(context);
        initLayout();
    }

    public BindableCardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        initLayout();
    }

    public BindableCardView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initLayout();
    }

    private void initLayout() {
        setFocusable(true);
        setFocusableInTouchMode(true);
        TvFocusHelper.disableDefaultFocusHighlight(this);
        setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        setBackgroundColor(Color.TRANSPARENT);
        LayoutInflater inflater = LayoutInflater.from(getContext());
        inflater.inflate(getLayoutResource(), this);
        setForeground(ContextCompat.getDrawable(getContext(), R.drawable.card_focus_border));
    }

    protected abstract void bind(T data);

    protected abstract @LayoutRes
    int getLayoutResource();
}
