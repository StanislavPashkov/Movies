package ru.netology.movies.response;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

/**
 * Модель постера фильма.
 *
 * В JSON от API выглядит так:
 * { "poster": { "url": "https://..." } }
 *
 * Реализует Parcelable для передачи вместе с объектом Movie через Intent.
 * Room хранит поле url как отдельную колонку в таблице (через @Embedded в Movie).
 */
public class Poster implements Parcelable {

    /** URL-адрес изображения постера. Может быть null, если постера нет. */
    @SerializedName("url")
    private String url;

    public Poster(String url) {
        this.url = url;
    }

    /** @return URL постера или null */
    public String getUrl() {
        return url;
    }

    // ─── Parcelable ───────────────────────────────────────────────────────────

    /** Восстанавливает объект из Parcel (при получении через Intent). */
    protected Poster(Parcel in) {
        url = in.readString();
    }

    public static final Creator<Poster> CREATOR = new Creator<Poster>() {
        @Override
        public Poster createFromParcel(Parcel in) {
            return new Poster(in);
        }

        @Override
        public Poster[] newArray(int size) {
            return new Poster[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    /** Записывает поля в Parcel для передачи через Intent. */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(url);
    }
}
