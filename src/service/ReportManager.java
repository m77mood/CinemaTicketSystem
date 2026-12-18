package service;

import java.io.Serializable;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import model.Booking;
import model.BookingStatus;
import model.Payment;
import model.PaymentStatus;
import model.Show;
import model.Ticket;
import model.TicketStatus;

public class ReportManager implements Serializable {

    private static final long serialVersionUID = 1L;

    public double getTotalRevenue(List<Payment> payments) {
        if (payments == null) {
            return 0.0;
        }
        return payments.stream()
                .filter(p -> p != null && p.getStatus() == PaymentStatus.SUCCESS)
                .mapToDouble(Payment::getAmount)
                .sum();
    }

    public long getPaidOrUsedBookingsCount(List<Booking> bookings) {
        if (bookings == null) {
            return 0L;
        }
        return bookings.stream()
                .filter(b -> b != null && (b.getStatus() == BookingStatus.PAID || b.getStatus() == BookingStatus.USED))
                .count();
    }

    public String generateRevenueReport(List<Booking> bookings, List<Payment> payments) {
        double totalRevenue = getTotalRevenue(payments);
        double refundedAmount = (payments == null) ? 0.0 : payments.stream()
                .filter(p -> p != null && p.getStatus() == PaymentStatus.REFUNDED)
                .mapToDouble(Payment::getAmount)
                .sum();

        long totalBookings = (bookings == null) ? 0 : bookings.size();
        long activeBookings = getPaidOrUsedBookingsCount(bookings);
        long cancelledBookings = (bookings == null) ? 0 : bookings.stream()
                .filter(b -> b != null && b.getStatus() == BookingStatus.CANCELLED)
                .count();

        int attempts = (payments == null) ? 0 : payments.size();
        long paidCount = (payments == null) ? 0 : payments.stream()
                .filter(p -> p != null && p.getStatus() == PaymentStatus.SUCCESS).count();
        long failedCount = (payments == null) ? 0 : payments.stream()
                .filter(p -> p != null && p.getStatus() == PaymentStatus.FAILED).count();
        double successRate = (attempts == 0) ? 0.0 : (paidCount * 100.0) / attempts;

        Map<String, double[]> methodStats = new LinkedHashMap<>();
        if (payments != null) {
            for (Payment p : payments) {
                if (p == null) {
                    continue;
                }
                double[] stat = methodStats.computeIfAbsent(p.getPaymentMethod(), k -> new double[3]);
                if (p.getStatus() == PaymentStatus.SUCCESS) {
                    stat[0]++;
                    stat[1] += p.getAmount();
                } else if (p.getStatus() == PaymentStatus.FAILED) {
                    stat[2]++;
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== REPORT 1: FINANCIAL & PAYMENTS SUMMARY ===\n");
        sb.append(String.format("Total Confirmed Revenue : %.2f EGP\n", totalRevenue));
        sb.append(String.format("Total Refunded Amount   : %.2f EGP\n", refundedAmount));
        sb.append("Total Bookings          : ").append(totalBookings).append("\n");
        sb.append("Paid / Used Bookings    : ").append(activeBookings).append("\n");
        sb.append("Cancelled Bookings      : ").append(cancelledBookings).append("\n");
        sb.append(String.format("Payment Attempts        : %d (Paid: %d | Failed: %d | Success Rate: %.1f%%)\n",
                attempts, paidCount, failedCount, successRate));
        sb.append("Breakdown by Method     :\n");
        if (methodStats.isEmpty()) {
            sb.append("  - No payments recorded yet.\n");
        } else {
            methodStats.forEach((method, stat) ->
                    sb.append(String.format("  - %s: %.2f EGP (Paid: %d, Failed: %d)\n",
                            method, stat[1], (int) stat[0], (int) stat[2])));
        }
        return sb.toString();
    }

    public String generateMostBookedMoviesReport(List<Booking> bookings) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== REPORT 2: MOST BOOKED MOVIES ===\n");
        if (bookings == null || bookings.isEmpty()) {
            sb.append("No bookings recorded yet.\n");
            return sb.toString();
        }

        Map<String, List<Booking>> grouped = bookings.stream()
                .filter(b -> b != null && b.getStatus() != BookingStatus.CANCELLED)
                .collect(Collectors.groupingBy(Booking::getMovieTitle));

        if (grouped.isEmpty()) {
            sb.append("No active bookings found.\n");
            return sb.toString();
        }

        grouped.entrySet().stream()
                .sorted(Comparator.comparingInt((Map.Entry<String, List<Booking>> e) -> e.getValue().size()).reversed())
                .forEach(entry -> {
                    String title = entry.getKey();
                    List<Booking> list = entry.getValue();
                    int ticketsSold = list.stream().mapToInt(b -> b.getSeats().size()).sum();
                    double movieRevenue = list.stream()
                            .filter(b -> b.getStatus() == BookingStatus.PAID || b.getStatus() == BookingStatus.USED)
                            .mapToDouble(Booking::getTotalAmount)
                            .sum();
                    sb.append(String.format("- %s | Bookings: %d | Seats Sold: %d | Revenue: %.2f EGP\n",
                            title, list.size(), ticketsSold, movieRevenue));
                });

        return sb.toString();
    }

    public String generateOccupancyReport(List<Show> shows) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== REPORT 3: SHOW & HALL OCCUPANCY ===\n");
        if (shows == null || shows.isEmpty()) {
            sb.append("No shows scheduled yet.\n");
            return sb.toString();
        }

        shows.forEach(show -> {
            int totalSeats = show.getSeats().size();
            int bookedSeats = show.getBookedSeatsCount();
            double occupancy = (totalSeats == 0) ? 0.0 : (bookedSeats * 100.0) / totalSeats;
            sb.append(String.format("- Show #%d | %s (%s) | %s | Booked: %d/%d (%.1f%%)\n",
                    show.getShowId(),
                    show.getMovie().getTitle(),
                    show.getHall().getHallName(),
                    show.getFormattedShowTime(),
                    bookedSeats,
                    totalSeats,
                    occupancy));
        });

        return sb.toString();
    }

    public String generateTicketsAttendanceReport(List<Ticket> tickets) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== REPORT 4: TICKETS & ATTENDANCE ===\n");
        if (tickets == null || tickets.isEmpty()) {
            sb.append("No tickets issued yet.\n");
            return sb.toString();
        }

        int valid = 0;
        int used = 0;
        int cancelled = 0;
        for (Ticket t : tickets) {
            if (t == null) {
                continue;
            }
            if (t.getStatus() == TicketStatus.VALID) {
                valid++;
            } else if (t.getStatus() == TicketStatus.USED) {
                used++;
            } else {
                cancelled++;
            }
        }
        double attendanceRate = (valid + used == 0) ? 0.0 : (used * 100.0) / (valid + used);
        sb.append(String.format("Total Issued: %d | Valid: %d | Used: %d | Cancelled: %d | Attendance Rate: %.1f%%\n",
                tickets.size(), valid, used, cancelled, attendanceRate));
        return sb.toString();
    }

    public String generateFullReport(List<Booking> bookings, List<Payment> payments, List<Show> shows) {
        return generateRevenueReport(bookings, payments) + "\n"
                + generateMostBookedMoviesReport(bookings) + "\n"
                + generateOccupancyReport(shows);
    }

    public String generateFullReport(List<Booking> bookings, List<Payment> payments, List<Show> shows, List<Ticket> tickets) {
        return generateFullReport(bookings, payments, shows) + "\n"
                + generateTicketsAttendanceReport(tickets);
    }
}