package ru.netology.movies.response;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Промежуточный объект в структуре ответа API для трейлеров.
 *
 * API возвращает вложенную структуру:
 * {
 *   "videos": {          ← TrailersResponse
 *     "trailers": [...]  ← этот класс (TrailersList)
 *   }
 * }
 *
 * Этот класс соответствует объекту "videos",
 * а его поле trailers — это список объектов Trailer.
 */
public class TrailersList {

    /** Список трейлеров. В JSON называется "trailers". Может быть null. */
    @SerializedName("trailers")
    private List<Trailer> trailers;

    public TrailersList(List<Trailer> trailers) {
        this.trailers = trailers;
    }

    /** @return список трейлеров (может быть null, если трейлеров нет) */
    public List<Trailer> getTrailers() {
        return trailers;
    }
}
