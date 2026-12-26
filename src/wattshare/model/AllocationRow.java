package wattshare.model;

import java.math.BigDecimal;

public record AllocationRow(int applianceId, int residentId, String method,
        BigDecimal totalKwh, BigDecimal usageQty, BigDecimal rawKwh) {
}