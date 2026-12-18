package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Payment implements Serializable {

    private static final long serialVersionUID = 1L;

    private int paymentId;
    private Booking booking;
    private double amount;
    private String paymentMethod;
    private String referenceDetails;
    private PaymentStatus status;
    private LocalDateTime paidAt;

    public Payment(int paymentId, Booking booking, double amount) {
        this.paymentId = paymentId;
        this.booking = booking;
        this.amount = Math.max(0.0, amount);
        this.paymentMethod = "";
        this.referenceDetails = "";
        this.status = PaymentStatus.PENDING;
    }

    public boolean processPayment(String method, String details) {
        if (status == PaymentStatus.SUCCESS || status == PaymentStatus.REFUNDED) {
            return false;
        }
        if (booking == null || booking.getStatus() == BookingStatus.CANCELLED || amount <= 0) {
            status = PaymentStatus.FAILED;
            return false;
        }

        String normalizedMethod = (method == null) ? "" : method.trim();
        String rawDetails = (details == null) ? "" : details.trim();
        String compactDetails = rawDetails.replaceAll("[\\s-]", "");

        if (normalizedMethod.isEmpty()) {
            status = PaymentStatus.FAILED;
            return false;
        }

        boolean ok;
        if ("Cash".equalsIgnoreCase(normalizedMethod)) {
            ok = true;
        } else if ("Credit Card".equalsIgnoreCase(normalizedMethod) || "CARD".equalsIgnoreCase(normalizedMethod)) {
            ok = compactDetails.matches("\\d{12,16}") && !compactDetails.startsWith("0000");
        } else if ("Vodafone Cash".equalsIgnoreCase(normalizedMethod) || "WALLET".equalsIgnoreCase(normalizedMethod)) {
            ok = compactDetails.matches("01\\d{9}");
        } else if ("InstaPay".equalsIgnoreCase(normalizedMethod)) {
            ok = rawDetails.length() >= 4;
        } else {
            ok = false;
        }

        this.paymentMethod = normalizedMethod;
        this.referenceDetails = rawDetails;

        if (ok) {
            this.status = PaymentStatus.SUCCESS;
            this.paidAt = LocalDateTime.now();
            this.booking.updateStatus(BookingStatus.PAID);
            return true;
        } else {
            this.status = PaymentStatus.FAILED;
            return false;
        }
    }

    public boolean refund() {
        if (status != PaymentStatus.SUCCESS) {
            return false;
        }
        status = PaymentStatus.REFUNDED;
        return true;
    }

    public boolean refundPayment() {
        return refund();
    }

    public int getPaymentId() {
        return paymentId;
    }

    public Booking getBooking() {
        return booking;
    }

    public double getAmount() {
        return amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getReferenceDetails() {
        return referenceDetails;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public String getFormattedPaidAt() {
        if (paidAt == null) {
            return "";
        }
        return paidAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    @Override
    public String toString() {
        return "Payment{id=" + paymentId + ", amount=" + amount + ", method='" + paymentMethod + "', status=" + status + "}";
    }
}