package wattshare.model;

import java.time.LocalDateTime;

public abstract class BaseEntity {
    private int id;
    private boolean active = true;
    private LocalDateTime createdAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getStatus() { return active ? "Active" : "Inactive"; }
}