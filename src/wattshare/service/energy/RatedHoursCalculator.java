package wattshare.service.energy;

import java.math.BigDecimal;

public class RatedHoursCalculator extends EnergyCalculator {
    public RatedHoursCalculator(BigDecimal watts) { super(watts); }

    public BigDecimal totalKwh(BigDecimal hours) {
        return rate.multiply(hours).movePointLeft(3);
    }
}