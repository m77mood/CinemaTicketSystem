package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Show implements Serializable {

    private static final long serialVersionUID = 1L;

    private int showId;
    private Movie movie;
    private Hall hall;
    private LocalDateTime showTime;
    private double ticketPrice;
    private List<Seat> seats;

    public Show(int showId, Movie movie, Hall hall, LocalDateTime showTime, double ticketPrice) {
        this.showId = showId;
        this.movie = movie;
        this.hall = hall;
        this.showTime = (showTime == null) ? LocalDateTime.now().plusHours(2) : showTime;
        this.ticketPrice = Math.max(0.0, ticketPrice);
        this.seats = (hall != null) ? hall.cloneSeatsForShow() : new ArrayList<>();
    }

    public static Show scheduleShow(int showId, Movie movie, Hall hall, LocalDateTime showTime, double ticketPrice) {
        if (movie == null || hall == null) {
            return null;
        }
        return new Show(showId, movie, hall, showTime, ticketPrice);
    }

    public List<Seat> getAvailableSeats() {
        List<Seat> available = new ArrayList<>();
        for (Seat s : seats) {
            if (s != null && !s.isBooked()) {
                available.add(s);
            }
        }
        return available;
    }

    public int getBookedSeatsCount() {
        int count = 0;
        for (Seat s : seats) {
            if (s != null && s.isBooked()) {
                count++;
            }
        }
        return count;
    }

    public String getFormattedShowTime() {
        if (showTime == null) {
            return "";
        }
        return showTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public int getShowId() {
        return showId;
    }

    public void setShowId(int showId) {
        this.showId = showId;
    }

    public Movie getMovie() {
        return movie;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    public Hall getHall() {
        return hall;
    }

    public void setHall(Hall hall) {
        this.hall = hall;
    }

    public LocalDateTime getShowTime() {
        return showTime;
    }

    public void setShowTime(LocalDateTime showTime) {
        this.showTime = showTime;
    }

    public double getTicketPrice() {
        return ticketPrice;
    }

    public void setTicketPrice(double ticketPrice) {
        this.ticketPrice = ticketPrice;
    }

    public List<Seat> getSeats() {
        return seats;
    }

    @Override
    public String toString() {
        String movieName = (movie != null) ? movie.getTitle() : "Show";
        String hallName = (hall != null) ? hall.getHallName() : "Hall";
        return movieName + " | " + hallName + " | " + getFormattedShowTime();
    }
}