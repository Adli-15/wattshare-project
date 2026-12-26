package wattshare.service.allocation;

import java.math.*;
import java.util.*;

import wattshare.interfaces.AllocationStrategy;

public class EqualAllocation implements AllocationStrategy {
    public Map<Integer, BigDecimal> split(BigDecimal totalKwh, List<Integer> eligible,
            Map<Integer, BigDecimal> usage, Integer ownerId) {
        if (eligible.isEmpty()) throw new IllegalStateException("No eligible residents");
        BigDecimal share = totalKwh.divide(BigDecimal.valueOf(eligible.size()), 10, RoundingMode.HALF_UP);
        Map<Integer, BigDecimal> result = new TreeMap<>();
        eligible.forEach(id -> result.put(id, share));
        return result;
    }
}