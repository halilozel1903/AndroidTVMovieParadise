[![English](https://img.shields.io/badge/-English-blue)](README.md)
[![Русский](https://img.shields.io/badge/-Русский-lightgrey)](README_RU.md)

# Paradise

Android TV-приложение на базе Leanback для просмотра фильмов и сериалов. Работает на API [The Movie Database (TMDB)](https://www.themoviedb.org/).

[![Android CI](https://github.com/halilozel1903/AndroidTVMovieParadise/actions/workflows/android.yml/badge.svg)](https://github.com/halilozel1903/AndroidTVMovieParadise/actions/workflows/android.yml)
[![Platform](https://img.shields.io/badge/platform-Android%20TV-3DDC84?logo=android&logoColor=white)](https://developer.android.com/tv)
[![Min SDK](https://img.shields.io/badge/minSdk-24-blue)](app/build.gradle)
[![Target SDK](https://img.shields.io/badge/targetSdk-36-blue)](app/build.gradle)
[![License: MIT](https://img.shields.io/badge/license-MIT-green)](LICENSE)

![Paradise TV banner](./screenshots/paradise_banner.png)

## Содержание

- [Обзор](#обзор)
- [Возможности](#возможности)
- [Скриншоты](#скриншоты)
- [Технологический стек](#технологический-стек)
- [Архитектура](#архитектура)
- [Быстрый старт](#быстрый-старт)
- [Разработка](#разработка)
- [Эндпоинты TMDB](#эндпоинты-tmdb)
- [Ресурсы](#ресурсы)
- [Лицензия](#лицензия)

## Обзор

Paradise — каталог для Android TV, Google TV и Android-приставок, удобный для управления с пульта. Он сочетает паттерны AndroidX Leanback (просмотр и детали) с метаданными TMDB: постеры, актёры, жанры, сервисы просмотра и трейлеры.

Всё рассчитано на интерфейс «с расстояния 3 метров» (10-foot UI): навигация D-pad, прокрутка по фокусу, переходы постеров с общими элементами, скелетон-заглушки при загрузке и карточки ошибок с повтором.

Дополнительное чтение: [Как разработать приложение для Android TV](https://halilozel1903.medium.com/how-to-develop-android-tv-app-5e251f3aa56b).

## Возможности

| Раздел | Описание |
|------|---------|
| Главная | Восемь строк с постраничной загрузкой (четыре с фильмами, четыре с сериалами), бесконечная горизонтальная прокрутка и фон, меняющийся вслед за выбранным названием |
| Фильмы | Сейчас в кино, Топ рейтинга, Популярные, Скоро выйдут |
| Сериалы | В эфире, Сегодня в эфире, Популярные, Топ рейтинга |
| Поиск | Поиск фильмов с задержкой ввода (debounce) на основе `SearchSupportFragment` |
| Детали | Описание, рейтинг, продолжительность, режиссёр, кнопка трейлера, жанры, сервисы просмотра, актёры и рекомендации |
| Жанры | Фокусируемые чипы жанров, открывающие постраничную сетку фильмов |
| Персоны | Биография, портрет и фоновые изображения, фильмография (фильмы и сериалы) |
| Трейлеры | Встраиваемый YouTube в WebView с переходом в приложение YouTube, если встраивание не работает |
| Состояния | Скелетон-карточки при загрузке, пустые состояния и карточки повтора при сетевых ошибках |
| Фокус | Подсветка фокуса Leanback (увеличение 1,05× и свечение) на карточках, селекторы только с контуром на чипах |
| Локализация | По умолчанию английский, включены турецкий (`values-tr`) и русский (`values-ru-rRU`) |

## Скриншоты

### Главная

| Сейчас в кино (в фокусе) | Топ рейтинга |
|---|---|
|  |  |

| Популярные | Скоро выйдут |
|---|---|
|  |  |

### Детали

| Описание | Метаданные и теги |
|---|---|
|  |  |

| Актёры | Рекомендации |
|---|---|
|  |  |

### Поиск

| Ввод | Результаты | Детали результата |
|---|---|---|
|  |  |  |

Скриншоты сделаны на эмуляторе скриптом [`scripts/capture_screenshots.sh`](scripts/capture_screenshots.sh).

## Технологический стек

| Слой | Библиотеки |
|-------|-----------|
| UI (интерфейс) | AndroidX Leanback, AppCompat, CardView, Palette, Core SplashScreen |
| Сеть | Retrofit 3, OkHttp 5, Gson |
| Асинхронность | RxJava 3, RxAndroid |
| Изображения | Glide 5 |
| Внедрение зависимостей | Dagger 2 |
| Воспроизведение | WebView (встроенный YouTube) с запасным вариантом через внешний intent YouTube |
| Сборка | Gradle 9.9, Android Gradle Plugin 9.5, каталог версий (`gradle/libs.versions.toml`) |
| Язык | Java 17 |

Все зависимости загружаются из Google Maven или Maven Central.

## Архитектура

```
Activities            MainActivity · SearchActivity · MediaDetailActivity
                      PersonDetailActivity · GenreMoviesActivity · PlayerActivity
                                          │
Leanback fragments    MainFragment · SearchFragment · DetailFragment
                      TvDetailFragment · PersonDetailFragment · GenreMoviesFragment
                                          │
            ┌─────────────────────────────┼─────────────────────────────┐
     MVP presenters                 Row / card presenters          TheMovieDbAPI
  (Main, Search, Genre)          (Leanback Presenter classes)   (Retrofit + RxJava)
```

- **MVP** для сценариев просмотра, поиска и жанров (`MainContract`, `SearchContract`, `GenreMoviesContract`).
- **Presenters Leanback** отображают строки, карточки и чипы; `RowLoadingHelper` подставляет элементы-скелетоны, пустые состояния и ошибки.
- **Dagger** строит единый граф на всё приложение (`ApplicationComponent`), предоставляющий HTTP-клиент, API и презентеры.
- **Disposables RxJava** освобождаются, когда представление уничтожается (`BaseRxPresenter`, `onDestroy` фрагмента).
- **`ApiKeyInterceptor`** добавляет ключ TMDB к каждому запросу, поэтому методам API не нужно с ним работать.

### Структура пакетов

```
com.halil.ozel.movieparadise
├── dagger/          Компонент приложения и модули
├── data/
│   ├── api/         Сервис Retrofit и перехватчик API-ключа
│   └── models/      Модели ответов TMDB
└── ui/
    ├── base/        Базовая activity, помощники фокуса, утилиты Glide и Palette
    ├── common/      Карточки загрузки, пустого состояния и ошибки
    ├── main/        Строки главной и пагинация
    ├── search/      Поиск фильмов
    ├── detail/      Детали фильма, актёры, строки тегов, детали персоны, поиск трейлера
    ├── tv/          Детали сериала
    ├── genre/       Сетка с фильтром по жанру
    ├── movie/       Презентер карточки фильма
    └── player/      Плеер трейлеров
```

### Обработка фокуса

Поведение фокуса следует [рекомендациям Google TV по фокусу](https://developer.android.com/design/ui/tv/guides/styles/focus-system):

- Карточки постеров используют `FocusHighlight.ZOOM_FACTOR_SMALL` из Leanback с нейтральным белым свечением.
- Чипы жанров и сервисов находятся в `TagListRow` и используют селекторы-drawable только с контуром, что исключает мерцание при увеличении мелких элементов.
- На главном экране первое нажатие «Назад» возвращает к заголовкам строк; второе в течение двух секунд закрывает приложение.

## Быстрый старт

### Требования

- Актуальная версия Android Studio с поддержкой Android Gradle Plugin 9.5
- JDK 17 или новее
- Android SDK Platform 37 (приложение компилируется с 37 и нацелено на 36)
- Опционально: собственный ключ TMDB API (авторизация v3) в [настройках аккаунта TMDB](https://www.themoviedb.org/settings/api)

### 1. Клонирование

```bash
git clone https://github.com/halilozel1903/AndroidTVMovieParadise.git
cd AndroidTVMovieParadise
```

### 2. Свой ключ TMDB API (опционально)

Общий демонстрационный ключ встроен в [`app/build.gradle`](app/build.gradle), поэтому приложение работает сразу после клонирования. Он ограничен по числу запросов и используется всеми, кто собирает проект, поэтому для чего-либо кроме пробного запуска используйте свой ключ. Добавьте его в `local.properties` в корне проекта (файл исключён из git; см. [`local.properties.example`](local.properties.example)):

```properties
TMDB_API_KEY=your_tmdb_v3_api_key
```

Также можно передать его как свойство Gradle (`-PTMDB_API_KEY=...`) или как переменную окружения `TMDB_API_KEY`. Любой из этих способов переопределяет встроенный ключ при сборке.

### 3. Сборка и запуск

```bash
./gradlew assembleDebug
```

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Запускайте на эмуляторе или устройстве Android TV; приложение отображается только в лаунчере Leanback.

## Разработка

| Задача | Команда |
|------|---------|
| Отладочная сборка | `./gradlew assembleDebug` |
| Модульные тесты | `./gradlew testDebugUnitTest` |
| Lint | `./gradlew lintDebug` |
| Релизная сборка (R8 + сжатие ресурсов) | `./gradlew assembleRelease` |

Релизная сборка минифицирована и не подписана; перед распространением добавьте собственный `signingConfig`.

GitHub Actions запускает отладочную сборку, модульные тесты и lint при каждом push и pull request ([workflow](.github/workflows/android.yml)). Необязательный секрет репозитория `TMDB_API_KEY` переопределяет встроенный ключ в CI-сборках.

### Информация о проекте

| | |
|---|---|
| Application ID | `com.halil.ozel.movieparadise` |
| Версия | 1.6 (versionCode 6) |
| Min SDK | 24 (Android 7.0) |
| Target SDK | 36 |
| Compile SDK | 37 |

## Эндпоинты TMDB

| Эндпоинт | Назначение |
|----------|----------|
| `/movie/{list}` | Строки главной: сейчас в кино, топ рейтинга, популярные, скоро выйдут |
| `/tv/{list}` | Строки главной: в эфире, сегодня в эфире, популярные, топ рейтинга |
| `/movie/{id}`, `/tv/{id}` | Детали, актёрский состав, видео, рекомендации, похожие названия, сервисы просмотра |
| `/search/movie` | Поиск |
| `/discover/movie` | Сетка жанров |
| `/person/{id}` | Биография, изображения, фильмы и сериалы персоны |

Справочник API: <https://developer.themoviedb.org/docs>

Этот продукт использует API TMDB, но не одобрен и не сертифицирован TMDB.

## Ресурсы

- [Как разработать приложение для Android TV](https://halilozel1903.medium.com/how-to-develop-android-tv-app-5e251f3aa56b)
- [Руководство разработчика Android TV](https://developer.android.com/tv/)
- [Справочник по библиотеке Leanback](https://developer.android.com/reference/androidx/leanback/package-summary)
- [Создание приложения для Android TV](https://medium.com/@Marcus_fNk/building-an-android-tv-app-part-1-7f59b3747446)

## Поддержка

Если проект вам помог, можете [угостить автора кофе](https://www.buymeacoffee.com/halilozel1903).

## Лицензия

Распространяется по [лицензии MIT](LICENSE). Copyright (c) 2023 Halil OZEL.
