package ru.netology.movies.response;

import com.google.gson.annotations.SerializedName;

/**
 * Модель одного трейлера фильма.
 *
 * В JSON от API выглядит так:
 * { "name": "Официальный трейлер", "url": "https://youtube.com/..." }
 *
 * URL обычно ведёт на YouTube. При клике на трейлер в приложении
 * Intent с ACTION_VIEW открывает этот URL в браузере или приложении YouTube.
 */
public class Trailer {

    /** Название трейлера, например "Официальный трейлер #2". */
    @SerializedName("name")
    private String name;

    /** Ссылка на видео трейлера. Может быть null, если ссылка недоступна. */
    @SerializedName("url")
    private String url;

    public Trailer(String name, String url) {
        this.name = name;
        this.url = url;
    }

    /** @return название трейлера (может быть null) */
    public String getName() { return name; }

    /** @return URL видео (может быть null) */
    public String getUrl() { return url; }
}
