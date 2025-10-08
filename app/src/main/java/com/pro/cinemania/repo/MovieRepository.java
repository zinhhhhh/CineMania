package com.pro.cinemania.repo;

import android.content.Context;

import androidx.annotation.Nullable;

import com.pro.cinemania.model.Movie;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class MovieRepository {

    public interface Result {
        void onResult(@Nullable List<Movie> movies, @Nullable Throwable error);
    }

    private final Context app;

    public MovieRepository(Context context) {
        this.app = context.getApplicationContext();
    }

    public void loadMoviesAsync(Result cb) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                String json = readAsset("movies.json");
                List<Movie> list = parse(json);
                cb.onResult(list, null);
            } catch (Throwable t) {
                cb.onResult(null, t);
            }
        });
    }

    private String readAsset(String name) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(app.getAssets().open(name), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        }
        return sb.toString();
    }

    private List<Movie> parse(String json) throws Exception {
        List<Movie> out = new ArrayList<>();
        JSONObject root = new JSONObject(json);
        JSONArray arr = root.has("results") ? root.getJSONArray("results") : new JSONArray(json);

        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.getJSONObject(i);
            Movie m = new Movie();

            m.setId(o.optInt("id"));
            m.setTitle(o.optString("title", o.optString("name", "")));
            m.setPosterPath(o.optString("poster_path", o.optString("posterPath", "")));
            m.setBackdropPath(o.optString("backdrop_path", o.optString("backdropPath", "")));
            m.setOverview(o.optString("overview", ""));
            // vote_average có thể là số hoặc chuỗi
            double rating = o.has("vote_average")
                    ? o.optDouble("vote_average", 0)
                    : o.optDouble("voteAverage", 0);
            m.setVoteAverage(rating);

            // 🛠 Quan trọng: hỗ trợ cả camelCase lẫn snake_case
            String watch = o.optString("watchUrl",
                    o.optString("watch_url", ""));
            m.setWatchUrl(watch);

            out.add(m);
        }
        return out;
    }
}
