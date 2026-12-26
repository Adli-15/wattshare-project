package wattshare.model;

import java.math.BigDecimal;
import java.util.List;

public record Statement(int residentId, String name, BigDecimal finalKwh,
        BigDecimal amount, List<Line> lines) {

    public record Line(String appliance, String method, BigDecimal totalKwh, BigDecimal share) {
    }
}