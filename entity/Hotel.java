package hotelmanagementsystem.entity;

/**
 * Hotel - Data model representing a single hotel guest record.
 */
public class Hotel {

    private String roomId;
    private String guestName;
    private String days;
    private String roomType;

    // Constructor
    public Hotel(String roomId, String guestName, String days, String roomType) {
        this.roomId = roomId;
        this.guestName = guestName;
        this.days = days;
        this.roomType = roomType;
    }

    // Getters
    public String getRoomId() {
        return roomId;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getDays() {
        return days;
    }

    public String getRoomType() {
        return roomType;
    }

    // Setters
    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public void setGuestName(String guestName) {
        this.guestName = guestName;
    }

    public void setDays(String days) {
        this.days = days;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    // Convert object to CSV line
    public String toLine() {
        return roomId + "," + guestName + "," + days + "," + roomType;
    }

    // Create object from CSV line
    public static Hotel fromLine(String line) {

        if (line == null)
            return null;

        String[] data = line.split(",", -1);

        if (data.length != 4)
            return null;

        return new Hotel(data[0], data[1], data[2], data[3]);
    }

    // Convert to JTable row
    public Object[] toRow() {
        return new Object[] {
                roomId,
                guestName,
                days,
                roomType
        };
    }
}