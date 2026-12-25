package com.halil.ozel.movieparadise.ui.detail;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.os.BundleCompat;
import androidx.leanback.app.DetailsSupportFragment;
import androidx.leanback.widget.ArrayObjectAdapter;
import androidx.leanback.widget.ClassPresenterSelector;
import androidx.leanback.widget.DetailsOverviewRow;
import androidx.leanback.widget.FullWidthDetailsOverviewSharedElementHelper;
import androidx.leanback.widget.HeaderItem;
import androidx.leanback.widget.ListRow;
import androidx.leanback.widget.OnItemViewClickedListener;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowPresenter;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.halil.ozel.movieparadise.App;
import com.halil.ozel.movieparadise.R;
import com.halil.ozel.movieparadise.data.api.ImageUrls;
import com.halil.ozel.movieparadise.data.api.OverviewFallback;
import com.halil.ozel.movieparadise.data.api.TheMovieDbAPI;
import com.halil.ozel.movieparadise.data.models.CastMember;
import com.halil.ozel.movieparadise.data.models.Movie;
import com.halil.ozel.movieparadise.data.models.MovieCreditsResponse;
import com.halil.ozel.movieparadise.data.models.Person;
import com.halil.ozel.movieparadise.data.models.PersonImagesResponse;
import com.halil.ozel.movieparadise.data.models.TvCreditsResponse;
import com.halil.ozel.movieparadise.data.models.TvShow;
import com.halil.ozel.movieparadise.ui.base.TvRows;
import com.halil.ozel.movieparadise.ui.common.MediaNavigator;
import com.halil.ozel.movieparadise.ui.movie.MoviePresenter;
import com.halil.ozel.movieparadise.ui.tv.TvShowPresenter;

import javax.inject.Inject;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class PersonDetailFragment extends DetailsSupportFragment implements OnItemViewClickedListener {

    private static final String TAG = "PersonDetailFragment";

    @Inject
    TheMovieDbAPI theMovieDbAPI;

    private CastMember castMember;
    private ArrayObjectAdapter adapter;
    private final DetailActions actions = new DetailActions();
    private DetailsOverviewRow detailsRow;
    private ListRow movieRow;
    private ListRow tvRow;
    private final ArrayObjectAdapter movieAdapter = new ArrayObjectAdapter(new MoviePresenter());
    private final ArrayObjectAdapter tvAdapter = new ArrayObjectAdapter(new TvShowPresenter());
    private final CompositeDisposable disposables = new CompositeDisposable();

    private final CustomTarget<Drawable> mGlideTarget = new CustomTarget<Drawable>() {
        @Override
        public void onResourceReady(@NonNull Drawable resource,
                                    @Nullable Transition<? super Drawable> transition) {
            detailsRow.setImageDrawable(resource);
        }

        @Override
        public void onLoadFailed(@Nullable Drawable errorDrawable) {
            detailsRow.setImageDrawable(errorDrawable);
        }

        @Override
        public void onLoadCleared(@Nullable Drawable placeholder) {
            // no-op
        }
    };

    public static PersonDetailFragment newInstance(CastMember cast) {
        Bundle args = new Bundle();
        if (cast != null) {
            args.putParcelable(CastMember.class.getSimpleName(), cast);
        }
        PersonDetailFragment fragment = new PersonDetailFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        App.instance().appComponent().inject(this);

        Bundle args = getArguments();
        if (args != null) {
            castMember = BundleCompat.getParcelable(args, CastMember.class.getSimpleName(), CastMember.class);
        }

        if (castMember == null) {
            Log.w(TAG, "No CastMember passed to PersonDetailFragment");
            return;
        }

        setupAdapter();
        setupDetailsRow();
        movieRow = new ListRow(new HeaderItem(1, getString(R.string.movies_label)), movieAdapter);
        tvRow = new ListRow(new HeaderItem(2, getString(R.string.series_label)), tvAdapter);
        setOnItemViewClickedListener(this);
        loadAll();
    }

    private void loadAll() {
        fetchPersonDetails();
        fetchPersonImages();
        fetchMovieCredits();
        fetchTvCredits();
    }

    private void setupAdapter() {
        CustomDetailPresenter presenter =
                new CustomDetailPresenter(new PersonDetailDescriptionPresenter());
        presenter.setOnActionClickedListener(action -> {
            if (action.getId() == DetailActions.RETRY) {
                actions.setRetryVisible(requireContext(), false);
                loadAll();
            }
        });

        FullWidthDetailsOverviewSharedElementHelper helper = new FullWidthDetailsOverviewSharedElementHelper();
        helper.setSharedElementEnterTransition(getActivity(), DetailFragment.TRANSITION_NAME);
        presenter.setListener(helper);
        presenter.setParticipatingEntranceTransition(false);

        ClassPresenterSelector selector = new ClassPresenterSelector();
        selector.addClassPresenter(DetailsOverviewRow.class, presenter);
        selector.addClassPresenter(ListRow.class, TvRows.listRowPresenter());
        adapter = new ArrayObjectAdapter(selector);
        setAdapter(adapter);
    }

    private void setupDetailsRow() {
        detailsRow = new DetailsOverviewRow(new Person(castMember.getName()));
        detailsRow.setActionsAdapter(actions.getAdapter());
        adapter.add(detailsRow);
        loadPortraitImage(castMember.getProfilePath());
    }

    private void fetchPersonDetails() {
        disposables.add(OverviewFallback.person(theMovieDbAPI, String.valueOf(castMember.getId()))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(detailsRow::setItem, e -> onLoadError("fetchPersonDetails", e)));
    }

    private void fetchMovieCredits() {
        disposables.add(theMovieDbAPI.getPersonMovieCredits(String.valueOf(castMember.getId()))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(this::bindMovieCredits, e -> onLoadError("fetchMovieCredits", e)));
    }

    private void onLoadError(String source, Throwable error) {
        Log.e(TAG, source + " error", error);
        actions.setRetryVisible(requireContext(), true);
    }

    private void bindMovieCredits(MovieCreditsResponse response) {
        movieAdapter.clear();
        if (response != null) {
            movieAdapter.addAll(0, PersonCredits.bestKnownFirst(response.getCast(),
                    Movie::getId, Movie::getPosterPath, Movie::getVoteCount));
        }
        updateCreditRow(movieRow, movieAdapter);
    }

    private void fetchTvCredits() {
        disposables.add(theMovieDbAPI.getPersonTvCredits(String.valueOf(castMember.getId()))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(this::bindTvCredits, e -> onLoadError("fetchTvCredits", e)));
    }

    private void bindTvCredits(TvCreditsResponse response) {
        tvAdapter.clear();
        if (response != null) {
            tvAdapter.addAll(0, PersonCredits.bestKnownFirst(response.getCast(),
                    TvShow::getId, TvShow::getPosterPath, TvShow::getVoteCount));
        }
        updateCreditRow(tvRow, tvAdapter);
    }

    private void updateCreditRow(ListRow row, ArrayObjectAdapter rowAdapter) {
        if (row == null || rowAdapter.size() == 0) {
            removeCreditRow(row);
            return;
        }
        if (adapter.indexOf(row) < 0) {
            // Movies go right below the header, whichever request finishes first.
            adapter.add(row == movieRow ? 1 : adapter.size(), row);
        }
    }

    private void removeCreditRow(ListRow row) {
        if (row != null) {
            int index = adapter.indexOf(row);
            if (index >= 0) {
                adapter.remove(row);
            }
        }
    }

    private void fetchPersonImages() {
        disposables.add(theMovieDbAPI.getPersonImages(String.valueOf(castMember.getId()))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(this::applyPersonImages, e -> {
                    Log.e(TAG, "fetchPersonImages error", e);
                    applyPersonImages(null);
                }));
    }

    private void applyPersonImages(PersonImagesResponse response) {
        String portraitPath = PersonImageHelper.pickPortraitPath(response, castMember.getProfilePath());
        if (portraitPath != null) {
            loadPortraitImage(portraitPath);
        }
        String backdropPath = PersonImageHelper.pickBackdropPath(response, portraitPath);
        if (getActivity() instanceof PersonBackgroundHost) {
            ((PersonBackgroundHost) getActivity()).updatePersonBackground(backdropPath);
        }
    }

    private void loadPortraitImage(String profilePath) {
        Glide.with(requireActivity())
                .load(ImageUrls.profile(profilePath))
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .error(R.drawable.poster_placeholder)
                .into(mGlideTarget);
    }

    @Override
    public void onItemClicked(Presenter.ViewHolder itemVH, Object item,
                              RowPresenter.ViewHolder rowVH, Row row) {
        MediaNavigator.open(requireActivity(), itemVH, item);
    }

    @Override
    public void onDestroy() {
        disposables.clear();
        super.onDestroy();
    }
}
