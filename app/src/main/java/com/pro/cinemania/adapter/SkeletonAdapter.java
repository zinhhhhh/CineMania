package com.pro.cinemania.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.pro.cinemania.R;

public class SkeletonAdapter extends RecyclerView.Adapter<SkeletonAdapter.SVH> {
    private final int count;

    public SkeletonAdapter(int count) { this.count = count; }

    @NonNull @Override
    public SVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_movie_skeleton, parent, false);
        return new SVH(v);
    }

    @Override public void onBindViewHolder(@NonNull SVH h, int pos) {
        h.shimmer.startShimmer();
    }

    @Override public int getItemCount() { return count; }

    static class SVH extends RecyclerView.ViewHolder {
        ShimmerFrameLayout shimmer;
        SVH(@NonNull View itemView) {
            super(itemView);
            shimmer = itemView.findViewById(R.id.shimmer);
        }
    }
}
