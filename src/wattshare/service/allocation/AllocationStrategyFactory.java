package wattshare.service.allocation;

import wattshare.interfaces.AllocationStrategy;

public class AllocationStrategyFactory {
    public static AllocationStrategy of(String method) {
        return switch (method) {
            case "EQUAL" -> new EqualAllocation();
            case "USAGE_BASED" -> new UsageBasedAllocation();
            case "INDIVIDUAL" -> new IndividualAllocation();
            default -> throw new IllegalArgumentException("Unknown method: " + method);
        };
    }
}