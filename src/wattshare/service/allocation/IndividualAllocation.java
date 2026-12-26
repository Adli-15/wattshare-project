package wattshare.service.allocation;

import java.math.BigDecimal;
import java.util.*;

import wattshare.interfaces.AllocationStrategy;

public class IndividualAllocation implements AllocationStrategy {
    public Map<Integer, BigDecimal> split(BigDecimal totalKwh, List<Integer> eligible,
            Map<Integer, BigDecimal> usage, Integer ownerId) {
        if (ownerId == null || !eligible.contains(ownerId))
            throw new IllegalStateException("Owner is not in this bill");
        Map<Integer, BigDecimal> result = new TreeMap<>();
        eligible.forEach(id -> result.put(id, id.equals(ownerId) ? totalKwh : BigDecimal.ZERO));
        return result;
    }
}