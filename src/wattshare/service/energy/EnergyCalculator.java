package wattshare.service.energy;

import java.math.BigDecimal;

public abstract class EnergyCalculator {
    protected final BigDecimal rate; // watts, kWh per day, or kWh per cycle

    protected EnergyCalculator(BigDecimal rate) {
        if (rate == null || rate.signum() <= 0)
            throw new IllegalArgumentException("Rate must be positive");
        this.rate = rate;
    }

    public abstract BigDecimal totalKwh(BigDecimal quantity);
}