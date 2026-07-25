package task4_hotelreservation;

public class Room {
    public enum Category {
        STANDARD("Standard Room", 80.00, "1 Queen Bed, Free Wi-Fi, TV, AC"),
        DELUXE("Deluxe Room", 140.00, "1 King Bed, City View, Breakfast, Mini-Bar, AC"),
        SUITE("Executive Suite", 250.00, "King Suite, Ocean View, Spa Bath, Breakfast, Lounge Access"),
        PRESIDENTIAL("Presidential Suite", 500.00, "Penthouse Floor, Private Pool, Butler Service, Full Luxury");

        private final String displayName;
        private final double basePricePerNight;
        private final String amenities;

        Category(String displayName, double basePricePerNight, String amenities) {
            this.displayName = displayName;
            this.basePricePerNight = basePricePerNight;
            this.amenities = amenities;
        }

        public String getDisplayName() { return displayName; }
        public double getBasePricePerNight() { return basePricePerNight; }
        public String getAmenities() { return amenities; }
    }

    private int roomNumber;
    private Category category;
    private boolean isAvailable;

    public Room(int roomNumber, Category category) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.isAvailable = true;
    }

    public int getRoomNumber() { return roomNumber; }
    public Category getCategory() { return category; }
    public double getPricePerNight() { return category.getBasePricePerNight(); }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }
}
