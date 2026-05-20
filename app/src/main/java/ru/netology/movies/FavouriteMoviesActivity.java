package ru.netology.movies;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import ru.netology.movies.adapter.MoviesAdapter;
import ru.netology.movies.response.Movie;
import ru.netology.movies.viewmodel.FavouriteMoviesViewModel;

public class FavouriteMoviesActivity extends AppCompatActivity {

    private MoviesAdapter moviesAdapter;
    private TextView textEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favourite_movies);

        RecyclerView recyclerViewMovies = findViewById(R.id.recyclerViewMovies);
        textEmpty = findViewById(R.id.textEmpty);
        moviesAdapter = new MoviesAdapter();
        recyclerViewMovies.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerViewMovies.setAdapter(moviesAdapter);
        moviesAdapter.setOnMovieClickListener(new MoviesAdapter.OnMovieClickListener() {
            @Override
            public void onMovieClick(Movie movie) {
                Intent intent = MovieDetailActivity.newIntent(
                        FavouriteMoviesActivity.this,
                        movie
                );
                startActivity(intent);
            }
        });

        FavouriteMoviesViewModel viewModel = new ViewModelProvider(this).get(
                FavouriteMoviesViewModel.class
        );
        viewModel.getMovies().observe(this, new Observer<List<Movie>>() {
            @Override
            public void onChanged(List<Movie> movies) {
                moviesAdapter.setMovies(movies);
                boolean isEmpty = movies == null || movies.isEmpty();
                textEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            }
        });

    }
    @Override
    protected void onDestroy() {
        moviesAdapter.setOnMovieClickListener(null);
        super.onDestroy();
    }

    public static Intent newIntent (Context context){
        return new Intent(context, FavouriteMoviesActivity.class);
    }
}