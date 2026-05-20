package ru.netology.movies.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.functions.Action;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.schedulers.Schedulers;
import retrofit2.HttpException;
import ru.netology.movies.api.ApiFactory;
import ru.netology.movies.response.Movie;
import ru.netology.movies.response.MovieResponse;
import ru.netology.movies.util.SingleLiveEvent;

public class MainViewModel extends AndroidViewModel {
    private final MutableLiveData<List<Movie>> movies = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final SingleLiveEvent<String> errorMessage = new SingleLiveEvent<>();
    private final MutableLiveData<List<Movie>> searchResults = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isSearchMode = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> hasActiveFilter = new MutableLiveData<>(false);
    private final CompositeDisposable compositeDisposable = new CompositeDisposable();

    private int page = 1;
    private boolean isLastPage = false;
    private int ratingMin = 1;
    private int ratingMax = 10;
    private int year = 0;
    private String type = null;
    private String country = null;

    private String searchQuery = null;
    private int searchPage = 1;
    private boolean isLastSearchPage = false;

    public MainViewModel(@NonNull Application application) {
        super(application);
        loadMovies();
    }

    public LiveData<List<Movie>> getMovies() { return movies; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<List<Movie>> getSearchResults() { return searchResults; }
    public LiveData<Boolean> getIsSearchMode() { return isSearchMode; }
    public int getRatingMin() { return ratingMin; }
    public int getRatingMax() { return ratingMax; }
    public int getYear() { return year; }
    public String getType() { return type; }
    public String getCountry() { return country; }
    public LiveData<Boolean> getHasActiveFilter() { return hasActiveFilter; }

    private void updateFilterState() {
        boolean active = ratingMin != 1 || ratingMax != 10 || year != 0 || type != null || country != null;
        hasActiveFilter.setValue(active);
    }

    private String buildRatingRange() {
        return ratingMin + "-" + ratingMax;
    }

    private String buildYearRange() {
        if (year > 0) return String.valueOf(year);
        return null;
    }

    public void setFilter(int ratingMin, int ratingMax, int year, String type, String country) {
        this.ratingMin = ratingMin;
        this.ratingMax = ratingMax;
        this.year = year;
        this.type = type;
        this.country = country;
        compositeDisposable.clear();
        isLoading.setValue(false);
        page = 1;
        isLastPage = false;
        movies.setValue(new ArrayList<>());
        updateFilterState();
        loadMovies();
    }

    public void resetFilter() {
        ratingMin = 1;
        ratingMax = 10;
        year = 0;
        type = null;
        country = null;
        compositeDisposable.clear();
        isLoading.setValue(false);
        page = 1;
        isLastPage = false;
        movies.setValue(new ArrayList<>());
        updateFilterState();
        loadMovies();
    }

    public void searchMovies(String query) {
        if (query == null || query.trim().isEmpty()) {
            clearSearch();
            return;
        }
        searchQuery = query.trim();
        searchPage = 1;
        isLastSearchPage = false;
        searchResults.setValue(new ArrayList<>());
        loadSearchPage();
    }

    public void loadMoreSearch() {
        if (isLastSearchPage || searchQuery == null) return;
        if (Boolean.TRUE.equals(isLoading.getValue())) return;
        loadSearchPage();
    }

    private void loadSearchPage() {
        Disposable disposable = ApiFactory.apiService.searchMovies(searchQuery, searchPage, 30)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .doOnSubscribe(new Consumer<Disposable>() {
                    @Override
                    public void accept(Disposable disposable) throws Throwable {
                        isLoading.setValue(true);
                    }
                })
                .doAfterTerminate(new Action() {
                    @Override
                    public void run() throws Throwable {
                        isLoading.setValue(false);
                    }
                })
                .subscribe(new Consumer<MovieResponse>() {
                    @Override
                    public void accept(MovieResponse movieResponse) throws Throwable {
                        List<Movie> loaded = searchResults.getValue();
                        List<Movie> updated = new ArrayList<>();
                        if (loaded != null) updated.addAll(loaded);
                        List<Movie> newMovies = movieResponse.getMovies();
                        if (newMovies != null) updated.addAll(newMovies);
                        searchResults.setValue(updated);
                        isSearchMode.setValue(true);
                        if (newMovies == null || newMovies.size() < 30) {
                            isLastSearchPage = true;
                        } else {
                            searchPage++;
                        }
                    }
                }, new Consumer<Throwable>() {
                    @Override
                    public void accept(Throwable throwable) throws Throwable {
                        if (!(throwable instanceof HttpException && ((HttpException) throwable).code() == 403)) {
                            errorMessage.setValue(throwable.getMessage());
                        }
                    }
                });
        compositeDisposable.add(disposable);
    }

    public void clearSearch() {
        isSearchMode.setValue(false);
        searchResults.setValue(null);
        searchQuery = null;
        searchPage = 1;
        isLastSearchPage = false;
    }

    public void loadMovies() {
        if (Boolean.TRUE.equals(isSearchMode.getValue())) return;
        if (Boolean.TRUE.equals(isLoading.getValue())) return;
        if (isLastPage) return;
        Disposable disposable = ApiFactory.apiService.loadMovies(page, buildRatingRange(), buildYearRange(), type, country)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .doOnSubscribe(new Consumer<Disposable>() {
                    @Override
                    public void accept(Disposable disposable) throws Throwable {
                        isLoading.setValue(true);
                    }
                })
                .doAfterTerminate(new Action() {
                    @Override
                    public void run() throws Throwable {
                        isLoading.setValue(false);
                    }
                })
                .subscribe(new Consumer<MovieResponse>() {
                    @Override
                    public void accept(MovieResponse movieResponse) throws Throwable {
                        List<Movie> loadedMovies = movies.getValue();
                        List<Movie> updated = new ArrayList<>();
                        if (loadedMovies != null) updated.addAll(loadedMovies);
                        List<Movie> newMovies = movieResponse.getMovies();
                        if (newMovies != null) updated.addAll(newMovies);
                        movies.setValue(updated);
                        if (newMovies == null || newMovies.size() < 30) {
                            isLastPage = true;
                        } else {
                            page++;
                        }
                    }
                }, new Consumer<Throwable>() {
                    @Override
                    public void accept(Throwable throwable) throws Throwable {
                        if (!(throwable instanceof HttpException && ((HttpException) throwable).code() == 403)) {
                            errorMessage.setValue(throwable.getMessage());
                        }
                    }
                });
        compositeDisposable.add(disposable);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        compositeDisposable.dispose();
    }
}
