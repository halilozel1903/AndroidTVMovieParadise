package com.halil.ozel.movieparadise.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.google.gson.Gson;
import com.halil.ozel.movieparadise.FakeImages;
import com.halil.ozel.movieparadise.FakeTmdbApp;
import com.halil.ozel.movieparadise.R;
import com.halil.ozel.movieparadise.data.models.CastMember;
import com.halil.ozel.movieparadise.data.models.Genre;
import com.halil.ozel.movieparadise.data.models.Movie;
import com.halil.ozel.movieparadise.data.models.TvShow;
import com.halil.ozel.movieparadise.ui.detail.MediaDetailActivity;
import com.halil.ozel.movieparadise.ui.detail.PersonDetailActivity;
import com.halil.ozel.movieparadise.ui.genre.GenreMoviesActivity;
import com.halil.ozel.movieparadise.ui.main.MainActivity;
import com.halil.ozel.movieparadise.ui.search.SearchActivity;
import com.halil.ozel.movieparadise.ui.search.SearchFragment;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.Schedulers;

/** Opens every screen with canned TMDB data and checks what the viewer gets to see. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 34, application = FakeTmdbApp.class,
        qualifiers = "en-rUS-w960dp-h540dp-land-television-xhdpi")
public class ScreensTest {

    private static final String MOVIE = "{\"id\":\"1\",\"title\":\"Inception\",\"vote_average\":8.4,"
            + "\"release_date\":\"2010-07-16\",\"poster_path\":\"/p1.jpg\",\"backdrop_path\":\"/b1.jpg\","
            + "\"overview\":\"A thief who steals corporate secrets.\"}";
    private static final String SHOW = "{\"id\":\"2\",\"name\":\"Dark\",\"vote_average\":8.7,"
            + "\"first_air_date\":\"2017-12-01\",\"poster_path\":\"/p2.jpg\",\"backdrop_path\":\"/b2.jpg\","
            + "\"overview\":\"A family saga with a supernatural twist.\"}";

    private FakeTmdbApp app;

    @Before
    public void setUp() {
        RxJavaPlugins.setIoSchedulerHandler(scheduler -> Schedulers.trampoline());
        app = (FakeTmdbApp) RuntimeEnvironment.getApplication();
        FakeImages.install(app, url -> {
            throw new IllegalStateException("No image server in tests");
        });
    }

    @After
    public void tearDown() {
        RxJavaPlugins.reset();
    }

    @Test
    public void homeShowsTheFocusedTitleInTheHero() {
        app.responses.put("movie/now_playing", page(MOVIE));
        app.responses.put("tv/popular", page(SHOW));

        Activity activity = open(MainActivity.class, null);

        assertEquals("Inception", text(activity, R.id.hero_title));
        assertEquals("★ 8.4   •   2010   •   Movie", text(activity, R.id.hero_meta));
    }

    @Test
    public void movieDetailShowsLocalizedFacts() {
        app.responses.put("movie/1", MOVIE.replace("}", ",\"runtime\":148}"));
        app.responses.put("movie/1/credits", "{\"cast\":[{\"id\":5,\"name\":\"Leo\"}],\"crew\":["
                + "{\"job\":\"Director\",\"name\":\"Lana\"},{\"job\":\"Director\",\"name\":\"Lilly\"}]}");

        Activity activity = open(MediaDetailActivity.class,
                MediaDetailActivity.newMovieIntent(app, parse(MOVIE, Movie.class)));

        assertEquals("Inception", text(activity, R.id.movie_title));
        assertEquals("★ 8.4   •   2010   •   2h 28m", text(activity, R.id.meta));
        assertEquals("Director: Lana, Lilly", text(activity, R.id.director_tv));
        assertNotNull(findText(activity, "Leo"));
    }

    @Test
    public void trailerButtonTakesTheFocusWhenItArrives() {
        app.responses.put("movie/1/videos",
                "{\"results\":[{\"key\":\"k\",\"site\":\"YouTube\",\"type\":\"Trailer\",\"name\":\"T\"}]}");

        Activity activity = open(MediaDetailActivity.class,
                MediaDetailActivity.newMovieIntent(app, parse(MOVIE, Movie.class)));

        View button = findText(activity, "Watch trailer");
        assertNotNull(button);
        assertTrue(button.isFocused());
    }

    @Test
    public void failedDetailsOfferRetryAndRecover() {
        app.failures.add("tv/2");
        Activity activity = open(MediaDetailActivity.class,
                MediaDetailActivity.newTvIntent(app, parse(SHOW, TvShow.class)));
        View retry = findText(activity, "Try Again");
        assertNotNull(retry);

        app.failures.clear();
        app.responses.put("tv/2", SHOW.replace("}",
                ",\"number_of_seasons\":3,\"number_of_episodes\":26}"));
        retry.performClick();
        settle();

        assertEquals("★ 8.7   •   2017   •   3 seasons   •   26 episodes", text(activity, R.id.meta));
        assertNull(findText(activity, "Try Again"));
    }

    @Test
    public void tvGenreChipOpensTheTvGrid() {
        app.responses.put("tv/2", SHOW.replace("}", ",\"genres\":[{\"id\":18,\"name\":\"Drama\"}]}"));
        app.responses.put("discover/tv", page(SHOW));
        Activity activity = open(MediaDetailActivity.class,
                MediaDetailActivity.newTvIntent(app, parse(SHOW, TvShow.class)));

        findText(activity, "Drama").performClick();
        Intent next = shadowOf(activity).getNextStartedActivity();
        assertEquals(GenreMoviesActivity.class.getName(), next.getComponent().getClassName());

        assertNotNull(findText(open(GenreMoviesActivity.class, next), "Dark"));
    }

    @Test
    public void movieGenreGridListsMovies() {
        app.responses.put("discover/movie", page(MOVIE));
        Genre genre = parse("{\"id\":28,\"name\":\"Action\"}", Genre.class);

        Activity activity = open(GenreMoviesActivity.class,
                GenreMoviesActivity.newIntent(app, genre, false));

        assertNotNull(findText(activity, "Action · Movies"));
        assertNotNull(findText(activity, "Inception"));
    }

    @Test
    public void searchFindsMoviesAndSeries() {
        app.responses.put("search/movie", page(MOVIE));
        app.responses.put("search/tv", page(SHOW));
        SearchActivity activity = (SearchActivity) open(SearchActivity.class, null);
        SearchFragment fragment = (SearchFragment) activity.getSupportFragmentManager()
                .findFragmentById(R.id.tv_frame_content);

        fragment.setSearchQuery("dar", false);
        settle();

        assertNotNull(findText(activity, "Inception"));
        assertNotNull(findText(activity, "Dark"));
    }

    @Test
    public void personShowsBiographyAndFilmography() {
        app.responses.put("person/5", "{\"id\":5,\"name\":\"Leo\",\"birthday\":\"1974-11-11\","
                + "\"place_of_birth\":\"Los Angeles\",\"biography\":\"An actor.\"}");
        app.responses.put("person/5/movie_credits", "{\"cast\":[" + MOVIE + "," + MOVIE + "]}");
        Intent intent = new Intent(app, PersonDetailActivity.class).putExtra(
                "CastMember", parse("{\"id\":5,\"name\":\"Leo\"}", CastMember.class));

        Activity activity = open(PersonDetailActivity.class, intent);

        assertEquals("November 11, 1974 • Los Angeles", text(activity, R.id.person_birth));
        assertEquals("An actor.", text(activity, R.id.person_bio));
        assertNotNull(findText(activity, "Inception"));
    }

    private static String page(String item) {
        return "{\"page\":1,\"total_pages\":1,\"results\":[" + item + "]}";
    }

    private static <T> T parse(String json, Class<T> type) {
        return new Gson().fromJson(json, type);
    }

    private <T extends Activity> Activity open(Class<T> type, Intent intent) {
        Context context = app;
        Activity activity = Robolectric.buildActivity(type,
                intent == null ? new Intent(context, type) : intent).setup().get();
        settle();
        return activity;
    }

    /** Runs animations, delayed loads and the layout passes they trigger. */
    private static void settle() {
        for (int i = 0; i < 20; i++) {
            shadowOf(Looper.getMainLooper()).idleFor(100, TimeUnit.MILLISECONDS);
        }
    }

    private static String text(Activity activity, int id) {
        return ((TextView) activity.findViewById(id)).getText().toString();
    }

    private static View findText(Activity activity, String text) {
        return find(activity.getWindow().getDecorView(),
                view -> view instanceof TextView && text.contentEquals(((TextView) view).getText()));
    }

    private static View find(View view, Predicate<View> predicate) {
        if (predicate.test(view)) {
            return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View match = find(group.getChildAt(i), predicate);
                if (match != null) {
                    return match;
                }
            }
        }
        return null;
    }
}
