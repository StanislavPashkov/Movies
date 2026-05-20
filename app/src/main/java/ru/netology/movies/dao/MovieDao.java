package ru.netology.movies.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import ru.netology.movies.response.Movie;

/**
 * DAO (Data Access Object) — интерфейс для работы с таблицей favourite_movies.
 *
 * @Dao говорит Room, что это интерфейс доступа к данным.
 * Room автоматически генерирует реализацию всех методов по аннотациям.
 *
 * LiveData<T> — «живые данные». Когда данные в базе изменяются,
 * все подписчики (Activity/Fragment) получают обновление автоматически.
 *
 * Completable из RxJava3 — результат операции без возвращаемого значения:
 * либо успешно выполнена, либо ошибка. Подходит для INSERT и DELETE.
 *
 * ВАЖНО: Room не позволяет выполнять запросы на главном потоке (UI thread).
 * Completable выполняется на фоновом потоке через Schedulers.io() в ViewModel.
 */
@Dao
public interface MovieDao {

    /**
     * Возвращает все фильмы из таблицы избранного.
     *
     * LiveData здесь особенно полезна: если пользователь добавит или удалит
     * фильм, список в UI обновится сам, без ручного перезапроса.
     *
     * @return LiveData со списком всех избранных фильмов
     */
    @Query("SELECT * FROM favourite_movies")
    LiveData<List<Movie>> getAllFavouriteMovies();

    /**
     * Ищет конкретный фильм в избранном по его идентификатору.
     * Используется на экране детального просмотра: если фильм найден —
     * показывается заполненная звезда, иначе — пустая.
     *
     * @param movieId идентификатор фильма (совпадает с ID на Кинопоиске)
     * @return LiveData с найденным фильмом или null, если фильм не в избранном
     */
    @Query("SELECT * FROM favourite_movies WHERE id = :movieId")
    LiveData<Movie> getFavouriteMovie(int movieId);

    /**
     * Добавляет фильм в таблицу избранного.
     *
     * OnConflictStrategy.REPLACE: если фильм с таким id уже есть —
     * старая запись удаляется и записывается новая (обновление).
     *
     * @param movie объект фильма для сохранения
     * @return Completable — для отслеживания результата операции
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    Completable insertMovie(Movie movie);

    /**
     * Удаляет фильм из избранного по его идентификатору.
     *
     * @param movieId идентификатор удаляемого фильма
     * @return Completable — для отслеживания результата операции
     */
    @Query("DELETE FROM favourite_movies WHERE id = :movieId")
    Completable removeMovie(int movieId);
}
