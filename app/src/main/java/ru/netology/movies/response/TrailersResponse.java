package ru.netology.movies.response;

import com.google.gson.annotations.SerializedName;

/**
 * Корневой объект ответа API при загрузке трейлеров фильма.
 *
 * Структура JSON-ответа:
 * {
 *   "id": 12345,
 *   "name": "Название фильма",
 *   "videos": {            ← это поле (trailersLists)
 *     "trailers": [...]    ← внутри TrailersList
 *   }
 * }
 *
 * Нас интересует только поле "videos", остальное Gson игнорирует.
 * Обращение к трейлерам: getTrailersLists().getTrailers()
 */
public class TrailersResponse {

    /**
     * Объект "videos" из JSON-ответа.
     * Может быть null, если у фильма вообще нет раздела с видео.
     */
    @SerializedName("videos")
    private TrailersList trailersLists;

    public TrailersResponse(TrailersList trailersLists) {
        this.trailersLists = trailersLists;
    }

    /** @return объект со списком трейлеров (может быть null) */
    public TrailersList getTrailersLists() {
        return trailersLists;
    }
}
