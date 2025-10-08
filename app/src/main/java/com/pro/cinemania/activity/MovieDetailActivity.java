package com.pro.cinemania.activity;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.webkit.URLUtil;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.browser.customtabs.CustomTabsIntent;

import com.bumptech.glide.Glide;
import com.google.android.material.snackbar.Snackbar;
import com.pro.cinemania.R;
import com.pro.cinemania.databinding.ActivityMovieDetailBinding;
import com.pro.cinemania.model.Movie;

public class MovieDetailActivity extends AppCompatActivity {
    private static final String EXTRA_MOVIE = "extra_movie";
    private ActivityMovieDetailBinding binding;

    // --- wait/slow UI control ---
    private Snackbar waitSnack;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable slowNotice;          // báo phản hồi chậm
    private boolean opening = false;      // đang mở link?

    public static void start(@NonNull Context ctx, @NonNull Movie movie) {
        Intent i = new Intent(ctx, MovieDetailActivity.class);
        i.putExtra(EXTRA_MOVIE, movie);
        ctx.startActivity(i);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMovieDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());

        Movie m = (Movie) getIntent().getSerializableExtra(EXTRA_MOVIE);
        if (m == null) { finish(); return; }

        // ---- Load images (full URL or TMDB path) ----
        String poster = safePosterUrl(m.getPosterPath());
        String backdrop = safeBackdropUrl(m.getBackdropPath());
        Glide.with(this).load(backdrop).placeholder(R.drawable.ic_image_placeholder).into(binding.ivBackdrop);
        Glide.with(this).load(poster).placeholder(R.drawable.ic_image_placeholder).into(binding.ivPoster);

        // ---- Text ----
        binding.tvTitle.setText(m.getTitle());
        binding.tvRating.setText(getString(R.string.rating_format, m.getVoteAverage()));
        binding.tvOverview.setText(m.getOverview());

        // ---- Watch button ----
        final String watchUrl = m.getWatchUrl();
        if (watchUrl == null || !URLUtil.isValidUrl(watchUrl)) {
            binding.btnWatch.setEnabled(false);
            binding.btnWatch.setText(R.string.no_watch_url);
        } else {
            binding.btnWatch.setEnabled(true);
            binding.btnWatch.setText(R.string.watch_now);
            binding.btnWatch.setOnClickListener(v -> openMovieLink(watchUrl));
        }
    }

    private String safePosterUrl(@Nullable String raw) {
        if (raw == null || raw.isEmpty()) return null;
        if (raw.startsWith("http://") || raw.startsWith("https://")) return raw;
        if (raw.startsWith("/")) return "https://image.tmdb.org/t/p/w500" + raw;
        return raw;
    }

    private String safeBackdropUrl(@Nullable String raw) {
        if (raw == null || raw.isEmpty()) return null;
        if (raw.startsWith("http://") || raw.startsWith("https://")) return raw;
        if (raw.startsWith("/")) return "https://image.tmdb.org/t/p/w780" + raw;
        return raw;
    }

    private void openMovieLink(@Nullable String url) {
        if (url == null || !URLUtil.isValidUrl(url)) {
            Snackbar.make(binding.getRoot(), R.string.no_watch_url, Snackbar.LENGTH_SHORT).show();
            return;
        }

        opening = true;

        // 1) Thông báo đợi: hiển thị ngay và để INDEFINITE
        binding.btnWatch.setEnabled(false);
        binding.btnWatch.setText(R.string.please_wait);
        waitSnack = Snackbar.make(binding.getRoot(), R.string.opening_link_wait, Snackbar.LENGTH_INDEFINITE);
        waitSnack.show();

        // 2) Sau 3.5s chưa rời màn -> báo chậm + gợi ý mở trình duyệt
        slowNotice = () -> {
            if (opening && !isFinishing()) {
                Snackbar.make(binding.getRoot(), R.string.opening_link_slow, Snackbar.LENGTH_INDEFINITE)
                        .setAction(R.string.action_open_browser, v -> {
                            tryOpenExternal(url);
                            // khôi phục UI sẽ diễn ra ở onPause/onResume
                        })
                        .show();
            }
        };
        handler.postDelayed(slowNotice, 3500);

        // 3) Mở Custom Tabs (sẽ gọi onPause nếu mở thành công)
        try {
            CustomTabsIntent tabs = new CustomTabsIntent.Builder()
                    .setShowTitle(true)
                    .setShareState(CustomTabsIntent.SHARE_STATE_ON)
                    .build();
            tabs.launchUrl(this, Uri.parse(url));
        } catch (ActivityNotFoundException e) {
            tryOpenExternal(url); // fallback
            Snackbar.make(binding.getRoot(), R.string.browser_fallback, Snackbar.LENGTH_LONG).show();
        }
        // KHÔNG khôi phục UI tại đây — chờ onPause/onResume
    }

    private void tryOpenExternal(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException ex) {
            Snackbar.make(binding.getRoot(), R.string.no_browser_found, Snackbar.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Khi chuyển sang Custom Tab → onPause → ẩn các thông báo đợi
        if (opening) {
            if (waitSnack != null) waitSnack.dismiss();
            if (slowNotice != null) handler.removeCallbacks(slowNotice);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Khi quay lại từ Custom Tab: khôi phục nút & dọn timer
        if (opening) {
            opening = false;
            if (waitSnack != null) waitSnack.dismiss();
            if (slowNotice != null) handler.removeCallbacks(slowNotice);
            binding.btnWatch.setEnabled(true);
            binding.btnWatch.setText(R.string.watch_now);
        }
    }
}
