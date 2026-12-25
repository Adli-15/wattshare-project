package wattshare.service.energy;

import java.math.BigDecimal;

public class PerCycleCalculator extends EnergyCalculator {
    public PerCycleCalculator(BigDecimal kwhPerCycle) { super(kwhPerCycle); }

    public BigDecimal totalKwh(BigDecimal cycles) {
        return rate.multiply(cycles);
    }
}