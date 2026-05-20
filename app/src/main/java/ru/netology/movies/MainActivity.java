package ru.netology.movies;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import ru.netology.movies.adapter.MoviesAdapter;
import ru.netology.movies.response.Movie;
import ru.netology.movies.viewmodel.MainViewModel;

public class MainActivity extends AppCompatActivity {
    private MainViewModel mainViewModel;
    private ProgressBar progressBar;
    private TextView textEmpty;
    private MoviesAdapter moviesAdapter;
    private MenuItem filterMenuItem;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);



        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        textEmpty = findViewById(R.id.textEmpty);
        moviesAdapter = new MoviesAdapter();
        recyclerView.setAdapter(moviesAdapter);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        mainViewModel = new ViewModelProvider(this).get(MainViewModel.class);

        mainViewModel.getMovies().observe(this, new Observer<List<Movie>>() {
            @Override
            public void onChanged(List<Movie> movies) {
                if (!Boolean.TRUE.equals(mainViewModel.getIsSearchMode().getValue())) {
                    moviesAdapter.setMovies(movies);
                    updateEmptyState(movies);
                }
            }
        });

        mainViewModel.getSearchResults().observe(this, new Observer<List<Movie>>() {
            @Override
            public void onChanged(List<Movie> results) {
                if (results != null) {
                    moviesAdapter.setMovies(results);
                    updateEmptyState(results);
                }
            }
        });

        mainViewModel.getIsSearchMode().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean isSearch) {
                if (!isSearch) {
                    List<Movie> current = mainViewModel.getMovies().getValue();
                    List<Movie> list = current != null ? current : new ArrayList<>();
                    moviesAdapter.setMovies(list);
                    updateEmptyState(list);
                }
            }
        });

        mainViewModel.getIsLoading().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean isLoading) {
                if (isLoading) {
                    progressBar.setVisibility(View.VISIBLE);
                    textEmpty.setVisibility(View.GONE);
                } else {
                    progressBar.setVisibility(View.GONE);
                }
            }
        });
        mainViewModel.getErrorMessage().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String errorMsg) {
                if (errorMsg != null) {
                    Toast.makeText(MainActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }
        });
        moviesAdapter.setOnReachEndListener(new MoviesAdapter.OnReachEndListener() {
            @Override
            public void onReachEnd() {
                if (Boolean.TRUE.equals(mainViewModel.getIsSearchMode().getValue())) {
                    mainViewModel.loadMoreSearch();
                } else {
                    mainViewModel.loadMovies();
                }
            }
        });

        moviesAdapter.setOnMovieClickListener(new MoviesAdapter.OnMovieClickListener() {
            @Override
            public void onMovieClick(Movie movie) {
                Intent intent = MovieDetailActivity.newIntent(MainActivity.this, movie);
                startActivity(intent);
            }
        });

        mainViewModel.getHasActiveFilter().observe(this, active -> updateFilterMenuTitle());
    }

    @Override
    protected void onDestroy() {
        moviesAdapter.setOnReachEndListener(null);
        moviesAdapter.setOnMovieClickListener(null);
        super.onDestroy();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        filterMenuItem = menu.findItem(R.id.itemFilter);
        updateFilterMenuTitle();

        MenuItem searchItem = menu.findItem(R.id.itemSearch);
        SearchView searchView = (SearchView) searchItem.getActionView();
        searchView.setQueryHint(getString(R.string.search_hint));

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                mainViewModel.searchMovies(query);
                searchView.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.isEmpty()) {
                    mainViewModel.clearSearch();
                }
                return true;
            }
        });

        searchItem.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
            @Override
            public boolean onMenuItemActionExpand(MenuItem item) {
                return true;
            }

            @Override
            public boolean onMenuItemActionCollapse(MenuItem item) {
                mainViewModel.clearSearch();
                return true;
            }
        });

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.itemFavourite) {
            startActivity(FavouriteMoviesActivity.newIntent(this));
        } else if (item.getItemId() == R.id.itemFilter) {
            showFilterDialog();
        }
        return super.onOptionsItemSelected(item);
    }

    private void showFilterDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_filter, null);
        EditText editRatingMin = dialogView.findViewById(R.id.editRatingMin);
        EditText editRatingMax = dialogView.findViewById(R.id.editRatingMax);
        EditText editYear = dialogView.findViewById(R.id.editYear);
        RadioGroup radioGroupType = dialogView.findViewById(R.id.radioGroupType);
        RadioGroup radioGroupCountry = dialogView.findViewById(R.id.radioGroupCountry);

        InputFilter ratingMinFilter = (source, start, end, dest, dstart, dend) -> {
            try {
                String result = dest.toString().substring(0, dstart)
                        + source.subSequence(start, end)
                        + dest.toString().substring(dend);
                if (result.isEmpty()) return null;
                if (Integer.parseInt(result) > 9) return "";
            } catch (NumberFormatException ignored) {}
            return null;
        };
        InputFilter ratingMaxFilter = (source, start, end, dest, dstart, dend) -> {
            try {
                String result = dest.toString().substring(0, dstart)
                        + source.subSequence(start, end)
                        + dest.toString().substring(dend);
                if (result.isEmpty()) return null;
                if (Integer.parseInt(result) > 10) return "";
            } catch (NumberFormatException ignored) {}
            return null;
        };
        editRatingMin.setFilters(new InputFilter[]{ratingMinFilter});
        editRatingMax.setFilters(new InputFilter[]{ratingMaxFilter});

        editRatingMin.setText(String.valueOf(mainViewModel.getRatingMin()));
        editRatingMax.setText(String.valueOf(mainViewModel.getRatingMax()));
        int year = mainViewModel.getYear();
        if (year > 0) editYear.setText(String.valueOf(year));

        String currentType = mainViewModel.getType();
        if ("movie".equals(currentType)) radioGroupType.check(R.id.radioMovie);
        else if ("cartoon".equals(currentType)) radioGroupType.check(R.id.radioCartoon);
        else if ("tv-series".equals(currentType)) radioGroupType.check(R.id.radioSeries);
        else radioGroupType.check(R.id.radioAll);

        String currentCountry = mainViewModel.getCountry();
        if ("Россия".equals(currentCountry)) radioGroupCountry.check(R.id.radioCountryRussian);
        else if ("!Россия".equals(currentCountry)) radioGroupCountry.check(R.id.radioCountryForeign);
        else radioGroupCountry.check(R.id.radioCountryAll);

        new AlertDialog.Builder(this)
                .setTitle(R.string.filter_title)
                .setView(dialogView)
                .setPositiveButton(R.string.filter_apply, (dialog, which) -> {
                    int rMin = parseIntOrDefault(editRatingMin.getText().toString(), 1);
                    int rMax = parseIntOrDefault(editRatingMax.getText().toString(), 10);
                    int y = parseIntOrDefault(editYear.getText().toString(), 0);

                    rMin = Math.max(1, Math.min(9, rMin));
                    rMax = Math.max(rMin, Math.min(10, rMax));
                    int currentYear = Calendar.getInstance().get(Calendar.YEAR);
                    if (y > 0) y = Math.max(1895, Math.min(currentYear, y));

                    String selectedType;
                    int checkedId = radioGroupType.getCheckedRadioButtonId();
                    if (checkedId == R.id.radioMovie) selectedType = "movie";
                    else if (checkedId == R.id.radioCartoon) selectedType = "cartoon";
                    else if (checkedId == R.id.radioSeries) selectedType = "tv-series";
                    else selectedType = null;

                    String selectedCountry;
                    int checkedCountryId = radioGroupCountry.getCheckedRadioButtonId();
                    if (checkedCountryId == R.id.radioCountryRussian) selectedCountry = "Россия";
                    else if (checkedCountryId == R.id.radioCountryForeign) selectedCountry = "!Россия";
                    else selectedCountry = null;

                    mainViewModel.setFilter(rMin, rMax, y, selectedType, selectedCountry);
                })
                .setNeutralButton(R.string.filter_reset, (dialog, which) -> mainViewModel.resetFilter())
                .setNegativeButton(R.string.filter_cancel, null)
                .show();
    }

    private void updateFilterMenuTitle() {
        if (filterMenuItem == null) return;
        Boolean active = mainViewModel.getHasActiveFilter().getValue();
        filterMenuItem.setTitle(Boolean.TRUE.equals(active)
                ? getString(R.string.menu_filter_active)
                : getString(R.string.menu_filter));
    }

    private void updateEmptyState(List<Movie> movies) {
        boolean isEmpty = movies == null || movies.isEmpty();
        textEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }

    private int parseIntOrDefault(String text, int defaultValue) {
        if (text == null || text.trim().isEmpty()) return defaultValue;
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}