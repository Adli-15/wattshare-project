package wattshare.model;

import java.math.BigDecimal;

public class Appliance extends BaseEntity {
    private final String name, category, allocationMethod, calcMethod, usageUnit;
    private final Integer ownerId;
    private final BigDecimal ratedWattage, dailyKwh, kwhPerUnit;

    public Appliance(String name, String category, Integer ownerId,
            String allocationMethod, String calcMethod, BigDecimal ratedWattage,
            BigDecimal dailyKwh, BigDecimal kwhPerUnit, String usageUnit) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name is required");
        if ("INDIVIDUAL".equals(allocationMethod) != (ownerId != null))
            throw new IllegalArgumentException("Only INDIVIDUAL appliances have an owner");
        this.name = name.trim();
        this.category = category;
        this.ownerId = ownerId;
        this.allocationMethod = allocationMethod;
        this.calcMethod = calcMethod;
        this.ratedWattage = ratedWattage;
        this.dailyKwh = dailyKwh;
        this.kwhPerUnit = kwhPerUnit;
        this.usageUnit = usageUnit;
    }

    public String getName() { return name; }
    public String getCategory() { return category; }
    public Integer getOwnerId() { return ownerId; }
    public String getAllocationMethod() { return allocationMethod; }
    public String getCalcMethod() { return calcMethod; }
    public BigDecimal getRatedWattage() { return ratedWattage; }
    public BigDecimal getDailyKwh() { return dailyKwh; }
    public BigDecimal getKwhPerUnit() { return kwhPerUnit; }
    public String getUsageUnit() { return usageUnit; }

    public String getUnit() {
        if (allocationMethod.equals("INDIVIDUAL"))
            return calcMethod.equals("PER_CYCLE") ? "cycles" : "hours";
        return usageUnit;
    }

    @Override
    public String toString() { return getId() + " " + name; }
}