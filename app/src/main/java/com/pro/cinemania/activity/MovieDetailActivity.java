package com.pro.cinemania.activity;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.browser.customtabs.CustomTabsIntent;

import com.bumptech.glide.Glide;
import com.pro.cinemania.R;
import com.pro.cinemania.databinding.ActivityMovieDetailBinding;
import com.pro.cinemania.model.Movie;

public class MovieDetailActivity extends AppCompatActivity {
    private static final String EXTRA_MOVIE = "extra_movie";

    public static void start(@NonNull Context ctx, @NonNull Movie movie) {
        Intent i = new Intent(ctx, MovieDetailActivity.class);
        i.putExtra(EXTRA_MOVIE, movie);
        ctx.startActivity(i);
    }

    private ActivityMovieDetailBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMovieDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed());

        Movie movie = getMovieExtra();
        if (movie == null) { finish(); return; }

        binding.tvHeroTitle.setText(movie.getTitle());

        // ✅ CHUẨN HOÁ URL TRƯỚC KHI LOAD
        String posterUrl   = normalizeImageUrl(movie.getPosterPath(),   "w500");
        String backdropUrl = normalizeImageUrl(movie.getBackdropPath(), "w780");

        Glide.with(this)
                .load(backdropUrl)
                .placeholder(R.drawable.ic_image_placeholder)
                .error(R.drawable.ic_image_placeholder)
                .into(binding.ivBackdrop);

        Glide.with(this)
                .load(posterUrl)
                .placeholder(R.drawable.ic_image_placeholder)
                .error(R.drawable.ic_image_placeholder)
                .into(binding.ivPosterDetail);

        binding.tvRating.setText(String.valueOf(movie.getVoteAverage()));
        binding.tvOverview.setText(movie.getOverview());

        if (movie.getWatchUrl() == null || movie.getWatchUrl().trim().isEmpty()) {
            binding.btnWatch.setVisibility(android.view.View.GONE);
        } else {
            binding.btnWatch.setOnClickListener(v -> openWithCustomTabs(movie.getWatchUrl()));
        }
    }

    // ✅ Helper: nếu path là URL đầy đủ thì dùng luôn, nếu là path TMDB thì gắn prefix
    @Nullable
    private String normalizeImageUrl(@Nullable String path, @NonNull String size) {
        if (path == null) return null;
        String p = path.trim();
        if (p.isEmpty()) return null;
        if (p.startsWith("http://") || p.startsWith("https://")) return p;
        if (!p.startsWith("/")) p = "/" + p;
        return "https://image.tmdb.org/t/p/" + size + p;
    }

    private Movie getMovieExtra() {
        if (Build.VERSION.SDK_INT >= 33) {
            return getIntent().getParcelableExtra(EXTRA_MOVIE, Movie.class);
        } else {
            return getIntent().getParcelableExtra(EXTRA_MOVIE);
        }
    }

    private void openWithCustomTabs(@NonNull String url) {
        android.net.Uri uri = android.net.Uri.parse(url);
        CustomTabsIntent intent = new CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build();
        intent.launchUrl(this, uri);
    }
}
