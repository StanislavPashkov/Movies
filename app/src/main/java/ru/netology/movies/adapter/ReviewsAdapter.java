package ru.netology.movies.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Objects;

import ru.netology.movies.R;
import ru.netology.movies.response.Review;

public class ReviewsAdapter extends ListAdapter<Review, ReviewsAdapter.ReviewViewHolder> {

    private static final String TYPE_POSITIVE = "Позитивный";
    private static final String TYPE_NEUTRAL = "Нейтральный";

    private static final DiffUtil.ItemCallback<Review> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Review>() {
                @Override
                public boolean areItemsTheSame(@NonNull Review oldItem, @NonNull Review newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Review oldItem, @NonNull Review newItem) {
                    return Objects.equals(oldItem.getType(), newItem.getType())
                            && Objects.equals(oldItem.getAuthor(), newItem.getAuthor())
                            && Objects.equals(oldItem.getReview(), newItem.getReview());
                }
            };

    public ReviewsAdapter() {
        super(DIFF_CALLBACK);
    }

    public void setReviews(List<Review> reviews) {
        submitList(reviews);
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(
                R.layout.review_item,
                parent,
                false
        );
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        Review review = getItem(position);
        holder.textViewAuthor.setText(review.getAuthor());
        holder.textViewReview.setText(review.getReview());
        String type = review.getType();
        int colorResId = android.R.color.holo_red_light;
        if (type != null) {
            switch (type) {
                case TYPE_POSITIVE:
                    colorResId = android.R.color.holo_green_light;
                    break;
                case TYPE_NEUTRAL:
                    colorResId = android.R.color.holo_orange_light;
                    break;
            }
        }
        int color = ContextCompat.getColor(holder.itemView.getContext(), colorResId);
        holder.linearLayoutReview.setBackgroundColor(color);
    }

    static class ReviewViewHolder extends RecyclerView.ViewHolder {

        private final TextView textViewAuthor;
        private final LinearLayout linearLayoutReview;
        private final TextView textViewReview;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewAuthor = itemView.findViewById(R.id.textViewAuthor);
            linearLayoutReview = itemView.findViewById(R.id.linearLayoutReview);
            textViewReview = itemView.findViewById(R.id.textViewReview);
        }
    }
}
