package task4_hotelreservation;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Reservation {
    public enum PaymentStatus { PENDING, PAID, REFUNDED }

    private String bookingId;
    private String guestName;
    private String guestEmail;
    private String guestPhone;
    private Room room;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private double totalCost;
    private PaymentStatus paymentStatus;
    private String paymentReference;

    public Reservation(String bookingId, String guestName, String guestEmail, String guestPhone, Room room, LocalDate checkInDate, LocalDate checkOutDate) {
        this.bookingId = bookingId;
        this.guestName = guestName;
        this.guestEmail = guestEmail;
        this.guestPhone = guestPhone;
        this.room = room;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        long nights = Math.max(1, ChronoUnit.DAYS.between(checkInDate, checkOutDate));
        this.totalCost = room.getPricePerNight() * nights;
        this.paymentStatus = PaymentStatus.PENDING;
        this.paymentReference = "N/A";
    }

    public String getBookingId() { return bookingId; }
    public String getGuestName() { return guestName; }
    public String getGuestEmail() { return guestEmail; }
    public String getGuestPhone() { return guestPhone; }
    public Room getRoom() { return room; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public double getTotalCost() { return totalCost; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public String getPaymentReference() { return paymentReference; }

    public long getNights() {
        return Math.max(1, ChronoUnit.DAYS.between(checkInDate, checkOutDate));
    }

    public void markAsPaid(String paymentReference) {
        this.paymentStatus = PaymentStatus.PAID;
        this.paymentReference = paymentReference;
    }

    public void markAsRefunded() {
        this.paymentStatus = PaymentStatus.REFUNDED;
    }
}
