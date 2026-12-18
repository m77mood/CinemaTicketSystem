package service;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Admin;
import model.Booking;
import model.BookingStatus;
import model.Customer;
import model.Hall;
import model.Movie;
import model.Payment;
import model.Seat;
import model.Show;
import model.Ticket;
import model.User;
import persistence.FileManager;

public class CinemaSystem implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<User> users;
    private final List<Movie> movies;
    private final List<Hall> halls;
    private final List<Show> shows;
    private final List<Booking> bookings;
    private final List<Payment> payments;
    private final List<Ticket> tickets;
    private final ReportManager reportManager;
    private transient FileManager fileManager;

    public CinemaSystem() {
        this.users = new ArrayList<>();
        this.movies = new ArrayList<>();
        this.halls = new ArrayList<>();
        this.shows = new ArrayList<>();
        this.bookings = new ArrayList<>();
        this.payments = new ArrayList<>();
        this.tickets = new ArrayList<>();
        this.reportManager = new ReportManager();
        this.fileManager = new FileManager();
    }

    public void setFileManager(FileManager fileManager) {
        this.fileManager = (fileManager == null) ? new FileManager() : fileManager;
    }

    public void seedDefaultData() {
        if (!users.isEmpty()) {
            return;
        }
        users.add(new Admin(1, "admin", "admin123", "admin@cinema.com"));
        users.add(new Customer(2, "user", "1234", "user@cinema.com"));

        Hall h1 = new Hall(1, "Hall 1 (IMAX)", 5, 8);
        Hall h2 = new Hall(2, "Hall 2 (Standard)", 5, 8);
        Hall h3 = new Hall(3, "Hall 3 (VIP)", 4, 6);
        halls.add(h1);
        halls.add(h2);
        halls.add(h3);

        Movie m1 = new Movie(1, "Interstellar", "Sci-Fi", 169, 8.7, "Explorers travel through a wormhole in space.");
        Movie m2 = new Movie(2, "Dune: Part Two", "Sci-Fi / Adventure", 166, 8.6, "Paul Atreides unites with the Fremen on Arrakis.");
        Movie m3 = new Movie(3, "The Dark Knight", "Action / Crime", 152, 9.0, "Batman faces the Joker in Gotham City.");
        movies.add(m1);
        movies.add(m2);
        movies.add(m3);

        LocalDateTime base = LocalDateTime.now().plusDays(1).withHour(20).withMinute(0).withSecond(0).withNano(0);
        shows.add(new Show(101, m1, h1, base, 180.0));
        shows.add(new Show(102, m2, h2, base.plusHours(2), 150.0));
        shows.add(new Show(103, m3, h3, base.plusDays(1).withHour(19), 200.0));
        saveData();
    }

    public User login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        for (User u : users) {
            if (u != null && u.login(username.trim(), password)) {
                return u;
            }
        }
        return null;
    }

    public Customer registerCustomer(String username, String password, String email) {
        int nextId = users.stream().mapToInt(User::getUserId).max().orElse(0) + 1;
        Customer customer = new Customer(nextId, username, password, email);
        users.add(customer);
        saveData();
        return customer;
    }

    public boolean manageMovies(String action, Movie movie) {
        if ("ADD".equalsIgnoreCase(action)) {
            boolean ok = Movie.addMovie(movies, movie);
            if (ok) {
                saveData();
            }
            return ok;
        } else if ("DELETE".equalsIgnoreCase(action) && movie != null) {
            boolean ok = Movie.deleteMovie(movies, movie.getMovieId());
            if (ok) {
                shows.removeIf(s -> s.getMovie() != null && s.getMovie().getMovieId() == movie.getMovieId());
                saveData();
            }
            return ok;
        }
        return false;
    }

    public boolean addMovie(String title, String genre, int duration, double rating, String description) {
        int nextId = movies.stream().mapToInt(Movie::getMovieId).max().orElse(0) + 1;
        Movie movie = new Movie(nextId, title, genre, duration, rating, description);
        return manageMovies("ADD", movie);
    }

    public boolean updateMovie(int movieId, String title, String genre, int duration, double rating, String description) {
        for (Movie m : movies) {
            if (m.getMovieId() == movieId) {
                boolean ok = m.updateMovie(title, genre, duration, rating, description);
                if (ok) {
                    saveData();
                }
                return ok;
            }
        }
        return false;
    }

    public boolean deleteMovie(int movieId) {
        boolean ok = Movie.deleteMovie(movies, movieId);
        if (ok) {
            shows.removeIf(s -> s.getMovie() != null && s.getMovie().getMovieId() == movieId);
            saveData();
        }
        return ok;
    }

    public List<Movie> searchMovies(String keyword) {
        return Movie.searchMovie(movies, keyword);
    }

    public boolean manageHalls(String action, Hall hall) {
        if ("ADD".equalsIgnoreCase(action) && hall != null) {
            for (Hall h : halls) {
                if (h.getHallName().equalsIgnoreCase(hall.getHallName())) {
                    return false;
                }
            }
            halls.add(hall);
            saveData();
            return true;
        } else if ("DELETE".equalsIgnoreCase(action) && hall != null) {
            boolean ok = halls.removeIf(h -> h.getHallId() == hall.getHallId());
            if (ok) {
                shows.removeIf(s -> s.getHall() != null && s.getHall().getHallId() == hall.getHallId());
                saveData();
            }
            return ok;
        }
        return false;
    }

    public Hall addHall(String hallName, int rows, int seatsPerRow) {
        int nextId = halls.stream().mapToInt(Hall::getHallId).max().orElse(0) + 1;
        Hall hall = new Hall(nextId, hallName, rows, seatsPerRow);
        if (manageHalls("ADD", hall)) {
            return hall;
        }
        return null;
    }

    public boolean manageShows(String action, Show show) {
        if ("ADD".equalsIgnoreCase(action) && show != null) {
            shows.add(show);
            saveData();
            return true;
        } else if ("DELETE".equalsIgnoreCase(action) && show != null) {
            boolean ok = shows.removeIf(s -> s.getShowId() == show.getShowId());
            if (ok) {
                saveData();
            }
            return ok;
        }
        return false;
    }

    public Show scheduleShow(Movie movie, Hall hall, LocalDateTime showTime, double ticketPrice) {
        int nextId = shows.stream().mapToInt(Show::getShowId).max().orElse(100) + 1;
        Show show = Show.scheduleShow(nextId, movie, hall, showTime, ticketPrice);
        if (show != null && manageShows("ADD", show)) {
            return show;
        }
        return null;
    }

    public Booking manageBookings(Customer customer, Show show, List<Seat> selectedSeats) {
        if (customer == null || show == null || selectedSeats == null || selectedSeats.isEmpty()) {
            return null;
        }
        int nextId = bookings.stream().mapToInt(Booking::getBookingId).max().orElse(1000) + 1;
        double total = show.getTicketPrice() * selectedSeats.size();
        Booking booking = new Booking(
                nextId,
                customer.getUserId(),
                customer.getUsername(),
                show.getShowId(),
                show.getMovie().getTitle(),
                show.getFormattedShowTime(),
                selectedSeats,
                LocalDateTime.now(),
                total
        );
        if (!booking.createBooking()) {
            return null;
        }
        bookings.add(booking);
        saveData();
        return booking;
    }

    public boolean cancelBooking(int bookingId) {
        for (Booking b : bookings) {
            if (b.getBookingId() == bookingId) {
                boolean wasPaid = (b.getStatus() == BookingStatus.PAID);
                if (!b.cancelBooking()) {
                    return false;
                }
                if (wasPaid) {
                    for (Payment p : payments) {
                        if (p.getBooking() != null && p.getBooking().getBookingId() == bookingId) {
                            p.refundPayment();
                        }
                    }
                }
                saveData();
                return true;
            }
        }
        return false;
    }

    public Ticket managePayments(Booking booking, String paymentMethod, String referenceDetails) {
        if (booking == null) {
            return null;
        }
        int nextPayId = payments.stream().mapToInt(Payment::getPaymentId).max().orElse(5000) + 1;
        Payment payment = new Payment(nextPayId, booking, booking.getTotalAmount());
        if (!payment.processPayment(paymentMethod, referenceDetails)) {
            payments.add(payment);
            saveData();
            return null;
        }
        payments.add(payment);

        int nextTicketId = tickets.stream().mapToInt(Ticket::getTicketId).max().orElse(9000) + 1;
        Ticket ticket = Ticket.generateTicket(nextTicketId, booking);
        if (ticket != null) {
            tickets.add(ticket);
        }
        saveData();
        return ticket;
    }

    public Ticket findTicketForBooking(int bookingId) {
        for (Ticket t : tickets) {
            if (t.getBooking() != null && t.getBooking().getBookingId() == bookingId) {
                return t;
            }
        }
        return null;
    }

    public boolean markTicketAsUsed(String codeOrBookingId) {
        if (codeOrBookingId == null || codeOrBookingId.trim().isEmpty()) {
            return false;
        }
        String query = codeOrBookingId.trim();
        for (Ticket t : tickets) {
            boolean matchesCode = t.getTicketCode().equalsIgnoreCase(query);
            boolean matchesId = t.getBooking() != null && String.valueOf(t.getBooking().getBookingId()).equals(query);
            if (matchesCode || matchesId) {
                boolean ok = t.markAsUsed();
                if (ok) {
                    saveData();
                }
                return ok;
            }
        }
        return false;
    }

    public List<Booking> getBookingsForCustomer(int customerId) {
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getCustomerId() == customerId) {
                result.add(b);
            }
        }
        return result;
    }

    public void saveData() {
        if (fileManager == null) {
            fileManager = new FileManager();
        }
        fileManager.saveData(this);
    }

    public void updateData() {
        if (fileManager == null) {
            fileManager = new FileManager();
        }
        fileManager.updateData(this);
    }

    public CinemaSystem loadData() {
        if (fileManager == null) {
            fileManager = new FileManager();
        }
        return fileManager.loadData();
    }

    public List<User> getUsers() {
        return users;
    }

    public List<Movie> getMovies() {
        return movies;
    }

    public List<Hall> getHalls() {
        return halls;
    }

    public List<Show> getShows() {
        return shows;
    }

    public List<Booking> getBookings() {
        return bookings;
    }

    public List<Payment> getPayments() {
        return payments;
    }

    public List<Ticket> getTickets() {
        return tickets;
    }

    public ReportManager getReportManager() {
        return reportManager;
    }
}