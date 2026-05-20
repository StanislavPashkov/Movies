package ru.netology.movies.response;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

/**
 * Модель рейтинга фильма.
 *
 * В JSON от API выглядит так:
 * { "rating": { "kp": 7.8 } }
 *
 * Поле kp — рейтинг на Кинопоиске (от 0.0 до 10.0).
 * Реализует Parcelable для передачи вместе с Movie через Intent.
 * Room хранит kp как отдельную колонку (через @Embedded в Movie).
 */
public class Rating implements Parcelable {

    /** Рейтинг на Кинопоиске. Например: 8.5, 6.2, 3.1 */
    @SerializedName("kp")
    private double kp;

    public Rating(double kp) {
        this.kp = kp;
    }

    /** @return числовое значение рейтинга Кинопоиска */
    public double getKp() {
        return kp;
    }

    // ─── Parcelable ───────────────────────────────────────────────────────────

    /** Восстанавливает объект из Parcel. */
    protected Rating(Parcel in) {
        kp = in.readDouble();
    }

    public static final Creator<Rating> CREATOR = new Creator<Rating>() {
        @Override
        public Rating createFromParcel(Parcel in) {
            return new Rating(in);
        }

        @Override
        public Rating[] newArray(int size) {
            return new Rating[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    /** Записывает поля в Parcel для передачи через Intent. */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeDouble(kp);
    }
}
