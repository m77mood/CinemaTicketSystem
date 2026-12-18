package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Movie implements Serializable {

    private static final long serialVersionUID = 1L;

    private int movieId;
    private String title;
    private String genre;
    private int durationMinutes;
    private double rating;
    private String description;

    public Movie(int movieId, String title, String genre, int durationMinutes, double rating, String description) {
        this.movieId = movieId;
        this.title = (title == null) ? "" : title.trim();
        this.genre = (genre == null) ? "" : genre.trim();
        this.durationMinutes = Math.max(1, durationMinutes);
        this.rating = Math.max(0.0, Math.min(10.0, rating));
        this.description = (description == null) ? "" : description.trim();
    }

    public static boolean addMovie(List<Movie> movies, Movie movie) {
        if (movies == null || movie == null || movie.getTitle().isEmpty()) {
            return false;
        }
        for (Movie m : movies) {
            if (m.getMovieId() == movie.getMovieId() || m.getTitle().equalsIgnoreCase(movie.getTitle())) {
                return false;
            }
        }
        movies.add(movie);
        return true;
    }

    public boolean updateMovie(String title, String genre, int durationMinutes, double rating, String description) {
        if (title == null || title.trim().isEmpty()) {
            return false;
        }
        this.title = title.trim();
        this.genre = (genre == null) ? "" : genre.trim();
        this.durationMinutes = Math.max(1, durationMinutes);
        this.rating = Math.max(0.0, Math.min(10.0, rating));
        this.description = (description == null) ? "" : description.trim();
        return true;
    }

    public static boolean deleteMovie(List<Movie> movies, int movieId) {
        if (movies == null) {
            return false;
        }
        return movies.removeIf(m -> m.getMovieId() == movieId);
    }

    public static List<Movie> searchMovie(List<Movie> movies, String keyword) {
        List<Movie> result = new ArrayList<>();
        if (movies == null) {
            return result;
        }
        if (keyword == null || keyword.trim().isEmpty()) {
            result.addAll(movies);
            return result;
        }
        String q = keyword.trim().toLowerCase();
        for (Movie m : movies) {
            if (m.getTitle().toLowerCase().contains(q) || m.getGenre().toLowerCase().contains(q)) {
                result.add(m);
            }
        }
        return result;
    }

    public int getMovieId() {
        return movieId;
    }

    public void setMovieId(int movieId) {
        this.movieId = movieId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return title + " [" + genre + " - " + durationMinutes + " min]";
    }
}