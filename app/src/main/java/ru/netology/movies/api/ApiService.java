package ru.netology.movies.api;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;
import ru.netology.movies.response.MovieResponse;
import ru.netology.movies.response.ReviewResponse;
import ru.netology.movies.response.TrailersResponse;

/**
 * Интерфейс, описывающий все HTTP-запросы к API Кинопоиска.
 *
 * Retrofit читает аннотации (@GET, @Query, @Path) и сам генерирует
 * реализацию — нам не нужно писать код для формирования URL или разбора JSON.
 *
 * Single<T> из RxJava3 — это «обещание» получить ровно один результат T
 * (либо ошибку). Удобно для разовых HTTP-запросов.
 */
public interface ApiService {

    /**
     * Загружает список фильмов, отсортированных по рейтингу Кинопоиска (от высшего).
     * Фиксированные параметры в URL: лимит 30, сортировка по rating.kp по убыванию.
     *
     * @param page        номер страницы (1 = первые 30, 2 = следующие 30, ...)
     * @param ratingRange диапазон рейтинга в формате "мин-макс", например "6-10"
     * @param yearRange   диапазон годов в формате "от-до", например "1895-2024",
     *                    или null — без ограничения по году
     * @param type        тип: "movie" (фильм), "cartoon" (мультфильм),
     *                    "tv-series" (сериал), или null — всё подряд
     * @return обёртка MovieResponse со списком фильмов в поле "docs"
     */
    @GET("movie?limit=30&selectFields=&sortField=rating.kp&sortType=-1")
    Single<MovieResponse> loadMovies(@Query("page") int page,
                                     @Query("rating.kp") String ratingRange,
                                     @Query("year") String yearRange,
                                     @Query("type") String type,
                                     @Query("countries.name") String country);

    /**
     * Загружает данные конкретного фильма, включая трейлеры.
     * {id} в URL заменяется реальным значением параметра id.
     *
     * @param id идентификатор фильма на Кинопоиске
     * @return объект TrailersResponse с вложенным списком трейлеров
     */
    @GET("movie/{id}")
    Single<TrailersResponse> loadTrailers(@Path("id") int id);

    /**
     * Загружает рецензии пользователей для конкретного фильма.
     * Лимит — 10 штук, отсортированных по дате создания (от старых к новым).
     *
     * @param id идентификатор фильма (передаётся как ?movieId=...)
     * @return обёртка ReviewResponse со списком рецензий в поле "docs"
     */
    @GET("review?limit=10&selectFields=&sortField=createdAt&sortType=-1")
    Single<ReviewResponse> loadReviews(@Query("movieId") int id);

    /**
     * Ищет фильмы по текстовому запросу пользователя.
     *
     * @param query  строка поиска (название фильма или часть названия)
     * @param page   номер страницы результатов для пагинации
     * @param limit  количество результатов на одну страницу
     * @return обёртка MovieResponse с найденными фильмами
     */
    @GET("movie/search")
    Single<MovieResponse> searchMovies(@Query("query") String query,
                                       @Query("page") int page,
                                       @Query("limit") int limit);
}
