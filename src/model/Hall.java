package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Hall implements Serializable {

    private static final long serialVersionUID = 1L;

    private int hallId;
    private String hallName;
    private int capacity;
    private int rows;
    private int seatsPerRow;
    private final List<Seat> seats = new ArrayList<>();

    public Hall(int hallId, String hallName, int capacity) {
        validateName(hallName);
        validateCapacity(capacity);
        this.hallId = hallId;
        this.hallName = hallName.trim();
        this.capacity = capacity;
        this.seatsPerRow = Math.min(10, capacity);
        this.rows = Math.max(1, (int) Math.ceil(capacity / (double) this.seatsPerRow));
    }

    public Hall(int hallId, String hallName, int rows, int seatsPerRow) {
        validateName(hallName);
        if (rows <= 0 || seatsPerRow <= 0) {
            throw new IllegalArgumentException("Rows and seats per row must be greater than zero.");
        }
        this.hallId = hallId;
        this.hallName = hallName.trim();
        this.rows = rows;
        this.seatsPerRow = seatsPerRow;
        this.capacity = rows * seatsPerRow;
        generateSeats(rows, seatsPerRow);
    }

    public void addSeat(Seat seat) {
        if (seat == null) {
            throw new IllegalArgumentException("Seat cannot be null.");
        }
        if (seats.size() >= capacity) {
            throw new IllegalStateException("Hall is full: capacity is " + capacity + " seats.");
        }
        for (Seat s : seats) {
            if (s.getSeatNumber().equalsIgnoreCase(seat.getSeatNumber())) {
                throw new IllegalStateException("Seat " + seat.getSeatNumber() + " already exists in this hall.");
            }
        }
        seats.add(seat);
    }

    public void generateSeats(int rows, int seatsPerRow) {
        clearSeats();
        this.rows = rows;
        this.seatsPerRow = seatsPerRow;
        this.capacity = rows * seatsPerRow;
        int seatId = 1;
        for (int r = 0; r < rows; r++) {
            String rowPrefix = rowLabel(r);
            String type = (r == rows - 1 && rows >= 3) ? "VIP" : "Standard";
            for (int c = 1; c <= seatsPerRow; c++) {
                addSeat(new Seat(seatId++, rowPrefix + c, type));
            }
        }
    }

    private static String rowLabel(int index) {
        StringBuilder sb = new StringBuilder();
        int n = index;
        do {
            sb.insert(0, (char) ('A' + n % 26));
            n = n / 26 - 1;
        } while (n >= 0);
        return sb.toString();
    }

    public List<Seat> getSeats() {
        return Collections.unmodifiableList(seats);
    }

    public int getCapacity() {
        return capacity;
    }

    public int getHallId() {
        return hallId;
    }

    public String getHallName() {
        return hallName;
    }

    public void setHallName(String hallName) {
        validateName(hallName);
        this.hallName = hallName.trim();
    }

    public void setCapacity(int capacity) {
        validateCapacity(capacity);
        if (capacity < seats.size()) {
            throw new IllegalStateException(
                    "New capacity (" + capacity + ") is smaller than the number of existing seats (" + seats.size() + ").");
        }
        this.capacity = capacity;
    }

    public int getRows() {
        return rows;
    }

    public int getSeatsPerRow() {
        return seatsPerRow;
    }

    public void clearSeats() {
        seats.clear();
    }

    private static void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Hall name cannot be empty.");
        }
    }

    private static void validateCapacity(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than zero.");
        }
    }
    
    public List<Seat> cloneSeatsForShow() {
        List<Seat> copy = new ArrayList<>();
        for (Seat s : seats) {
            copy.add(new Seat(s));
        }
        return copy;
    }

    @Override
    public String toString() {
        return hallName + " (" + capacity + " seats)";
    }
}