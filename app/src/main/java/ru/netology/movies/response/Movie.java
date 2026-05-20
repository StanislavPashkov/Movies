package ru.netology.movies.response;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.room.Embedded;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

/**
 * Модель данных фильма.
 *
 * Этот класс используется сразу в трёх ролях:
 * 1. JSON → Java: Gson читает JSON из API и заполняет поля через @SerializedName.
 * 2. Таблица БД:  Room сохраняет объект в SQLite через аннотации @Entity, @PrimaryKey.
 * 3. Передача:    Parcelable позволяет передавать объект между Activity через Intent.
 *
 * @Entity(tableName = "favourite_movies") — говорит Room создать таблицу с таким именем.
 * @Embedded — поля вложенного объекта (Poster, Rating) раскладываются в отдельные
 *             колонки той же таблицы (Room не поддерживает вложенные объекты напрямую).
 */
@Entity(tableName = "favourite_movies")
public class Movie implements Parcelable {

    /** Уникальный идентификатор фильма на Кинопоиске. Первичный ключ таблицы. */
    @PrimaryKey
    @SerializedName("id")
    private int id;

    /** Название фильма. */
    @SerializedName("name")
    private String name;

    /** Описание (синопсис) фильма. */
    @SerializedName("description")
    private String description;

    /** Год выхода фильма. */
    @SerializedName("year")
    private int year;

    /**
     * Постер фильма (URL изображения).
     * @Embedded раскладывает поля Poster как колонки таблицы (колонка "url").
     */
    @SerializedName("poster")
    @Embedded
    private Poster poster;

    /**
     * Рейтинг фильма на Кинопоиске.
     * @Embedded раскладывает поля Rating как колонки таблицы (колонка "kp").
     */
    @SerializedName("rating")
    @Embedded
    private Rating rating;

    /** Конструктор для Gson и Room. */
    public Movie(int id, String name, String description, int year, Poster poster, Rating rating) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.year = year;
        this.poster = poster;
        this.rating = rating;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getYear() { return year; }
    public Poster getPoster() { return poster; }
    public Rating getRating() { return rating; }

    // ─── Parcelable ───────────────────────────────────────────────────────────
    // Parcelable — быстрый способ «упаковать» объект для передачи через Intent.
    // writeToParcel записывает данные в «посылку» (Parcel),
    // Movie(Parcel in) читает их обратно в том же порядке.

    /**
     * Конструктор для восстановления объекта из Parcel (Intent/Bundle).
     * Порядок чтения должен ТОЧНО совпадать с порядком записи в writeToParcel.
     */
    protected Movie(Parcel in) {
        id = in.readInt();
        name = in.readString();
        description = in.readString();
        year = in.readInt();
        poster = in.readParcelable(Poster.class.getClassLoader());
        rating = in.readParcelable(Rating.class.getClassLoader());
    }

    /**
     * CREATOR — обязательное статическое поле для Parcelable.
     * Android использует его, чтобы создать объект из Parcel
     * или массив объектов нужного размера.
     */
    public static final Creator<Movie> CREATOR = new Creator<Movie>() {
        @Override
        public Movie createFromParcel(Parcel in) {
            return new Movie(in);
        }

        @Override
        public Movie[] newArray(int size) {
            return new Movie[size];
        }
    };

    /** Служебный метод Parcelable. Возвращает 0, если нет файловых дескрипторов. */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * Записывает все поля объекта в Parcel для передачи через Intent.
     * Порядок должен совпадать с конструктором Movie(Parcel in).
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(name);
        dest.writeString(description);
        dest.writeInt(year);
        dest.writeParcelable(poster, flags);
        dest.writeParcelable(rating, flags);
    }
}
