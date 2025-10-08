package com.pro.cinemania.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.pro.cinemania.R;
import com.pro.cinemania.databinding.ItemMovieBinding;
import com.pro.cinemania.model.Movie;

public class MovieAdapter extends ListAdapter<Movie, MovieAdapter.VH> {

    public interface OnClick { void onMovieClick(Movie m); }
    private final OnClick onClick;

    public MovieAdapter(OnClick onClick) {
        super(DIFF);
        this.onClick = onClick;
    }

    private static final DiffUtil.ItemCallback<Movie> DIFF = new DiffUtil.ItemCallback<Movie>() {
        @Override
        public boolean areItemsTheSame(@NonNull Movie oldItem, @NonNull Movie newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Movie oldItem, @NonNull Movie newItem) {
            return oldItem.getTitle().equals(newItem.getTitle())
                    && safeEquals(oldItem.getPosterPath(), newItem.getPosterPath())
                    && oldItem.getVoteAverage() == newItem.getVoteAverage();
        }
        private boolean safeEquals(String a, String b) {
            return a == null ? b == null : a.equals(b);
        }
    };

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMovieBinding b = ItemMovieBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.bind(getItem(position));
    }

    class VH extends RecyclerView.ViewHolder {
        ItemMovieBinding b;
        VH(ItemMovieBinding b) { super(b.getRoot()); this.b = b; }

        void bind(Movie m) {
            b.tvTitle.setText(m.getTitle());
            b.tvRating.setText(String.valueOf(m.getVoteAverage()));

            // ✅ CHUẨN HOÁ URL TRƯỚC KHI LOAD
            String posterUrl = normalizeImageUrl(m.getPosterPath(), "w500");

            Glide.with(itemView.getContext())
                    .load(posterUrl)
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_placeholder)
                    .into(b.ivPoster);

            itemView.setOnClickListener(v -> onClick.onMovieClick(m));
        }

        private String normalizeImageUrl(String path, String size) {
            if (path == null) return null;
            String p = path.trim();
            if (p.isEmpty()) return null;
            if (p.startsWith("http://") || p.startsWith("https://")) return p;
            if (!p.startsWith("/")) p = "/" + p;
            return "https://image.tmdb.org/t/p/" + size + p;
        }
    }
}
