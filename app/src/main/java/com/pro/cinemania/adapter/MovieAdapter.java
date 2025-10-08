package com.pro.cinemania.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.pro.cinemania.R;
import com.pro.cinemania.model.Movie;

import java.util.ArrayList;
import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.VH> {

    public interface OnItemClick {
        void onMovieClick(Movie m);
    }

    private final List<Movie> data = new ArrayList<>();
    private final OnItemClick onClick;

    public MovieAdapter(OnItemClick onClick) { this.onClick = onClick; }

    public void submit(List<Movie> list) {
        data.clear();
        if (list != null) data.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_movie_grid, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Movie m = data.get(position);
        h.tvTitle.setText(m.getTitle());
        h.tvRating.setText(String.valueOf(m.getVoteAverage()));

        String poster = m.getPosterPath();
        if (poster != null && poster.startsWith("/")) {
            poster = "https://image.tmdb.org/t/p/w500" + poster;
        }
        Glide.with(h.itemView.getContext())
                .load(poster)
                .placeholder(R.drawable.ic_image_placeholder)
                .error(R.drawable.ic_image_placeholder)
                .into(h.ivPoster);

        h.itemView.setOnClickListener(v -> onClick.onMovieClick(m));
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivPoster;
        TextView tvTitle, tvRating;

        VH(@NonNull View itemView) {
            super(itemView);
            ivPoster = itemView.findViewById(R.id.ivPoster);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvRating = itemView.findViewById(R.id.tvRating);
        }
    }
}
