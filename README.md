# Movies — Приложение для просмотра фильмов

Android-приложение для поиска и просмотра информации о фильмах, мультфильмах и сериалах с использованием публичного API Кинопоиска.

---

## Скриншоты экранов

| Главный экран | Детальный просмотр | Избранное |
|---|---|---|
| Список фильмов с постерами и рейтингом | Постер, описание, трейлеры и рецензии | Сохранённые фильмы |

---

## Возможности

- **Каталог фильмов** — список с постерами, цветным рейтингом (зелёный / оранжевый / красный) и бесконечной прокруткой (пагинация)
- **Поиск** — полнотекстовый поиск по названию с постраничной подгрузкой результатов
- **Фильтрация** — по диапазону рейтинга, году выхода, типу контента (фильм / мультфильм / сериал) и стране производства
- **Детальный экран** — постер, название, год, описание, список трейлеров и рецензий пользователей
- **Трейлеры** — открываются в браузере или YouTube по нажатию
- **Избранное** — добавление/удаление фильмов, хранится локально в SQLite, доступно офлайн
- **Индикация загрузки** — ProgressBar во время сетевых запросов
- **Пустое состояние** — подсказка «Список пуст» когда данных нет

---

## Технологии и библиотеки

| Категория | Библиотека / инструмент | Версия |
|---|---|---|
| Язык | Java | 8 |
| Архитектура | MVVM (Model-View-ViewModel) | — |
| HTTP-клиент | Retrofit 2 + OkHttp 3 | 2.11.0 |
| Реактивность | RxJava 3 + RxAndroid | 3.1.5 / 3.0.2 |
| Изображения | Glide | 4.12.0 |
| Локальная БД | Room (SQLite) | 2.6.1 |
| Реактивные данные | LiveData + SingleLiveEvent | AndroidX |
| Список | RecyclerView + ListAdapter + DiffUtil | AndroidX |
| JSON | Gson | 2.11.0 |
| Сериализация | Parcelable | Android SDK |
| Min SDK | Android 5.0 Lollipop | API 21 |
| Target / Compile SDK | Android 14 | API 34 |

---

## Архитектура (MVVM)

```
┌─────────────────────────────────────┐
│           Activity (View)           │
│  Показывает данные, реагирует на    │
│  действия пользователя              │
└──────────────┬──────────────────────┘
               │ observe LiveData
               ▼
┌─────────────────────────────────────┐
│            ViewModel                │
│  Хранит состояние, управляет        │
│  загрузкой, обрабатывает логику     │
└──────┬───────────────────┬──────────┘
       │ RxJava            │ Room DAO
       ▼                   ▼
┌─────────────┐   ┌─────────────────┐
│  ApiService │   │    MovieDao     │
│  (Retrofit) │   │  (SQLite Room)  │
└──────┬──────┘   └────────┬────────┘
       │                   │
       ▼                   ▼
┌─────────────┐   ┌─────────────────┐
│  Сервер     │   │  Локальная БД   │
│ Кинопоиска  │   │   movie.db      │
└─────────────┘   └─────────────────┘
```

**Activity** — только отображает данные, слушает события пользователя.  
**ViewModel** — выживает при повороте экрана, хранит данные, выполняет бизнес-логику.  
**Model** — классы данных + слой работы с API и базой данных.

---

## Структура пакетов

```
app/src/main/java/ru/netology/movies/
│
├── MainActivity.java               # Главный экран: список фильмов, поиск, фильтр
├── MovieDetailActivity.java        # Детальный просмотр: трейлеры, рецензии, избранное
├── FavouriteMoviesActivity.java    # Экран избранного
│
├── adapter/
│   ├── MoviesAdapter.java          # ListAdapter карточек фильмов (DiffUtil)
│   ├── TrailersAdapter.java        # ListAdapter трейлеров
│   └── ReviewsAdapter.java         # ListAdapter рецензий
│
├── api/
│   ├── ApiFactory.java             # Singleton: Retrofit + OkHttp + API-ключ в заголовке
│   └── ApiService.java             # Интерфейс HTTP-запросов (loadMovies, searchMovies, ...)
│
├── dao/
│   ├── MovieDatabase.java          # Singleton Room-базы данных (movie.db)
│   └── MovieDao.java               # SQL-операции: SELECT, INSERT, DELETE по избранному
│
├── response/                       # Модели данных (JSON ↔ Java ↔ SQLite)
│   ├── Movie.java                  # Фильм (@Entity, Parcelable)
│   ├── Poster.java                 # URL постера (@Embedded, Parcelable)
│   ├── Rating.java                 # Рейтинг kp (@Embedded, Parcelable)
│   ├── Review.java                 # Рецензия пользователя
│   ├── Trailer.java                # Трейлер (название + URL)
│   ├── MovieResponse.java          # Обёртка: поле "docs" → List<Movie>
│   ├── ReviewResponse.java         # Обёртка: поле "docs" → List<Review>
│   ├── TrailersResponse.java       # Обёртка верхнего уровня трейлеров
│   └── TrailersList.java           # Вложенный объект videos.trailers
│
├── viewmodel/
│   ├── MainViewModel.java          # Каталог + поиск + фильтр + пагинация
│   ├── MovieDetailViewModel.java   # Трейлеры + рецензии + операции с избранным
│   └── FavouriteMoviesViewModel.java # Чтение избранного из БД
│
└── util/
    └── SingleLiveEvent.java        # LiveData, которая доставляет значение ровно один раз
```

---

## Поток данных — загрузка фильмов

```
Пользователь скроллит → onReachEnd() → MainViewModel.loadMovies()
    → ApiFactory.apiService.loadMovies(page, rating, year, type, country)
    → Retrofit (фоновый поток через RxJava Schedulers.io())
    → JSON → Gson → MovieResponse → List<Movie>
    → movies.setValue(updated)  (главный поток)
    → MainActivity.observe()
    → MoviesAdapter.submitList()
    → RecyclerView обновляется (DiffUtil считает diff)
```

---

## Поток данных — Избранное

```
Пользователь нажимает ★ → MovieDetailViewModel.insertMovie(movie)
    → MovieDao.insertMovie()  (Schedulers.io())
    → Room записывает в SQLite
    → LiveData<Movie> от getFavouriteMovie() срабатывает автоматически
    → Иконка звезды обновляется (★ заполненная)

    На экране FavouriteMoviesActivity:
    → FavouriteMoviesViewModel.getMovies()
    → MovieDao.getAllFavouriteMovies() → LiveData<List<Movie>>
    → Список обновляется автоматически без перезапроса
```

---

## Особенности реализации

### SingleLiveEvent
Решает проблему повторного показа Toast при повороте экрана. Обычный `MutableLiveData` при пересоздании Activity снова доставляет последнее значение — пользователь видит ошибку дважды. `SingleLiveEvent` сбрасывает флаг после первой доставки через атомарный `compareAndSet`.

### Защита от дублирования загрузки
`MoviesAdapter` хранит `lastNotifiedSize` — последний размер списка, на котором уже было вызвано `onReachEnd()`. Это предотвращает лавину повторных запросов при быстром скролле.

### Параллельные загрузки в детальном экране
`MovieDetailViewModel` загружает трейлеры и рецензии одновременно. Счётчик `pendingLoads` отслеживает оба запроса: ProgressBar скрывается только когда оба завершены.

### Обработка ошибки 403
API Кинопоиска может вернуть 403 (нет доступа к конкретному фильму). Такие ошибки обрабатываются тихо: вместо Toast в RecyclerView показывается пустой список.

### API-ключ в безопасности
Ключ хранится в `local.properties` (не попадает в git) и передаётся в `BuildConfig` через `buildConfigField`. OkHttp-interceptor добавляет его заголовком `X-API-KEY` к каждому запросу автоматически.

---

## Настройка и запуск

### Требования
- Android Studio Hedgehog или новее
- JDK 8+
- Android-устройство или эмулятор (API 21+)

### Шаги

1. Клонировать репозиторий:
   ```bash
   git clone <url-репозитория>
   ```

2. Получить ключ API на [kinopoisk.dev](https://kinopoisk.dev)

3. Добавить ключ в `local.properties` (файл в корне проекта):
   ```properties
   kinopoisk.api.key=ВАШ_КЛЮЧ_ЗДЕСЬ
   ```

4. Открыть проект в Android Studio → **Sync Project with Gradle Files**

5. Запустить: **Run → Run 'app'**

---

## Источник данных

**[Kinopoisk Unofficial API](https://kinopoisk.dev)** — бесплатный REST API с данными о фильмах, сериалах и мультфильмах с Кинопоиска.

Используемые эндпоинты:

| Метод | URL | Назначение |
|---|---|---|
| GET | `/v1.4/movie` | Список фильмов с фильтрацией |
| GET | `/v1.4/movie/search` | Поиск по названию |
| GET | `/v1.4/movie/{id}` | Данные фильма + трейлеры |
| GET | `/v1.4/review` | Рецензии к фильму |
