package model;

import java.io.Serializable;

public class BookingSeat implements Serializable {

    private static final long serialVersionUID = 1L;

    private int bookingSeatId;
    private Booking booking;
    private Seat seat;
    private double price;

    public BookingSeat(Booking booking, Seat seat) {
        this(0, booking, seat, 0.0);
    }

    public BookingSeat(int bookingSeatId, Booking booking, Seat seat, double price) {
        this.bookingSeatId = bookingSeatId;
        this.booking = booking;
        this.seat = seat;
        this.price = Math.max(0.0, price);
    }

    public boolean isSeatBooked() {
        return seat != null && seat.isBooked();
    }

    public int getBookingSeatId() {
        return bookingSeatId;
    }

    public void setBookingSeatId(int bookingSeatId) {
        this.bookingSeatId = bookingSeatId;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public Seat getSeat() {
        return seat;
    }

    public void setSeat(Seat seat) {
        this.seat = seat;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = Math.max(0.0, price);
    }

    @Override
    public String toString() {
        String label = (seat != null) ? seat.getSeatLabel() : "Unknown";
        return "BookingSeat{seat=" + label + ", price=" + price + ", booked=" + isSeatBooked() + "}";
    }
}