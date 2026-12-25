package wattshare.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public class ReconciliationService {

    private static final BigDecimal REVIEW_LIMIT = new BigDecimal("0.15");

    public record Result(Map<Integer, BigDecimal> finalKwh, BigDecimal scaleFactor,
            BigDecimal residualKwh, boolean needsReview) {
    }

    /** rawKwh must include every resident in the bill, even those with 0. */
    public Result reconcile(Map<Integer, BigDecimal> rawKwh, BigDecimal actualKwh) {
        if (rawKwh.isEmpty() || actualKwh.signum() <= 0) {
            throw new IllegalArgumentException("Need residents and a positive actual kWh");
        }
        BigDecimal estimated = rawKwh.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal difference = actualKwh.subtract(estimated);
        boolean scaleDown = difference.signum() < 0;

        BigDecimal factor = scaleDown ? divide(actualKwh, estimated) : BigDecimal.ONE;
        BigDecimal residual = scaleDown ? BigDecimal.ZERO : difference;
        BigDecimal share = divide(residual, BigDecimal.valueOf(rawKwh.size()));

        Map<Integer, BigDecimal> result = new TreeMap<>();
        rawKwh.forEach((id, raw) -> result.put(id,
                scaleDown ? divide(raw.multiply(actualKwh), estimated) : raw.add(share)));

        boolean needsReview = difference.abs().compareTo(actualKwh.multiply(REVIEW_LIMIT)) > 0;
        return new Result(result, factor, residual, needsReview);
    }

    private static BigDecimal divide(BigDecimal a, BigDecimal b) {
        return a.divide(b, 10, RoundingMode.HALF_UP);
    }
}