package wattshare.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.temporal.ChronoUnit;
import java.util.*;
import wattshare.dao.*;
import wattshare.exception.BillingException;
import wattshare.model.*;
import wattshare.service.allocation.AllocationStrategyFactory;
import wattshare.service.energy.*;

public class BillingService {
    private final BillDao bills = new BillDao();

    public record Outcome(Map<Integer, BigDecimal> amounts, boolean needsReview) {
    }

    public Outcome calculate(int periodId) throws SQLException {
        BillPeriod period = bills.find(periodId);
        if (period.actualKwh() == null || period.totalAmount() == null)
            throw new BillingException("Enter the TNB kWh and amount first");

        List<Integer> residents = bills.residents(periodId);
        List<Appliance> appliances = new ApplianceDao().search("");
        var usage = new UsageLogDao().totals(period.start(), period.end());
        var machine = bills.energyRecords(periodId);

        Set<Integer> used = new HashSet<>(usage.keySet());
        used.addAll(machine.keySet());
        appliances.forEach(a -> used.remove(a.getId()));
        if (!used.isEmpty())
            throw new BillingException("Inactive appliances have data: " + used);

        Map<Integer, BigDecimal> raw = new TreeMap<>();
        residents.forEach(id -> raw.put(id, BigDecimal.ZERO));
        List<AllocationRow> rows = new ArrayList<>();

        for (Appliance a : appliances) {
            boolean usageBased = a.getAllocationMethod().equals("USAGE_BASED");
            boolean individual = a.getAllocationMethod().equals("INDIVIDUAL");
            Map<Integer, BigDecimal> logs = usageBased || individual
                    ? usage.getOrDefault(a.getId(), Map.of()) : Map.of();

            BigDecimal quantity;
            if (a.getCalcMethod().equals("FIXED_DAILY")) {
                quantity = BigDecimal.valueOf(
                        ChronoUnit.DAYS.between(period.start(), period.end()) + 1);
            } else if (a.getCalcMethod().equals("PER_CYCLE") && usageBased) {
                quantity = logs.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            } else if (individual && logs.containsKey(a.getOwnerId())) {
                quantity = logs.get(a.getOwnerId()); // owner's logs override typed figure
            } else {
                quantity = machine.get(a.getId());
                if (quantity == null)
                    throw new BillingException("Missing hours/cycles for " + a.getName());
            }

            EnergyCalculator calculator = switch (a.getCalcMethod()) {
                case "RATED_HOURS" -> new RatedHoursCalculator(a.getRatedWattage());
                case "FIXED_DAILY" -> new FixedDailyCalculator(a.getDailyKwh());
                default -> new PerCycleCalculator(a.getKwhPerUnit());
            };
            BigDecimal total = calculator.totalKwh(quantity);

            AllocationStrategyFactory.of(a.getAllocationMethod())
                    .split(total, residents, logs, a.getOwnerId())
                    .forEach((id, kwh) -> {
                        raw.merge(id, kwh, BigDecimal::add);
                        rows.add(new AllocationRow(a.getId(), id, a.getAllocationMethod(),
                                total, logs.get(id), kwh));
                    });
        }

        var result = new ReconciliationService().reconcile(raw, period.actualKwh());
        var amounts = new MoneyAllocator().allocate(period.totalAmount(), result.finalKwh());
        bills.save(periodId, rows, result.finalKwh(), amounts,
                result.scaleFactor(), result.residualKwh());
        return new Outcome(amounts, result.needsReview());
    }
}