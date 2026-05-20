package ru.netology.movies.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import ru.netology.movies.dao.MovieDao;
import ru.netology.movies.dao.MovieDatabase;
import ru.netology.movies.response.Movie;

/**
 * ViewModel для экрана "Избранное" (FavouriteMoviesActivity).
 *
 * ViewModel — компонент архитектуры MVVM, который:
 * - Хранит данные независимо от жизненного цикла Activity.
 *   При повороте экрана Activity пересоздаётся, но ViewModel остаётся жить.
 * - Разделяет логику работы с данными и отображение (Activity только показывает).
 *
 * AndroidViewModel расширяет ViewModel и предоставляет доступ к Application —
 * он нужен для создания экземпляра базы данных.
 *
 * Этот ViewModel очень простой: экран «Избранное» только читает из БД,
 * без загрузки из сети и без фильтров.
 */
public class FavouriteMoviesViewModel extends AndroidViewModel {

    /** Объект для выполнения SQL-запросов к таблице favourite_movies. */
    private final MovieDao movieDao;

    /**
     * Конструктор вызывается автоматически через ViewModelProvider.
     * Здесь подключаемся к базе данных.
     *
     * @param application контекст приложения (нужен MovieDatabase)
     */
    public FavouriteMoviesViewModel(@NonNull Application application) {
        super(application);
        movieDao = MovieDatabase.getInstance(application).movieDao();
    }

    /**
     * Возвращает LiveData со списком всех избранных фильмов.
     *
     * LiveData — «живые данные»: FavouriteMoviesActivity подписывается на этот
     * объект, и как только пользователь добавит или удалит фильм из избранного
     * на другом экране — список здесь обновится автоматически, без перезапроса.
     *
     * @return LiveData со списком фильмов из таблицы favourite_movies
     */
    public LiveData<List<Movie>> getMovies() {
        return movieDao.getAllFavouriteMovies();
    }
}
