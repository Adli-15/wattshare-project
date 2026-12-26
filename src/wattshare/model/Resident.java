package wattshare.model;

public class Resident extends BaseEntity {
    private String fullName;
    private String roomNumber;

    public Resident(String fullName, String roomNumber) {
        setFullName(fullName);
        this.roomNumber = roomNumber;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank())
            throw new IllegalArgumentException("Name is required");
        this.fullName = fullName.trim();
    }

    public String getFullName() { return fullName; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    

    @Override
    public String toString() { return getId() + " " + fullName; }
}