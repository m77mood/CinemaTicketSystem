package model;

import java.util.ArrayList;
import java.util.List;
import service.ReportManager;

public class Admin extends User {

    private static final long serialVersionUID = 1L;

    private List<Movie> movies;
    private List<Hall> halls;
    private List<Show> shows;
    private List<Booking> bookings;
    private List<Payment> payments;
    private ReportManager reportManager;

    public Admin(int userId, String username, String password, String email) {
        super(userId, username, password, email);
        this.movies = new ArrayList<>();
        this.halls = new ArrayList<>();
        this.shows = new ArrayList<>();
        this.bookings = new ArrayList<>();
        this.payments = new ArrayList<>();
        this.reportManager = new ReportManager();
    }

    public void setDataSources(List<Movie> movies, List<Hall> halls, List<Show> shows, ReportManager reportManager) {
        if (movies != null) {
            this.movies = movies;
        }
        if (halls != null) {
            this.halls = halls;
        }
        if (shows != null) {
            this.shows = shows;
        }
        if (reportManager != null) {
            this.reportManager = reportManager;
        }
    }

    public void setFullDataSources(List<Movie> movies, List<Hall> halls, List<Show> shows,
                                   List<Booking> bookings, List<Payment> payments, ReportManager reportManager) {
        setDataSources(movies, halls, shows, reportManager);
        if (bookings != null) {
            this.bookings = bookings;
        }
        if (payments != null) {
            this.payments = payments;
        }
    }

    @Override
    public String getRole() {
        return "Admin";
    }

    public void addMovie(Movie movie) {
        if (movie == null) {
            return;
        }
        for (Movie current : movies) {
            if (current.getMovieId() == movie.getMovieId()) {
                return;
            }
        }
        movies.add(movie);
    }

    public void updateMovie(Movie movie) {
        if (movie == null) {
            return;
        }
        for (int i = 0; i < movies.size(); i++) {
            if (movies.get(i).getMovieId() == movie.getMovieId()) {
                movies.set(i, movie);
                return;
            }
        }
    }

    public void deleteMovie(int movieId) {
        movies.removeIf(m -> m.getMovieId() == movieId);
    }

    public Movie searchMovie(String title) {
        if (title == null || title.trim().isEmpty()) {
            return null;
        }
        String query = title.trim().toLowerCase();
        for (Movie m : movies) {
            if (m.getTitle() != null && m.getTitle().equalsIgnoreCase(query)) {
                return m;
            }
        }
        for (Movie m : movies) {
            if (m.getTitle() != null && m.getTitle().toLowerCase().contains(query)) {
                return m;
            }
        }
        return null;
    }

    public void manageHall(Hall hall) {
        if (hall == null) {
            return;
        }
        for (int i = 0; i < halls.size(); i++) {
            if (halls.get(i).getHallId() == hall.getHallId()) {
                halls.set(i, hall);
                return;
            }
        }
        halls.add(hall);
    }

    public void scheduleShow(Show show) {
        if (show == null) {
            return;
        }
        for (Show current : shows) {
            if (current.getShowId() == show.getShowId()) {
                return;
            }
        }
        shows.add(show);
    }

    public String generateReport() {
        if (reportManager == null) {
            reportManager = new ReportManager();
        }
        return reportManager.generateFullReport(bookings, payments, shows);
    }

    public List<Movie> getMovies() {
        return new ArrayList<>(movies);
    }

    public List<Hall> getHalls() {
        return new ArrayList<>(halls);
    }

    public List<Show> getShows() {
        return new ArrayList<>(shows);
    }

    public ReportManager getReportManager() {
        return reportManager;
    }
}