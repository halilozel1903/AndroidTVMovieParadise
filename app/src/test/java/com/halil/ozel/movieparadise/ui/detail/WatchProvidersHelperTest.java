package com.halil.ozel.movieparadise.ui.detail;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import com.halil.ozel.movieparadise.data.models.WatchProvider;
import com.halil.ozel.movieparadise.data.models.WatchProvidersResponse;

import org.junit.After;
import org.junit.Test;

import java.util.List;
import java.util.Locale;

public class WatchProvidersHelperTest {

    private final Locale previousLocale = Locale.getDefault();

    @After
    public void tearDown() {
        Locale.setDefault(previousLocale);
    }

    private static String country(String code, String provider) {
        return "\"" + code + "\":{\"flatrate\":[{\"provider_id\":1,\"logo_path\":\"/l.png\","
                + "\"provider_name\":\"" + provider + "\"}]}";
    }

    private static List<WatchProvider> pick(String locale, String... countries) {
        Locale.setDefault(Locale.forLanguageTag(locale));
        return WatchProvidersHelper.pickProviders(new Gson().fromJson(
                "{\"id\":1,\"results\":{" + String.join(",", countries) + "}}",
                WatchProvidersResponse.class));
    }

    @Test
    public void prefersTheCountryOfTheDevice() {
        List<WatchProvider> providers = pick("de-DE",
                country("TR", "Turkey"), country("US", "America"), country("DE", "Germany"));

        assertEquals("Germany", providers.get(0).getProviderName());
    }

    @Test
    public void fallsBackWhenTheCountryHasNoProviders() {
        List<WatchProvider> providers = pick("de-DE",
                country("US", "America"), country("TR", "Turkey"), "\"DE\":{}");

        assertEquals("Turkey", providers.get(0).getProviderName());
    }

    @Test
    public void returnsNothingWithoutData() {
        assertTrue(WatchProvidersHelper.pickProviders(null).isEmpty());
        assertTrue(pick("tr-TR").isEmpty());
    }
}
