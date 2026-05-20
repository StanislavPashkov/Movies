package ru.netology.movies.response;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Обёртка для ответа API при запросе списка фильмов.
 *
 * API Кинопоиска возвращает не просто массив фильмов, а объект:
 * {
 *   "docs": [ { фильм1 }, { фильм2 }, ... ],
 *   "total": 1000,
 *   "page": 1,
 *   ...
 * }
 *
 * Gson заполняет поле movies из JSON-поля "docs".
 * Остальные поля (total, page и т.д.) нам не нужны — Gson просто игнорирует их.
 */
public class MovieResponse {

    /**
     * Список фильмов. В JSON-ответе API это поле называется "docs".
     * Может быть null, если сервер вернул пустой ответ.
     */
    @SerializedName("docs")
    private List<Movie> movies;

    public MovieResponse(List<Movie> movies) {
        this.movies = movies;
    }

    /** @return список фильмов из ответа сервера (может быть null) */
    public List<Movie> getMovies() {
        return movies;
    }
}
