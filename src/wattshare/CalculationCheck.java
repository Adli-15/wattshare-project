package wattshare;

import java.math.BigDecimal;
import java.util.*;
import wattshare.service.allocation.AllocationStrategyFactory;

public class CalculationCheck {
    public static void main(String[] args) {
        System.out.println(AllocationStrategyFactory.of("USAGE_BASED").split(
                new BigDecimal("12"), List.of(1, 2, 3),
                Map.of(1, BigDecimal.valueOf(30), 2, BigDecimal.valueOf(60), 3, BigDecimal.TEN),
                null));
    }
}