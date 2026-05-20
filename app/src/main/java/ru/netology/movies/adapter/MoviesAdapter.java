package ru.netology.movies.adapter;

import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import ru.netology.movies.R;
import ru.netology.movies.response.Movie;
import ru.netology.movies.response.Rating;

public class MoviesAdapter extends ListAdapter<Movie, MoviesAdapter.MovieViewHolder> {

    private static final DiffUtil.ItemCallback<Movie> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Movie>() {
                @Override
                public boolean areItemsTheSame(@NonNull Movie oldItem, @NonNull Movie newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Movie oldItem, @NonNull Movie newItem) {
                    if (oldItem.getId() != newItem.getId()) return false;
                    if (oldItem.getYear() != newItem.getYear()) return false;
                    String oldName = oldItem.getName();
                    String newName = newItem.getName();
                    if (oldName == null ? newName != null : !oldName.equals(newName)) return false;
                    Rating oldRating = oldItem.getRating();
                    Rating newRating = newItem.getRating();
                    if (oldRating == null && newRating != null) return false;
                    if (oldRating != null && newRating == null) return false;
                    if (oldRating != null && oldRating.getKp() != newRating.getKp()) return false;
                    String oldUrl = oldItem.getPoster() != null ? oldItem.getPoster().getUrl() : null;
                    String newUrl = newItem.getPoster() != null ? newItem.getPoster().getUrl() : null;
                    return oldUrl == null ? newUrl == null : oldUrl.equals(newUrl);
                }
            };

    private OnReachEndListener onReachEndListener;
    private OnMovieClickListener onMovieClickListener;
    private int lastNotifiedSize = -1;

    public MoviesAdapter() {
        super(DIFF_CALLBACK);
    }

    public void setOnReachEndListener(OnReachEndListener onReachEndListener) {
        this.onReachEndListener = onReachEndListener;
    }

    public void setOnMovieClickListener(OnMovieClickListener onMovieClickListener) {
        this.onMovieClickListener = onMovieClickListener;
    }

    public void setMovies(List<Movie> movies) {
        lastNotifiedSize = -1;
        submitList(movies);
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(
                R.layout.movie_item,
                parent,
                false
        );
        MovieViewHolder holder = new MovieViewHolder(view);
        holder.itemView.setOnClickListener(v -> {
            int position = holder.getAdapterPosition();
            if (position != RecyclerView.NO_POSITION && onMovieClickListener != null) {
                onMovieClickListener.onMovieClick(getItem(position));
            }
        });
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = getItem(position);
        if (movie.getPoster() != null && movie.getPoster().getUrl() != null) {
            Glide.with(holder.itemView)
                    .load(movie.getPoster().getUrl())
                    .placeholder(android.R.color.darker_gray)
                    .error(R.drawable.baseline_image_not_supported_24)
                    .into(holder.poster);
        } else {
            Glide.with(holder.itemView).clear(holder.poster);
            holder.poster.setImageResource(R.drawable.baseline_image_not_supported_24);
        }
        if (movie.getRating() != null) {
            double rating = movie.getRating().getKp();
            int backgroundId;
            if (rating > 7) {
                backgroundId = R.drawable.circle_green;
            } else if (rating > 5) {
                backgroundId = R.drawable.circle_orange;
            } else {
                backgroundId = R.drawable.circle_red;
            }
            Drawable drawable = ContextCompat.getDrawable(holder.itemView.getContext(), backgroundId);
            holder.rating.setBackground(drawable);
            holder.rating.setText(String.format("%.1f", rating));
            holder.rating.setVisibility(View.VISIBLE);
        } else {
            holder.rating.setVisibility(View.GONE);
        }

        int size = getCurrentList().size();
        if (position >= size - 10 && onReachEndListener != null && size != lastNotifiedSize) {
            lastNotifiedSize = size;
            onReachEndListener.onReachEnd();
        }
    }

    public interface OnReachEndListener {
        void onReachEnd();
    }

    public interface OnMovieClickListener {
        void onMovieClick(Movie movie);
    }

    static class MovieViewHolder extends RecyclerView.ViewHolder {
        private final ImageView poster;
        private final TextView rating;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            poster = itemView.findViewById(R.id.posterIm);
            rating = itemView.findViewById(R.id.textRating);
        }
    }
}
