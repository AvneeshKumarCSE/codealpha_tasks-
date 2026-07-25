package task4_hotelreservation;

import java.time.LocalDate;
import java.util.*;

public class HotelManager {
    private List<Room> rooms;
    private List<Reservation> reservations;
    private PaymentProcessor paymentProcessor;

    public HotelManager() {
        this.rooms = new ArrayList<>();
        this.reservations = new ArrayList<>();
        this.paymentProcessor = new PaymentProcessor();
        loadSampleHotelData();
    }

    private void loadSampleHotelData() {
        // Standard Rooms (101 - 105)
        for (int i = 101; i <= 105; i++) rooms.add(new Room(i, Room.Category.STANDARD));
        // Deluxe Rooms (201 - 205)
        for (int i = 201; i <= 205; i++) rooms.add(new Room(i, Room.Category.DELUXE));
        // Executive Suites (301 - 303)
        for (int i = 301; i <= 303; i++) rooms.add(new Room(i, Room.Category.SUITE));
        // Presidential Suite (401)
        rooms.add(new Room(401, Room.Category.PRESIDENTIAL));

        // Add a sample reservation
        Room sampleRoom = rooms.get(1);
        sampleRoom.setAvailable(false);
        Reservation res = new Reservation("RES-1001", "John Doe", "john@example.com", "+1-555-0199",
                sampleRoom, LocalDate.now(), LocalDate.now().plusDays(3));
        res.markAsPaid("TXN-INIT9988");
        reservations.add(res);
    }

    public List<Room> getAllRooms() { return rooms; }
    public List<Reservation> getAllReservations() { return reservations; }
    public PaymentProcessor getPaymentProcessor() { return paymentProcessor; }

    public List<Room> searchAvailableRooms(Room.Category categoryFilter, Double maxPrice) {
        List<Room> result = new ArrayList<>();
        for (Room room : rooms) {
            if (!room.isAvailable()) continue;
            if (categoryFilter != null && room.getCategory() != categoryFilter) continue;
            if (maxPrice != null && room.getPricePerNight() > maxPrice) continue;
            result.add(room);
        }
        return result;
    }

    public Reservation createReservation(String guestName, String guestEmail, String guestPhone,
                                          Room room, LocalDate checkIn, LocalDate checkOut) {
        if (!room.isAvailable()) return null;

        String bookingId = "RES-" + (1000 + reservations.size() + 1);
        Reservation reservation = new Reservation(bookingId, guestName, guestEmail, guestPhone, room, checkIn, checkOut);
        room.setAvailable(false);
        reservations.add(reservation);
        return reservation;
    }

    public boolean cancelReservation(String bookingId) {
        for (Reservation res : reservations) {
            if (res.getBookingId().equalsIgnoreCase(bookingId)) {
                res.getRoom().setAvailable(true);
                res.markAsRefunded();
                return true;
            }
        }
        return false;
    }

    public Reservation findReservationById(String bookingId) {
        for (Reservation res : reservations) {
            if (res.getBookingId().equalsIgnoreCase(bookingId)) {
                return res;
            }
        }
        return null;
    }
}
