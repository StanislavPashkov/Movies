package ru.netology.movies.response;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Обёртка для ответа API при запросе рецензий к фильму.
 *
 * Структура JSON-ответа аналогична MovieResponse:
 * {
 *   "docs": [ { рецензия1 }, { рецензия2 }, ... ],
 *   ...
 * }
 *
 * Gson автоматически заполняет поле reviews из JSON-поля "docs".
 */
public class ReviewResponse {

    /**
     * Список рецензий. В JSON-ответе API это поле называется "docs".
     */
    @SerializedName("docs")
    private List<Review> reviews;

    public ReviewResponse(List<Review> reviews) {
        this.reviews = reviews;
    }

    /** @return список рецензий из ответа сервера */
    public List<Review> getReviews() {
        return reviews;
    }
}
