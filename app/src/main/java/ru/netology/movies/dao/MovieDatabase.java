package ru.netology.movies.dao;

import android.app.Application;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import ru.netology.movies.response.Movie;

/**
 * Класс локальной базы данных приложения.
 *
 * Room — официальная Android-библиотека для работы с SQLite.
 * Она избавляет от написания шаблонного кода: не нужно вручную открывать
 * соединения, писать CREATE TABLE или разбирать Cursor.
 *
 * Аннотация @Database:
 *   entities — список таблиц (здесь одна: favourite_movies из Movie.class)
 *   version  — версия схемы БД (увеличивается при изменении структуры таблиц)
 *   exportSchema = false — не сохранять схему в JSON-файл (не нужно для курса)
 *
 * Паттерн Singleton гарантирует, что база данных создаётся только один раз
 * и тот же объект переиспользуется везде в приложении.
 */
@Database(entities = {Movie.class}, version = 1, exportSchema = false)
public abstract class MovieDatabase extends RoomDatabase {

    /** Имя файла базы данных, который будет создан на устройстве. */
    private static final String DB_NAME = "movie.db";

    /** Единственный экземпляр базы данных (Singleton). */
    private static MovieDatabase instance = null;

    /**
     * Возвращает единственный экземпляр базы данных.
     * Если база ещё не создана — создаёт её.
     *
     * synchronized — ключевое слово, которое не позволяет двум потокам
     * одновременно войти в этот метод и случайно создать два экземпляра.
     *
     * fallbackToDestructiveMigration() — если версия БД изменилась
     * и нет кода миграции, старая база удаляется и создаётся новая.
     *
     * @param application контекст приложения (нужен Room для создания файла БД)
     * @return экземпляр MovieDatabase
     */
    public static synchronized MovieDatabase getInstance(Application application) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    application,
                    MovieDatabase.class,
                    DB_NAME
            ).fallbackToDestructiveMigration().build();
        }
        return instance;
    }

    /**
     * Возвращает DAO — объект для выполнения SQL-запросов к таблице фильмов.
     * Room автоматически генерирует реализацию этого абстрактного метода.
     */
    abstract public MovieDao movieDao();
}
