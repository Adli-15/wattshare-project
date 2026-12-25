package wattshare.model;

public class Resident extends BaseEntity {
    private String fullName;
    private String roomNumber;
    private boolean admin;

    public Resident(String fullName, String roomNumber, boolean admin) {
        setFullName(fullName);
        this.roomNumber = roomNumber;
        this.admin = admin;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank())
            throw new IllegalArgumentException("Name is required");
        this.fullName = fullName.trim();
    }

    public String getFullName() { return fullName; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public boolean isAdmin() { return admin; }
    public void setAdmin(boolean admin) { this.admin = admin; }

    @Override
    public String toString() { return getId() + " " + fullName; }
}