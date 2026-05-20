package ru.netology.movies.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Objects;

import ru.netology.movies.R;
import ru.netology.movies.response.Trailer;

public class TrailersAdapter extends ListAdapter<Trailer, TrailersAdapter.TrailersViewHolder> {

    private static final DiffUtil.ItemCallback<Trailer> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Trailer>() {
                @Override
                public boolean areItemsTheSame(@NonNull Trailer oldItem, @NonNull Trailer newItem) {
                    return Objects.equals(oldItem.getUrl(), newItem.getUrl());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Trailer oldItem, @NonNull Trailer newItem) {
                    return Objects.equals(oldItem.getName(), newItem.getName())
                            && Objects.equals(oldItem.getUrl(), newItem.getUrl());
                }
            };

    private OnTrailerClickListener onTrailerClickListener;

    public TrailersAdapter() {
        super(DIFF_CALLBACK);
    }

    public void setTrailers(List<Trailer> trailers) {
        submitList(trailers);
    }

    public void setOnTrailerClickListener(OnTrailerClickListener onTrailerClickListener) {
        this.onTrailerClickListener = onTrailerClickListener;
    }

    @NonNull
    @Override
    public TrailersViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(
                R.layout.trailer_item,
                parent,
                false
        );
        return new TrailersViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TrailersViewHolder holder, int position) {
        Trailer trailer = getItem(position);
        String name = trailer.getName();
        holder.textTrailerName.setText(name != null ? name : "");
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (onTrailerClickListener != null) {
                    onTrailerClickListener.onTrailerClick(trailer);
                }
            }
        });
    }

    public interface OnTrailerClickListener {
        void onTrailerClick(Trailer trailer);
    }

    static class TrailersViewHolder extends RecyclerView.ViewHolder {
        private final TextView textTrailerName;

        public TrailersViewHolder(@NonNull View itemView) {
            super(itemView);
            textTrailerName = itemView.findViewById(R.id.textTrailerName);
        }
    }
}
