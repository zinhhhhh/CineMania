package com.pro.cinemania.ui;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.pro.cinemania.data.MovieRepository;
import com.pro.cinemania.model.Movie;
import java.util.List;

public class MovieViewModel extends AndroidViewModel {
    private final MovieRepository repository;
    private final LiveData<List<Movie>> movies;

    public MovieViewModel(@NonNull Application application) {
        super(application);
        repository = new MovieRepository(application);
        movies = repository.getAllMovies();
    }

    public LiveData<List<Movie>> getAllMovies() { return movies; }
    public void fetchMovies() { repository.fetchMoviesFromLocal(); }
}
