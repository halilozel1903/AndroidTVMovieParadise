package com.halil.ozel.movieparadise.ui.detail;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Application;

import com.google.gson.Gson;
import com.halil.ozel.movieparadise.data.models.WatchProvider;
import com.halil.ozel.movieparadise.data.models.WatchProvidersResponse;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, application = Application.class)
public class WatchProvidersHelperTest {

    private final Locale previousLocale = Locale.getDefault();
    private final TimeZone previousTimeZone = TimeZone.getDefault();

    @After
    public void tearDown() {
        Locale.setDefault(previousLocale);
        TimeZone.setDefault(previousTimeZone);
    }

    private static String country(String code, String provider) {
        return "\"" + code + "\":{\"flatrate\":[{\"provider_id\":1,\"logo_path\":\"/l.png\","
                + "\"provider_name\":\"" + provider + "\"}]}";
    }

    private static List<WatchProvider> pick(String locale, String timeZone, String... countries) {
        TimeZone.setDefault(TimeZone.getTimeZone(timeZone));
        Locale.setDefault(Locale.forLanguageTag(locale));
        return WatchProvidersHelper.pickProviders(new Gson().fromJson(
                "{\"id\":1,\"results\":{" + String.join(",", countries) + "}}",
                WatchProvidersResponse.class));
    }

    @Test
    public void prefersTheCountryOfTheTimeZoneOverTheLanguage() {
        List<WatchProvider> providers = pick("en-US", "Europe/Istanbul",
                country("US", "America"), country("TR", "TV+"));

        assertEquals("TV+", providers.get(0).getProviderName());
    }

    @Test
    public void usesTheLanguageWhenTheTimeZoneHasNoCountry() {
        List<WatchProvider> providers = pick("de-DE", "UTC",
                country("TR", "Turkey"), country("US", "America"), country("DE", "Germany"));

        assertEquals("Germany", providers.get(0).getProviderName());
    }

    @Test
    public void fallsBackWhenTheCountryHasNoProviders() {
        List<WatchProvider> providers = pick("de-DE", "Europe/Berlin",
                country("US", "America"), country("TR", "Turkey"), "\"DE\":{}");

        assertEquals("Turkey", providers.get(0).getProviderName());
    }

    @Test
    public void returnsNothingWithoutData() {
        assertTrue(WatchProvidersHelper.pickProviders(null).isEmpty());
        assertTrue(pick("tr-TR", "Europe/Istanbul").isEmpty());
    }
}
