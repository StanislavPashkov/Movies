package ru.netology.movies.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.Collections;
import java.util.List;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.schedulers.Schedulers;
import retrofit2.HttpException;
import ru.netology.movies.api.ApiFactory;
import ru.netology.movies.util.SingleLiveEvent;
import ru.netology.movies.dao.MovieDao;
import ru.netology.movies.dao.MovieDatabase;
import ru.netology.movies.response.Movie;
import ru.netology.movies.response.Review;
import ru.netology.movies.response.ReviewResponse;
import ru.netology.movies.response.Trailer;
import ru.netology.movies.response.TrailersResponse;

/**
 * ViewModel для экрана детального просмотра фильма (MovieDetailActivity).
 *
 * Отвечает за:
 * - Загрузку трейлеров и рецензий фильма из API.
 * - Добавление / удаление фильма из избранного (локальная БД).
 * - Проверку: есть ли фильм в избранном (для отображения звезды).
 *
 * CompositeDisposable — «контейнер» для RxJava-подписок.
 * Когда ViewModel уничтожается (метод onCleared), все подписки
 * отменяются, чтобы не было утечек памяти.
 */
public class MovieDetailViewModel extends AndroidViewModel {

    private final MutableLiveData<List<Trailer>> trailers = new MutableLiveData<>();
    private final MutableLiveData<List<Review>> reviews = new MutableLiveData<>();
    private final SingleLiveEvent<String> errorMessage = new SingleLiveEvent<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final CompositeDisposable compositeDisposable = new CompositeDisposable();

    private int pendingLoads = 0;

    private void startLoading() {
        pendingLoads++;
        isLoading.setValue(true);
    }

    private void stopLoading() {
        if (--pendingLoads <= 0) {
            pendingLoads = 0;
            isLoading.setValue(false);
        }
    }

    /** Объект для работы с таблицей избранных фильмов в базе данных. */
    private final MovieDao movieDao;

    /**
     * Конструктор вызывается автоматически через ViewModelProvider.
     *
     * @param application контекст приложения (нужен для доступа к БД)
     */
    public MovieDetailViewModel(@NonNull Application application) {
        super(application);
        movieDao = MovieDatabase.getInstance(application).movieDao();
    }

    /**
     * Проверяет, есть ли фильм с данным ID в избранном.
     * Возвращает LiveData: если значение не null — фильм в избранном,
     * если null — не в избранном. Activity подпишется и обновит иконку звезды.
     *
     * @param movieId идентификатор фильма
     * @return LiveData с объектом Movie (или null, если не в избранном)
     */
    public LiveData<Movie> getFavouriteMovie(int movieId) {
        return movieDao.getFavouriteMovie(movieId);
    }

    public LiveData<List<Review>> getReviews() { return reviews; }
    public LiveData<List<Trailer>> getTrailers() { return trailers; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }

    /**
     * Добавляет фильм в избранное (сохраняет в локальную БД).
     * Операция выполняется в фоновом потоке (Schedulers.io()),
     * чтобы не блокировать UI.
     *
     * @param movie объект фильма для сохранения
     */
    public void insertMovie(Movie movie) {
        Disposable disposable = movieDao.insertMovie(movie)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(() -> {}, throwable -> errorMessage.setValue(throwable.getMessage()));
        compositeDisposable.add(disposable);
    }

    public void removeMovie(int movieId) {
        Disposable disposable = movieDao.removeMovie(movieId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(() -> {}, throwable -> errorMessage.setValue(throwable.getMessage()));
        compositeDisposable.add(disposable);
    }

    /**
     * Загружает рецензии для фильма с указанным ID из API.
     *
     * Цепочка RxJava:
     * 1. subscribeOn(io) — HTTP-запрос выполняется в фоновом потоке.
     * 2. observeOn(mainThread) — результат обрабатывается в UI-потоке.
     * 3. map — из ReviewResponse извлекается только список рецензий.
     * 4. subscribe(успех, ошибка) — при успехе обновляем LiveData,
     *    при ошибке 403 ставим пустой список (тихо), иначе показываем ошибку.
     *
     * @param id идентификатор фильма
     */
    public void loadReviews(int id) {
        Disposable disposable = ApiFactory.apiService.loadReviews(id)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .doOnSubscribe(d -> startLoading())
                .doAfterTerminate(() -> stopLoading())
                .map(new Function<ReviewResponse, List<Review>>() {
                    @Override
                    public List<Review> apply(ReviewResponse reviewResponse) throws Throwable {
                        return reviewResponse.getReviews();
                    }
                })
                .subscribe(new Consumer<List<Review>>() {
                    @Override
                    public void accept(List<Review> reviewList) throws Throwable {
                        reviews.setValue(reviewList);
                    }
                }, new Consumer<Throwable>() {
                    @Override
                    public void accept(Throwable throwable) throws Throwable {
                        // 403 Forbidden — нет доступа к рецензиям этого фильма (тихо игнорируем)
                        if (throwable instanceof HttpException && ((HttpException) throwable).code() == 403) {
                            reviews.setValue(Collections.emptyList());
                        } else {
                            errorMessage.setValue(throwable.getMessage());
                        }
                    }
                });
        compositeDisposable.add(disposable);
    }

    /**
     * Загружает трейлеры для фильма с указанным ID из API.
     *
     * map-функция распаковывает вложенную структуру:
     * TrailersResponse → TrailersList → List<Trailer>
     * с проверкой на null на каждом уровне.
     *
     * @param id идентификатор фильма
     */
    public void loadTrailers(int id) {
        Disposable disposable = ApiFactory.apiService.loadTrailers(id)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .doOnSubscribe(d -> startLoading())
                .doAfterTerminate(() -> stopLoading())
                .map(new Function<TrailersResponse, List<Trailer>>() {
                    @Override
                    public List<Trailer> apply(TrailersResponse trailersResponse) throws Throwable {
                        if (trailersResponse.getTrailersLists() == null) {
                            return Collections.emptyList();
                        }
                        List<Trailer> result = trailersResponse.getTrailersLists().getTrailers();
                        return result != null ? result : Collections.emptyList();
                    }
                })
                .subscribe(new Consumer<List<Trailer>>() {
                    @Override
                    public void accept(List<Trailer> trailerList) throws Throwable {
                        trailers.setValue(trailerList);
                    }
                }, new Consumer<Throwable>() {
                    @Override
                    public void accept(Throwable throwable) throws Throwable {
                        // 403 — нет доступа к трейлерам этого фильма (тихо игнорируем)
                        if (throwable instanceof HttpException && ((HttpException) throwable).code() == 403) {
                            trailers.setValue(Collections.emptyList());
                        } else {
                            errorMessage.setValue(throwable.getMessage());
                        }
                    }
                });
        compositeDisposable.add(disposable);
    }

    /**
     * Вызывается автоматически, когда ViewModel уничтожается
     * (пользователь покинул экран окончательно, не поворот).
     * Отменяет все активные RxJava-подписки, чтобы не было утечек памяти.
     */
    @Override
    protected void onCleared() {
        super.onCleared();
        compositeDisposable.dispose();
    }
}
