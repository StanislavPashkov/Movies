package ru.netology.movies;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import ru.netology.movies.adapter.ReviewsAdapter;
import ru.netology.movies.adapter.TrailersAdapter;
import ru.netology.movies.response.Movie;
import ru.netology.movies.response.Review;
import ru.netology.movies.response.Trailer;
import ru.netology.movies.viewmodel.MovieDetailViewModel;

public class MovieDetailActivity extends AppCompatActivity {

    private final static String EXTRA_MOVIE = "movie";

    private MovieDetailViewModel viewModel;

    private ImageView imagePoster;
    private TextView textTitle;
    private TextView textYear;
    private TextView textDescription;
    private RecyclerView recyclerViewTrailerItem;
    private RecyclerView recyclerViewReviews;
    private TrailersAdapter trailersAdapter;
    private ReviewsAdapter reviewsAdapter;
    private ImageView imageViewStar;
    private ProgressBar progressBar;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);
        initViews();
        trailersAdapter = new TrailersAdapter();
        reviewsAdapter = new ReviewsAdapter();
        recyclerViewTrailerItem.setAdapter(trailersAdapter);
        recyclerViewReviews.setAdapter(reviewsAdapter);
        Movie movie;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            movie = getIntent().getParcelableExtra(EXTRA_MOVIE, Movie.class);
        } else {
            movie = getIntent().getParcelableExtra(EXTRA_MOVIE);
        }
        if (movie == null) {
            finish();
            return;
        }
        if (movie.getPoster() != null && movie.getPoster().getUrl() != null) {
            Glide.with(imagePoster)
                    .load(movie.getPoster().getUrl())
                    .placeholder(android.R.color.darker_gray)
                    .error(R.drawable.baseline_image_not_supported_24)
                    .into(imagePoster);
        } else {
            imagePoster.setImageResource(R.drawable.baseline_image_not_supported_24);
        }
        textTitle.setText(movie.getName());
        textYear.setText(String.valueOf(movie.getYear()));
        textDescription.setText(movie.getDescription());
        viewModel = new ViewModelProvider(this).get(MovieDetailViewModel.class);
        viewModel.getIsLoading().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean loading) {
                progressBar.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE);
            }
        });
        viewModel.getErrorMessage().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String errorMsg) {
                if (errorMsg != null) {
                    Toast.makeText(MovieDetailActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }
        });
        viewModel.loadTrailers(movie.getId());
        viewModel.getTrailers().observe(this, new Observer<List<Trailer>>() {
            @Override
            public void onChanged(List<Trailer> trailers) {
                trailersAdapter.setTrailers(trailers);
            }
        });
        trailersAdapter.setOnTrailerClickListener(new TrailersAdapter.OnTrailerClickListener() {
            @Override
            public void onTrailerClick(Trailer trailer) {
                if (trailer.getUrl() == null) return;
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(trailer.getUrl()));
                startActivity(intent);
            }
        });
        viewModel.getReviews().observe(this, new Observer<List<Review>>() {
            @Override
            public void onChanged(List<Review> reviewList) {
                reviewsAdapter.setReviews(reviewList);
            }
        });
        viewModel.loadReviews(movie.getId());

        Drawable starOn = ContextCompat.getDrawable(
                MovieDetailActivity.this,
                android.R.drawable.star_big_on);

        Drawable starOff = ContextCompat.getDrawable(
                MovieDetailActivity.this,
                android.R.drawable.star_big_off);

        viewModel.getFavouriteMovie(movie.getId()).observe(this, new Observer<Movie>() {
            @Override
            public void onChanged(Movie movieFromDb) {
                if (movieFromDb == null) {
                    imageViewStar.setImageDrawable(starOff);
                    imageViewStar.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            viewModel.insertMovie(movie);
                        }
                    });
                } else {
                    imageViewStar.setImageDrawable(starOn);
                    imageViewStar.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            viewModel.removeMovie(movie.getId());
                        }
                    });
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        trailersAdapter.setOnTrailerClickListener(null);
        super.onDestroy();
    }

    private void initViews() {
        imagePoster = findViewById(R.id.imagePoster);
        textTitle = findViewById(R.id.textTitle);
        textYear = findViewById(R.id.textYear);
        textDescription = findViewById(R.id.textDescription);
        recyclerViewTrailerItem = findViewById(R.id.recyclerViewTrailerItem);
        recyclerViewReviews = findViewById(R.id.recyclerViewReviewItem);
        imageViewStar = findViewById(R.id.imageViewStar);
        progressBar = findViewById(R.id.progressBar);
    }

    public static Intent newIntent(Context context, Movie movie) {
        Intent intent = new Intent(context, MovieDetailActivity.class);
        intent.putExtra(EXTRA_MOVIE, movie);
        return intent;
    }

}