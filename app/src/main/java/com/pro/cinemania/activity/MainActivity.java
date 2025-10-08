package com.pro.cinemania.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.pro.cinemania.adapter.MovieAdapter;
import com.pro.cinemania.databinding.ActivityMainBinding;
import com.pro.cinemania.model.Movie;
import com.pro.cinemania.ui.MovieViewModel;

import java.util.List;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private MovieViewModel viewModel;
    private MovieAdapter adapter;

    enum UiState { LOADING, SUCCESS, EMPTY, ERROR }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        adapter = new MovieAdapter(movie -> MovieDetailActivity.start(this, movie));
        int span = 2;
        GridLayoutManager glm = new GridLayoutManager(this, span);
        binding.recycler.setLayoutManager(glm);
        binding.recycler.addItemDecoration(new GridSpacingItemDecoration(span, dp(8), true));
        binding.recycler.setHasFixedSize(true);
        binding.recycler.setItemViewCacheSize(12);
        binding.recycler.setAdapter(adapter);

        binding.swipe.setOnRefreshListener(() -> viewModel.fetchMovies());
        setUiState(UiState.LOADING);

        viewModel = new ViewModelProvider(this).get(MovieViewModel.class);
        viewModel.getAllMovies().observe(this, this::renderList);

        viewModel.fetchMovies();
    }

    private void renderList(List<Movie> list) {
        binding.swipe.setRefreshing(false);
        if (list == null) { setUiState(UiState.ERROR); return; }
        if (list.isEmpty()) { setUiState(UiState.EMPTY); return; }
        adapter.submitList(list);
        setUiState(UiState.SUCCESS);
    }

    private void setUiState(UiState state) {
        binding.shimmer.setVisibility(state == UiState.LOADING ? View.VISIBLE : View.GONE);
        if (state == UiState.LOADING) binding.shimmer.startShimmer(); else binding.shimmer.stopShimmer();
        binding.recycler.setVisibility(state == UiState.SUCCESS ? View.VISIBLE : View.GONE);

        TextView tv = binding.stateText;
        if (state == UiState.EMPTY) {
            tv.setText("Không có dữ liệu"); tv.setVisibility(View.VISIBLE);
        } else if (state == UiState.ERROR) {
            tv.setText("Đã xảy ra lỗi"); tv.setVisibility(View.VISIBLE);
        } else {
            tv.setVisibility(View.GONE);
        }
    }

    private int dp(int v){ return Math.round(getResources().getDisplayMetrics().density * v); }

    /** ItemDecoration cho grid spacing */
    public static class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {
        private final int spanCount, spacing;
        private final boolean includeEdge;
        public GridSpacingItemDecoration(int spanCount, int spacing, boolean includeEdge) {
            this.spanCount = spanCount; this.spacing = spacing; this.includeEdge = includeEdge;
        }
        @Override
        public void getItemOffsets(android.graphics.Rect outRect, View view,
                                   RecyclerView parent, RecyclerView.State state) {
            int pos = parent.getChildAdapterPosition(view);
            int col = pos % spanCount;
            if (includeEdge) {
                outRect.left  = spacing - col * spacing / spanCount;
                outRect.right = (col + 1) * spacing / spanCount;
                if (pos < spanCount) outRect.top = spacing;
                outRect.bottom = spacing;
            } else {
                outRect.left  = col * spacing / spanCount;
                outRect.right = spacing - (col + 1) * spacing / spanCount;
                if (pos >= spanCount) outRect.top = spacing;
            }
        }
    }
}
