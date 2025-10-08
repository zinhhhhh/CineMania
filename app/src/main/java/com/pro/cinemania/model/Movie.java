package com.pro.cinemania.model;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

@Entity(tableName = "movies")
public class Movie implements Parcelable {
    @PrimaryKey
    @SerializedName("id")
    private int id;

    @SerializedName("title")
    private String title;

    @SerializedName("overview")
    private String overview;

    @SerializedName("poster_path")
    private String posterPath;

    @SerializedName("backdrop_path")
    private String backdropPath;

    @SerializedName("vote_average")
    private double voteAverage;

    @SerializedName("watchUrl")
    private String watchUrl;

    public Movie(int id, String title, String overview, String posterPath, String backdropPath, double voteAverage) {
        this.id = id;
        this.title = title;
        this.overview = overview;
        this.posterPath = posterPath;
        this.backdropPath = backdropPath;
        this.voteAverage = voteAverage;
    }

    protected Movie(Parcel in) {
        id = in.readInt();
        title = in.readString();
        overview = in.readString();
        posterPath = in.readString();
        backdropPath = in.readString();
        voteAverage = in.readDouble();
        watchUrl = in.readString();
    }

    public static final Creator<Movie> CREATOR = new Creator<Movie>() {
        @Override
        public Movie createFromParcel(Parcel in) {return new Movie(in);}
        @Override
        public Movie[] newArray(int size) {return new Movie[size];}
    };

    @Override public int describeContents() {return 0;}

    @Override public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(title);
        dest.writeString(overview);
        dest.writeString(posterPath);
        dest.writeString(backdropPath);
        dest.writeDouble(voteAverage);
        dest.writeString(watchUrl);
    }

    // Getters/Setters
    public int getId() {return id;}
    public void setId(int id) {this.id = id;}

    public String getTitle() {return title;}
    public void setTitle(String title) {this.title = title;}

    public String getOverview() {return overview;}
    public void setOverview(String overview) {this.overview = overview;}

    public String getPosterPath() {return posterPath;}
    public void setPosterPath(String posterPath) {this.posterPath = posterPath;}

    public String getBackdropPath() {return backdropPath;}
    public void setBackdropPath(String backdropPath) {this.backdropPath = backdropPath;}

    public double getVoteAverage() {return voteAverage;}
    public void setVoteAverage(double voteAverage) {this.voteAverage = voteAverage;}

    public String getWatchUrl() { return watchUrl; }
    public void setWatchUrl(String watchUrl) { this.watchUrl = watchUrl; }

    @NonNull
    @Override public String toString() {return "Movie{"+id+","+title+"}";}
}
