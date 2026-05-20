package ru.netology.movies.api;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;

import java.util.concurrent.TimeUnit;
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;
import ru.netology.movies.BuildConfig;

/**
 * Фабрика для создания HTTP-клиента и объекта ApiService.
 *
 * Что здесь происходит:
 * 1. Создаётся OkHttp-клиент с перехватчиком (interceptor), который добавляет
 *    API-ключ к каждому запросу автоматически — не нужно указывать ключ вручную.
 * 2. На его основе создаётся Retrofit — библиотека, превращающая Java-интерфейс
 *    (ApiService) в реальные HTTP-запросы к серверу.
 * 3. Итоговый apiService используется во всём приложении для запросов к API.
 *
 * Все поля static final — создаются один раз при первом обращении к классу.
 */
public class ApiFactory {

    /** Базовый адрес API Кинопоиска. Все запросы дополняют этот URL. */
    private static final String BASE_URL = "https://api.kinopoisk.dev/v1.4/";

    /**
     * HTTP-клиент OkHttp.
     *
     * connectTimeout — максимальное время на установку соединения с сервером.
     * readTimeout    — максимальное время ожидания данных от сервера.
     * writeTimeout   — максимальное время на отправку данных серверу.
     *
     * Interceptor (перехватчик): перед каждым запросом добавляет заголовок
     * "X-API-KEY" с ключом из BuildConfig (берётся из local.properties).
     * Так сервер понимает, что запрос авторизован.
     */
    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(chain -> {
                Request request = chain.request().newBuilder()
                        .header("X-API-KEY", BuildConfig.KINOPOISK_API_KEY)
                        .build();
                return chain.proceed(request);
            })
            .build();

    /**
     * Retrofit — мост между Java-кодом и HTTP-запросами.
     *
     * GsonConverterFactory:  автоматически переводит JSON-ответ сервера
     *                        в Java-объекты (Movie, Review и т.д.).
     * RxJava3CallAdapterFactory: позволяет методам ApiService возвращать
     *                        Single<T> вместо обычного Call<T>.
     */
    private static final Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
            .build();

    /**
     * Готовый объект для выполнения всех API-запросов.
     * Retrofit создаёт реализацию интерфейса ApiService автоматически.
     * Используется из ViewModel: ApiFactory.apiService.loadMovies(...)
     */
    public static final ApiService apiService = retrofit.create(ApiService.class);
}
