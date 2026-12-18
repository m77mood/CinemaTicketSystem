package model;

import java.io.Serializable;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Ticket implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final SecureRandom RND = new SecureRandom();
    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private int ticketId;
    private String ticketCode;
    private Booking booking;
    private TicketStatus status;
    private LocalDateTime issuedAt;
    private LocalDateTime usedAt;

    public Ticket(int ticketId, String ticketCode, Booking booking) {
        this.ticketId = ticketId;
        this.ticketCode = ticketCode;
        this.booking = booking;
        this.status = TicketStatus.VALID;
        this.issuedAt = LocalDateTime.now();
    }

    public static Ticket generateTicket(int ticketId, Booking booking) {
        if (booking == null || booking.getStatus() != BookingStatus.PAID) {
            return null;
        }
        StringBuilder rnd = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            rnd.append(CHARS.charAt(RND.nextInt(CHARS.length())));
        }
        String code = "TKT-" + String.format("%05d", ticketId) + "-" + rnd;
        return new Ticket(ticketId, code, booking);
    }

    public String printTicket() {
        return getPrintableText();
    }

    public String getPrintableText() {
        String formattedIssued = (issuedAt == null)
                ? ""
                : issuedAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String line = "==========================================\n";
        return line
                + "              CINEMA TICKET\n"
                + line
                + row("Ticket Code", ticketCode)
                + row("Booking ID", String.valueOf(booking.getBookingId()))
                + row("Customer", booking.getCustomerName())
                + row("Movie", booking.getMovieTitle())
                + row("Show Time", booking.getShowTimeText())
                + row("Seats", booking.getSeatLabelsSummary())
                + row("Price", String.format(Locale.US, "%.2f EGP", booking.getTotalAmount()))
                + row("Status", status.name())
                + row("Issued At", formattedIssued)
                + line;
    }

    private static String row(String label, String value) {
        return String.format(" %-12s: %s\n", label, value);
    }

    public boolean confirmAttendance() {
        if (status != TicketStatus.VALID || booking == null || booking.getStatus() == BookingStatus.CANCELLED) {
            return false;
        }
        status = TicketStatus.USED;
        usedAt = LocalDateTime.now();
        booking.updateStatus(BookingStatus.USED);
        return true;
    }

    public boolean markAsUsed() {
        return confirmAttendance();
    }

    public void cancel() {
        if (status == TicketStatus.VALID) {
            status = TicketStatus.CANCELLED;
        }
    }

    public int getTicketId() {
        return ticketId;
    }

    public String getTicketCode() {
        return ticketCode;
    }

    public Booking getBooking() {
        return booking;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    public LocalDateTime getUsedAt() {
        return usedAt;
    }

    @Override
    public String toString() {
        return "Ticket{id=" + ticketId + ", code='" + ticketCode + "', status=" + status + "}";
    }
}