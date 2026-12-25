package wattshare.service.allocation;

import java.math.BigDecimal;
import java.util.*;

public interface AllocationStrategy {
    Map<Integer, BigDecimal> split(BigDecimal totalKwh, List<Integer> eligible,
            Map<Integer, BigDecimal> usage, Integer ownerId);
}