<div align="center">

<img src="./screenshots/cover.png" alt="Paradise, a movie and series catalogue for Android TV" width="100%">

# Paradise

**Discover movies and series on the big screen.**<br>
An open-source Android TV app built with AndroidX Leanback and the [TMDB](https://www.themoviedb.org/) API.

[![Android CI](https://github.com/halilozel1903/AndroidTVMovieParadise/actions/workflows/android.yml/badge.svg)](https://github.com/halilozel1903/AndroidTVMovieParadise/actions/workflows/android.yml)
[![Platform](https://img.shields.io/badge/platform-Android%20TV-3DDC84?logo=android&logoColor=white)](https://developer.android.com/tv)
[![Min SDK](https://img.shields.io/badge/minSdk-24-blue)](app/build.gradle)
[![License: MIT](https://img.shields.io/badge/license-MIT-green)](LICENSE)
[![Stars](https://img.shields.io/github/stars/halilozel1903/AndroidTVMovieParadise?style=flat&logo=github)](https://github.com/halilozel1903/AndroidTVMovieParadise/stargazers)

[Features](#features) · [Screenshots](#screenshots) · [Quick start](#quick-start) · [Architecture](#architecture) · [Contributing](#contributing)

</div>

## Features

- 🎬 **Cinematic home.** Eight endless rows of movies and series, with the title, rating and story of the focused one on a full-screen backdrop.
- 🔎 **One search for everything.** Movies and series side by side, by keyboard or by voice.
- 🎭 **Rich details.** Trailer, genres, where to watch in your country, cast and recommendations.
- 🧭 **Browse deeper.** Open any genre as a grid, or any actor with their best-known titles.
- 🌍 **Speaks your language.** Titles and stories follow the device language, with English as a fallback. The interface is in English and Turkish.
- 📺 **Made for the remote.** Clear focus, predictable Back behaviour, loading placeholders, and a retry button when the network fails.

## Screenshots

<div align="center">

<img src="./screenshots/home.png" alt="Home: the focused movie with its story above the rows" width="100%">

| Navigation | Details |
|:---:|:---:|
| <img src="./screenshots/navigation.png" alt="Home with the navigation open"> | <img src="./screenshots/detail.png" alt="Movie details with the trailer button"> |
| **Cast and recommendations** | **Genre grid** |
| <img src="./screenshots/detail_cast.png" alt="Cast row of a movie"> | <img src="./screenshots/genre.png" alt="Grid of movies in one genre"> |
| **Person** | **Search** |
| <img src="./screenshots/person.png" alt="Actor page with biography and movies"> | <img src="./screenshots/search.png" alt="Search results with movies and series"> |

</div>

## Quick start

You need JDK 17 or newer, Android SDK Platform 37, and an Android TV device or emulator. No API key is required to try the app.

```bash
git clone https://github.com/halilozel1903/AndroidTVMovieParadise.git
cd AndroidTVMovieParadise
./gradlew installDebug
```

Paradise then shows up on the Android TV home screen. In Android Studio, open the folder and press **Run**.

### Use your own TMDB key

The bundled demo key is shared by everyone who builds the project and is rate-limited. For anything beyond a first look, [get a free v3 key](https://www.themoviedb.org/settings/api) and add it to `local.properties`, which Git ignores ([example](local.properties.example)):

```properties
TMDB_API_KEY=your_tmdb_v3_api_key
```

A `-PTMDB_API_KEY=...` Gradle property or a `TMDB_API_KEY` environment variable works too.

## Tech stack

| Area | Libraries |
|---|---|
| Interface | AndroidX Leanback, CardView, Core SplashScreen |
| Networking | Retrofit 3, OkHttp 5, Gson |
| Async | RxJava 3 |
| Images | Glide 5 |
| Dependency injection | Dagger 2 |
| Tests | JUnit 4, Robolectric, MockWebServer |
| Build | Java 17, Gradle 9.9, Android Gradle Plugin 9.5, version catalog |

## Architecture

Home, search and genres follow **MVP**: a contract, a presenter that loads data, and a Leanback fragment that shows it. The detail screens load straight from the API and fill their rows as each response arrives.

```mermaid
flowchart LR
    subgraph UI
        F[Leanback fragments]
        C[Card and row presenters]
    end
    P[MVP presenters]
    subgraph Data
        A[TheMovieDbAPI<br>Retrofit + RxJava]
        I[Interceptors<br>API key, language]
    end
    F --> C
    F <--> P
    P --> A
    F -->|details| A
    A --> I --> T[(TMDB)]
    D[Dagger graph] -.-> F
    D -.-> P
    D -.-> A
```

```
com.halil.ozel.movieparadise
├── dagger/       Application component and modules
├── data/
│   ├── api/      Retrofit service, interceptors, image URLs
│   └── models/   TMDB response models
└── ui/
    ├── base/     Base activity, focus and row helpers, backdrops
    ├── common/   Loading, empty and error cards, shared text and navigation
    ├── main/     Home: navigation, hero and rows
    ├── search/   Movie and series search
    ├── detail/   Movie and person details
    ├── tv/       Series details
    ├── genre/    Genre grid
    ├── movie/    Movie card
    └── player/   Trailer player
```

<details>
<summary><b>TMDB endpoints</b></summary>

| Endpoint | Used for |
|---|---|
| `/movie/{list}`, `/tv/{list}` | Home rows |
| `/movie/{id}`, `/tv/{id}` | Details, credits, videos, recommendations, similar titles, watch providers |
| `/search/movie`, `/search/tv` | Search |
| `/discover/movie`, `/discover/tv` | Genre grid |
| `/person/{id}` | Biography, images, movie and series credits |

See the [TMDB API reference](https://developer.themoviedb.org/docs).

</details>

<details>
<summary><b>Focus and trailers</b></summary>

- Cards zoom to 1.06× and get a white outline, following the [Google TV focus guidelines](https://developer.android.com/design/ui/tv/guides/styles/focus-system). Chips only change their outline and fill, because zooming small items flickers.
- On the home screen, Back returns to the navigation first; a second press within two seconds leaves the app.
- Trailers play in a YouTube embed inside a WebView and move to the YouTube app when the embed fails.

</details>

## Development

| Task | Command |
|---|---|
| Debug build | `./gradlew assembleDebug` |
| Unit and screen tests | `./gradlew testDebugUnitTest` |
| Lint | `./gradlew lintDebug` |
| Release build (R8, unsigned) | `./gradlew assembleRelease` |
| README screenshots | [`scripts/capture_screenshots.sh`](scripts/capture_screenshots.sh) |

[GitHub Actions](.github/workflows/android.yml) runs the debug build, tests and lint on every push and pull request.

## Contributing

Bug reports, ideas and pull requests are welcome. For a larger change, please [open an issue](https://github.com/halilozel1903/AndroidTVMovieParadise/issues) first so we can agree on the direction, and run the tests and lint before you send it.

If Paradise helped you, a ⭐ makes it easier for others to find, and you can [buy me a coffee](https://www.buymeacoffee.com/halilozel1903).

**Learn more:** [How to develop an Android TV app](https://halilozel1903.medium.com/how-to-develop-android-tv-app-5e251f3aa56b) · [Android TV developer guide](https://developer.android.com/tv/) · [Leanback reference](https://developer.android.com/reference/androidx/leanback/package-summary)

## License

[MIT](LICENSE) © 2023 Halil OZEL

This product uses the TMDB API but is not endorsed or certified by TMDB.
