package model;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Customer extends User{
    private static final long serialVersionUID = 1L;
    private static int nextBookingId = 1;

    private List<Booking> bookings;

    public Customer(int userId, String username, String password, String email){
        super(userId, username, password, email);
        this.bookings = new ArrayList<>();
    }

    @Override
    public String  getRole(){
        return "Customer";
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        for (Booking b : bookings) {
            if (b != null && b.getBookingId() >= nextBookingId) {
                nextBookingId = b.getBookingId() + 1;
            }
        }
    }

    private int generateBookingId() {
        int maxId = 0;
        for (Booking b : bookings) {
            if (b != null && b.getBookingId() > maxId) {
                maxId = b.getBookingId();
            }
        }
        int id = Math.max(nextBookingId, maxId + 1);
        nextBookingId = id + 1;
        return id;
    }

    public Booking bookTicket(Show show, List<Seat> selectedSeats){
        if (show == null || selectedSeats == null || selectedSeats.isEmpty()) {
            return null;
        }
        List<Seat> available = viewAvailableSeats(show);
        Set<Integer> availableIds = new HashSet<>();
        for (Seat seat : available) {
            if (seat != null) {
                availableIds.add(seat.getSeatId());
            }
        }
        Set<Integer> requestedIds = new HashSet<>();
        for (Seat seat : selectedSeats) {
            if (seat == null || !availableIds.contains(seat.getSeatId())) {
                return null;
            }
            if (!requestedIds.add(seat.getSeatId())) {
                return null;
            }
        }
        double totalAmount = show.getTicketPrice() * selectedSeats.size();
        Booking booking = new Booking(generateBookingId(), LocalDateTime.now(), totalAmount);
        booking.createBooking();
        bookings.add(booking);
        return booking;
    }

    public void cancelBooking(int bookingId){
        for (Booking b : bookings) {
            if (b.getBookingId() == bookingId) {
                if (b.getStatus() != BookingStatus.CANCELLED && b.getStatus() != BookingStatus.USED) {
                    b.cancelBooking();
                    b.updateStatus(BookingStatus.CANCELLED);
                }
                return;
            }
        }
    }

    public List<Seat> viewAvailableSeats(Show show){
        if (show == null) {
            return new ArrayList<>();
        }
        List<Seat> available = show.getAvailableSeats();
        return (available == null) ? new ArrayList<>() : new ArrayList<>(available);
    }

    public List<Booking> viewBookings() {
        return new ArrayList<>(bookings);
    }
}
