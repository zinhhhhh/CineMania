package com.pro.cinemania.data;

import android.app.Application;
import androidx.lifecycle.LiveData;

import com.pro.cinemania.dao.MovieDao;
import com.pro.cinemania.model.Movie;
import com.pro.cinemania.model.MovieResponse;
import com.pro.cinemania.util.AssetsReader;
import com.google.gson.Gson;
import java.util.List;

public class MovieRepository {
    private final MovieDao movieDao;
    private final LiveData<List<Movie>> allMovies;
    private final Application app;

    public MovieRepository(Application application) {
        this.app = application;
        AppDatabase db = AppDatabase.getDatabase(application);
        movieDao = db.movieDao();
        allMovies = movieDao.getAllMovies();
    }

    public LiveData<List<Movie>> getAllMovies() { return allMovies; }

    public void fetchMoviesFromLocal() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            String json = AssetsReader.loadJSONFromAsset(app, "movies.json");
            if (json != null) {
                MovieResponse response = new Gson().fromJson(json, MovieResponse.class);
                if (response != null && response.getResults() != null) {
                    movieDao.deleteAllMovies();
                    movieDao.insertAll(response.getResults());
                }
            }
        });
    }
}
