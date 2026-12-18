package model;

import java.io.Serializable;

public class Seat implements Serializable {

    private static final long serialVersionUID = 1L;

    private int seatId;
    private String seatNumber;
    private String seatType;
    private boolean booked;

    public Seat(int seatId, String seatNumber, String seatType) {
        if (seatNumber == null || seatNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Seat number cannot be empty.");
        }
        if (seatType == null || seatType.trim().isEmpty()) {
            throw new IllegalArgumentException("Seat type cannot be empty.");
        }
        this.seatId = seatId;
        this.seatNumber = seatNumber.trim();
        this.seatType = seatType.trim();
        this.booked = false;
    }

    public Seat(Seat other) {
        this(other.seatId, other.seatNumber, other.seatType);
        this.booked = other.booked;
    }

    public int getSeatId() {
        return seatId;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        if (seatNumber == null || seatNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Seat number cannot be empty.");
        }
        this.seatNumber = seatNumber.trim();
    }

    public String getSeatLabel() {
        return seatNumber;
    }

    public String getSeatType() {
        return seatType;
    }

    public void setSeatType(String seatType) {
        if (seatType == null || seatType.trim().isEmpty()) {
            throw new IllegalArgumentException("Seat type cannot be empty.");
        }
        this.seatType = seatType.trim();
    }

    public boolean isBooked() {
        return booked;
    }

    public void bookSeat() {
        this.booked = true;
    }

    public void releaseSeat() {
        this.booked = false;
    }

    public String getSeatDetails() {
        return "Seat ID: " + seatId + " | Number: " + seatNumber + " | Type: " + seatType
                + " | Status: " + (booked ? "Booked" : "Available");
    }

    @Override
    public String toString() {
        return getSeatDetails();
    }
}