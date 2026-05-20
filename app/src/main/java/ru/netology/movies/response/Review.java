package ru.netology.movies.response;

import com.google.gson.annotations.SerializedName;

/**
 * Модель одной рецензии пользователя Кинопоиска на фильм.
 *
 * В JSON от API выглядит так:
 * {
 *   "id": 123,
 *   "author": "Иван Иванов",
 *   "review": "Отличный фильм!",
 *   "type": "Позитивный"
 * }
 *
 * Поле id нужно для DiffUtil в ReviewsAdapter:
 * он сравнивает элементы по id, чтобы эффективно обновлять список.
 */
public class Review {

    /** Уникальный идентификатор рецензии. Используется как ключ в DiffUtil. */
    @SerializedName("id")
    private int id;

    /** Имя автора рецензии. */
    @SerializedName("author")
    private String author;

    /** Текст рецензии (может быть очень длинным). */
    @SerializedName("review")
    private String review;

    /**
     * Тип рецензии, определяет цвет фона карточки:
     * "Позитивный"  — зелёный фон
     * "Нейтральный" — оранжевый фон
     * иначе          — красный фон
     */
    @SerializedName("type")
    private String type;

    public Review(int id, String author, String review, String type) {
        this.id = id;
        this.author = author;
        this.review = review;
        this.type = type;
    }

    /** @return уникальный ID рецензии */
    public int getId() { return id; }

    /** @return имя автора рецензии */
    public String getAuthor() { return author; }

    /** @return тип рецензии ("Позитивный" / "Нейтральный" / другое) */
    public String getType() { return type; }

    /** @return текст рецензии */
    public String getReview() { return review; }
}
