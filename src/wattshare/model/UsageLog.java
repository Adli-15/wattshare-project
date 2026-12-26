package wattshare.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class UsageLog extends BaseEntity {
    private final int applianceId, residentId;
    private final LocalDate date;
    private final BigDecimal quantity;

    public UsageLog(int applianceId, int residentId, LocalDate date, BigDecimal quantity) {
        if (date == null || quantity == null || quantity.signum() <= 0)
            throw new IllegalArgumentException("Date and a positive quantity are required");
        this.applianceId = applianceId;
        this.residentId = residentId;
        this.date = date;
        this.quantity = quantity;
    }

    public int getApplianceId() { return applianceId; }
    public int getResidentId() { return residentId; }
    public LocalDate getDate() { return date; }
    public BigDecimal getQuantity() { return quantity; }
}