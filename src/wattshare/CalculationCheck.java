package wattshare;

import java.math.BigDecimal;
import java.util.Map;

import wattshare.service.MoneyAllocator;
import wattshare.service.ReconciliationService;

public class CalculationCheck {
    public static void main(String[] args) {
        run("80", "48.00");
        run("52", "31.20");
    }

    private static void run(String kwh, String bill) {
        var raw = Map.of(1, new BigDecimal("35.6"), 2, new BigDecimal("18.2"),
                3, new BigDecimal("11.2"));
        var result = new ReconciliationService().reconcile(raw, new BigDecimal(kwh));
        System.out.println(new MoneyAllocator().allocate(new BigDecimal(bill), result.finalKwh())
                + " review=" + result.needsReview());
    }
}