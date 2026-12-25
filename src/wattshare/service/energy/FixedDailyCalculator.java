package wattshare.service.energy;

import java.math.BigDecimal;

public class FixedDailyCalculator extends EnergyCalculator {
    public FixedDailyCalculator(BigDecimal kwhPerDay) { super(kwhPerDay); }

    public BigDecimal totalKwh(BigDecimal days) {
        return rate.multiply(days);
    }
}