package com.pro.cinemania.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.pro.cinemania.R;
import com.pro.cinemania.adapter.MovieAdapter;
import com.pro.cinemania.adapter.SkeletonAdapter;
import com.pro.cinemania.databinding.ActivityMainBinding;
import com.pro.cinemania.model.Movie;
import com.pro.cinemania.repo.MovieRepository;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private MovieAdapter adapter;
    private SkeletonAdapter skeletonAdapter;
    private MovieRepository repo;

    private enum UiState { LOADING, CONTENT, EMPTY, ERROR }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        // RecyclerView
        adapter = new MovieAdapter(movie ->
                MovieDetailActivity.start(MainActivity.this, movie));
        skeletonAdapter = new SkeletonAdapter(8); // số item skeleton placeholder

        int span = 2;
        GridLayoutManager glm = new GridLayoutManager(this, span, RecyclerView.VERTICAL, false);
        binding.rv.setLayoutManager(glm);
        // Hiển thị skeleton ngay lần đầu
        binding.rv.setAdapter(skeletonAdapter);

        // Repo
        repo = new MovieRepository(getApplicationContext());

        // Pull-to-refresh: show skeleton trước rồi load
        binding.swipe.setOnRefreshListener(() -> {
            setUiState(UiState.LOADING);
            loadData();
        });

        // First load
        setUiState(UiState.LOADING);
        loadData();
    }

    private void loadData() {
        repo.loadMoviesAsync((movies, error) -> runOnUiThread(() -> {
            binding.swipe.setRefreshing(false);

            if (error != null) {
                setUiState(UiState.ERROR);
                binding.stateText.setText(getString(R.string.state_error, error.getMessage()));
                Toast.makeText(this, error.getMessage(), Toast.LENGTH_SHORT).show();
                return;
            }
            if (movies == null || movies.isEmpty()) {
                setUiState(UiState.EMPTY);
                return;
            }
            adapter.submit(movies);
            setUiState(UiState.CONTENT);
        }));
    }

    private void setUiState(UiState s) {
        switch (s) {
            case LOADING:
                // Dùng skeleton thay overlay
                if (binding.loadingOverlay != null) binding.loadingOverlay.setVisibility(View.GONE);
                binding.stateText.setVisibility(View.GONE);
                if (binding.rv.getAdapter() != skeletonAdapter) {
                    binding.rv.setAdapter(skeletonAdapter);
                }
                break;
            case CONTENT:
                if (binding.loadingOverlay != null) binding.loadingOverlay.setVisibility(View.GONE);
                binding.stateText.setVisibility(View.GONE);
                if (binding.rv.getAdapter() != adapter) {
                    binding.rv.setAdapter(adapter);
                }
                break;
            case EMPTY:
                if (binding.loadingOverlay != null) binding.loadingOverlay.setVisibility(View.GONE);
                if (binding.rv.getAdapter() != adapter) {
                    binding.rv.setAdapter(adapter);
                }
                binding.stateText.setVisibility(View.VISIBLE);
                binding.stateText.setText(R.string.state_empty);
                break;
            case ERROR:
                if (binding.loadingOverlay != null) binding.loadingOverlay.setVisibility(View.GONE);
                if (binding.rv.getAdapter() != adapter) {
                    binding.rv.setAdapter(adapter);
                }
                binding.stateText.setVisibility(View.VISIBLE);
                // text error đã set ở loadData()
                break;
        }
    }
}
