package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Booking implements Serializable {

    private static final long serialVersionUID = 1L;

    private int bookingId;
    private int customerId;
    private String customerName;
    private int showId;
    private String movieTitle;
    private String showTimeText;
    private LocalDateTime bookingTime;
    private double totalAmount;
    private BookingStatus status;
    private List<BookingSeat> bookingSeats;

    public Booking(int bookingId, LocalDateTime bookingTime, double totalAmount) {
        this(bookingId, 0, "Customer", 0, "Cinema Show", "", new ArrayList<>(), bookingTime, totalAmount);
    }

    public Booking(int bookingId, int showId, String movieTitle, String showTimeText,
                   List<Seat> seats, LocalDateTime bookingTime, double totalAmount) {
        this(bookingId, 0, "Customer", showId, movieTitle, showTimeText, seats, bookingTime, totalAmount);
    }

    public Booking(int bookingId, int customerId, String customerName, int showId,
                   String movieTitle, String showTimeText, List<Seat> seats,
                   LocalDateTime bookingTime, double totalAmount) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.customerName = (customerName == null || customerName.trim().isEmpty()) ? "Customer" : customerName.trim();
        this.showId = showId;
        this.movieTitle = (movieTitle == null || movieTitle.trim().isEmpty()) ? "Cinema Show" : movieTitle.trim();
        this.showTimeText = (showTimeText == null) ? "" : showTimeText.trim();
        this.bookingTime = (bookingTime == null) ? LocalDateTime.now() : bookingTime;
        this.totalAmount = Math.max(0.0, totalAmount);
        this.status = BookingStatus.RESERVED;
        this.bookingSeats = new ArrayList<>();

        if (seats != null && !seats.isEmpty()) {
            double unitPrice = this.totalAmount / seats.size();
            int index = 1;
            for (Seat seat : seats) {
                if (seat != null) {
                    this.bookingSeats.add(new BookingSeat(index++, this, seat, unitPrice));
                }
            }
        }
    }

    public boolean isSeatBooked(Seat seat) {
        if (seat == null) {
            return true;
        }
        return seat.isBooked();
    }

    public boolean isSeatBooked(int seatId) {
        for (BookingSeat bs : bookingSeats) {
            if (bs != null && bs.getSeat() != null && bs.getSeat().getSeatId() == seatId) {
                return bs.isSeatBooked();
            }
        }
        return false;
    }

    public boolean createBooking() {
        for (BookingSeat bs : bookingSeats) {
            if (bs == null || bs.getSeat() == null || bs.isSeatBooked()) {
                return false;
            }
        }
        for (BookingSeat bs : bookingSeats) {
            bs.getSeat().bookSeat();
        }
        this.status = BookingStatus.RESERVED;
        return true;
    }

    public boolean cancelBooking() {
        if (this.status == BookingStatus.CANCELLED || this.status == BookingStatus.USED) {
            return false;
        }
        for (BookingSeat bs : bookingSeats) {
            if (bs != null && bs.getSeat() != null) {
                bs.getSeat().releaseSeat();
            }
        }
        this.status = BookingStatus.CANCELLED;
        return true;
    }

    public void updateStatus(BookingStatus newStatus) {
        if (newStatus != null) {
            this.status = newStatus;
        }
    }

    public List<Seat> getSeats() {
        List<Seat> list = new ArrayList<>();
        for (BookingSeat bs : bookingSeats) {
            if (bs != null && bs.getSeat() != null) {
                list.add(bs.getSeat());
            }
        }
        return list;
    }

    public List<BookingSeat> getBookingSeats() {
        return new ArrayList<>(bookingSeats);
    }

    public String getSeatLabelsSummary() {
        if (bookingSeats == null || bookingSeats.isEmpty()) {
            return "-";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < bookingSeats.size(); i++) {
            Seat seat = bookingSeats.get(i).getSeat();
            if (seat != null) {
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                sb.append(seat.getSeatLabel());
            }
        }
        return sb.length() == 0 ? "-" : sb.toString();
    }

    public String getFormattedBookingTime() {
        if (bookingTime == null) {
            return "";
        }
        return bookingTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public int getShowId() {
        return showId;
    }

    public void setShowId(int showId) {
        this.showId = showId;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }

    public String getShowTimeText() {
        return showTimeText;
    }

    public void setShowTimeText(String showTimeText) {
        this.showTimeText = showTimeText;
    }

    public LocalDateTime getBookingTime() {
        return bookingTime;
    }

    public void setBookingTime(LocalDateTime bookingTime) {
        this.bookingTime = bookingTime;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Booking{id=" + bookingId +
                ", movie='" + movieTitle + '\'' +
                ", seats=" + getSeatLabelsSummary() +
                ", total=" + totalAmount +
                ", status=" + status + "}";
    }
}