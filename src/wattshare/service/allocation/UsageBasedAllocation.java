package wattshare.service.allocation;

import java.math.*;
import java.util.*;

import wattshare.interfaces.AllocationStrategy;

public class UsageBasedAllocation implements AllocationStrategy {
    public Map<Integer, BigDecimal> split(BigDecimal totalKwh, List<Integer> eligible,
            Map<Integer, BigDecimal> usage, Integer ownerId) {
        if (!eligible.containsAll(usage.keySet()))
            throw new IllegalStateException("Usage logged by a resident not in this bill");
        BigDecimal sum = usage.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (sum.signum() == 0 && totalKwh.signum() > 0)
            throw new IllegalStateException("kWh recorded but no usage logged");
        Map<Integer, BigDecimal> result = new TreeMap<>();
        for (Integer id : eligible) {
            result.put(id, sum.signum() == 0 ? BigDecimal.ZERO : totalKwh
                    .multiply(usage.getOrDefault(id, BigDecimal.ZERO))
                    .divide(sum, 10, RoundingMode.HALF_UP));
        }
        return result;
    }
}