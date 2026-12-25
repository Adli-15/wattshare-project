package wattshare.service;

import java.math.BigDecimal;
import java.util.*;

public class MoneyAllocator {

    public Map<Integer, BigDecimal> allocate(BigDecimal total, Map<Integer, BigDecimal> kwhByResident) {
        Map<Integer, BigDecimal> kwh = new TreeMap<>(kwhByResident);
        BigDecimal sumKwh = kwh.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (total.signum() < 0 || sumKwh.signum() <= 0
                || kwh.values().stream().anyMatch(v -> v.signum() < 0)) {
            throw new IllegalArgumentException("Invalid total or kWh");
        }
        BigDecimal totalSen = total.movePointRight(2);
        long leftover = totalSen.longValueExact();

        Map<Integer, Long> sen = new TreeMap<>();
        Map<Integer, BigDecimal> remainders = new HashMap<>();
        for (var entry : kwh.entrySet()) {
            BigDecimal[] parts = totalSen.multiply(entry.getValue()).divideAndRemainder(sumKwh);
            sen.put(entry.getKey(), parts[0].longValueExact());
            remainders.put(entry.getKey(), parts[1]);
            leftover -= parts[0].longValueExact();
        }

        List<Integer> order = new ArrayList<>(sen.keySet()); // ascending ID
        order.sort((a, b) -> remainders.get(b).compareTo(remainders.get(a))); // stable sort
        for (int i = 0; i < leftover; i++) {
            sen.merge(order.get(i), 1L, Long::sum);
        }

        Map<Integer, BigDecimal> result = new TreeMap<>();
        sen.forEach((id, amount) -> result.put(id, BigDecimal.valueOf(amount, 2)));
        return result;
    }
}