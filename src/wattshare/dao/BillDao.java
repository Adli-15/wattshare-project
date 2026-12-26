package wattshare.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import wattshare.model.AllocationRow;
import wattshare.model.BillPeriod;
import wattshare.model.Statement;
import wattshare.util.DbConnection;

public class BillDao {

    public BillPeriod find(int id) throws SQLException {
        try (Connection c = DbConnection.open(); PreparedStatement ps = prepare(c,
                "SELECT * FROM bill_period WHERE period_id = ?", id);
                ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) throw new SQLException("No such bill period");
            return new BillPeriod(id, rs.getDate("start_date").toLocalDate(),
                    rs.getDate("end_date").toLocalDate(),
                    rs.getBigDecimal("actual_kwh"), rs.getBigDecimal("total_amount"));
        }
    }

    public List<Integer> residents(int periodId) throws SQLException {
        try (Connection c = DbConnection.open(); PreparedStatement ps = prepare(c,
                "SELECT resident_id FROM bill_summary WHERE period_id = ? ORDER BY 1", periodId);
                ResultSet rs = ps.executeQuery()) {
            List<Integer> list = new ArrayList<>();
            while (rs.next()) list.add(rs.getInt(1));
            return list;
        }
    }

    public Map<Integer, BigDecimal> energyRecords(int periodId) throws SQLException {
        try (Connection c = DbConnection.open(); PreparedStatement ps = prepare(c,
                "SELECT appliance_id, quantity FROM energy_record WHERE period_id = ?", periodId);
                ResultSet rs = ps.executeQuery()) {
            Map<Integer, BigDecimal> map = new HashMap<>();
            while (rs.next()) map.put(rs.getInt(1), rs.getBigDecimal(2));
            return map;
        }
    }

    public void save(int periodId, List<AllocationRow> rows, Map<Integer, BigDecimal> finalKwh,
            Map<Integer, BigDecimal> amounts, BigDecimal factor, BigDecimal residual)
            throws SQLException {
        try (Connection c = DbConnection.open()) {
            c.setAutoCommit(false);
            try {
                if (run(c, "UPDATE bill_period SET status = 'PROCESSING', scale_factor = ?, "
                        + "residual_kwh = ? WHERE period_id = ? AND status <> 'FINALIZED'",
                        factor, residual, periodId) == 0) {
                    throw new SQLException("This period is finalized");
                }
                run(c, "DELETE FROM allocation WHERE period_id = ?", periodId);
                for (AllocationRow r : rows) {
                    run(c, "INSERT INTO allocation VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                            periodId, r.applianceId(), r.residentId(), r.method(), r.totalKwh(),
                            r.usageQty(), r.rawKwh(), r.rawKwh().multiply(factor));
                }
                for (Integer id : amounts.keySet()) {
                    run(c, "UPDATE bill_summary SET final_kwh = ?, amount_due = ? "
                            + "WHERE period_id = ? AND resident_id = ?",
                            finalKwh.get(id), amounts.get(id), periodId, id);
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private PreparedStatement prepare(Connection c, String sql, Object... params)
            throws SQLException {
        PreparedStatement ps = c.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
        return ps;
    }

    private int run(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = prepare(c, sql, params)) {
            return ps.executeUpdate();
        }
    }
    public List<BillPeriod> periods() throws SQLException {
        List<Integer> ids = new ArrayList<>();
        try (Connection c = DbConnection.open();
                PreparedStatement ps = prepare(c, "SELECT period_id FROM bill_period WHERE is_deleted = 0 ORDER BY start_date");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ids.add(rs.getInt(1));
        }
        List<BillPeriod> list = new ArrayList<>();
        for (int id : ids) list.add(find(id));
        return list;
    }

    public void create(LocalDate start, LocalDate end, List<Integer> residentIds) throws SQLException {
        try (Connection c = DbConnection.open()) {
            c.setAutoCommit(false); // closing without commit is avoided by the rollback below
            try {
                try (PreparedStatement ps = prepare(c, "SELECT 1 FROM bill_period WHERE is_deleted = 0 AND start_date <= ? AND end_date >= ?",
                        java.sql.Date.valueOf(end), java.sql.Date.valueOf(start));
                        ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) throw new SQLException("Dates overlap an existing period");
                }
                int id;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO bill_period (start_date, end_date) VALUES (?, ?)",
                        new String[] {"period_id"})) {
                    ps.setDate(1, java.sql.Date.valueOf(start));
                    ps.setDate(2, java.sql.Date.valueOf(end));
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        id = keys.getInt(1);
                    }
                }
                for (int resident : residentIds) {
                    run(c, "INSERT INTO bill_summary (period_id, resident_id) VALUES (?, ?)", id, resident);
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void setBill(int id, BigDecimal kwh, BigDecimal amount) throws SQLException {
        try (Connection c = DbConnection.open()) {
            if (run(c, "UPDATE bill_period SET actual_kwh = ?, total_amount = ?, status = 'OPEN' "
                    + "WHERE period_id = ? AND status <> 'FINALIZED'", kwh, amount, id) == 0)
                throw new SQLException("This period is finalized");
        }
    }

    public void setEnergy(int periodId, int applianceId, BigDecimal quantity) throws SQLException {
        try (Connection c = DbConnection.open()) {
            c.setAutoCommit(false);
            try {
                if (run(c, "UPDATE bill_period SET status = 'OPEN' "
                        + "WHERE period_id = ? AND status <> 'FINALIZED'", periodId) == 0)
                    throw new SQLException("This period is finalized");
                run(c, "MERGE INTO energy_record e "
                        + "USING (SELECT ? a, ? p, ? q FROM dual) s "
                        + "ON (e.appliance_id = s.a AND e.period_id = s.p) "
                        + "WHEN MATCHED THEN UPDATE SET e.quantity = s.q "
                        + "WHEN NOT MATCHED THEN INSERT (appliance_id, period_id, quantity) "
                        + "VALUES (s.a, s.p, s.q)", applianceId, periodId, quantity);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public String status(int id) throws SQLException {
        try (Connection c = DbConnection.open();
                PreparedStatement ps = prepare(c, "SELECT status FROM bill_period WHERE period_id = ?", id);
                ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getString(1);
        }
    }

    public List<String> results(int id) throws SQLException {
        try (Connection c = DbConnection.open(); PreparedStatement ps = prepare(c,
                "SELECT r.full_name, s.final_kwh, s.amount_due FROM bill_summary s "
                + "JOIN resident r ON r.resident_id = s.resident_id "
                + "WHERE s.period_id = ? ORDER BY r.full_name", id);
                ResultSet rs = ps.executeQuery()) {
            List<String> list = new ArrayList<>();
            while (rs.next()) {
                list.add(rs.getBigDecimal(2) == null ? rs.getString(1) + ": not calculated"
                        : String.format("%s: %.2f kWh, RM%.2f", rs.getString(1),
                                rs.getBigDecimal(2), rs.getBigDecimal(3)));
            }
            return list;
        }
    }

    public void markFinalized(int id) throws SQLException {
        try (Connection c = DbConnection.open()) {
            if (run(c, "UPDATE bill_period SET status = 'FINALIZED' "
                    + "WHERE period_id = ? AND status = 'PROCESSING'", id) == 0)
                throw new SQLException("Calculate before finalizing");
        }
    }
    public void delete(int id) throws SQLException {
        try (Connection c = DbConnection.open()) {
            if (run(c, "UPDATE bill_period SET is_deleted = 1 "
                    + "WHERE period_id = ? AND status <> 'FINALIZED'", id) == 0)
                throw new SQLException("Finalized periods cannot be deleted");
        }
    }
    public List<Statement> statements(int periodId) throws SQLException {
        List<Statement> list = new ArrayList<>();
        try (Connection c = DbConnection.open(); PreparedStatement ps = prepare(c,
                "SELECT s.resident_id, r.full_name, s.final_kwh, s.amount_due FROM bill_summary s "
                + "JOIN resident r ON r.resident_id = s.resident_id "
                + "WHERE s.period_id = ? AND s.amount_due IS NOT NULL ORDER BY r.full_name", periodId);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                List<Statement.Line> lines = new ArrayList<>();
                try (PreparedStatement detail = prepare(c,
                        "SELECT a.name, al.method, al.total_kwh, al.adjusted_kwh FROM allocation al "
                        + "JOIN appliance a ON a.appliance_id = al.appliance_id "
                        + "WHERE al.period_id = ? AND al.resident_id = ? ORDER BY a.name",
                        periodId, rs.getInt(1));
                        ResultSet d = detail.executeQuery()) {
                    while (d.next()) lines.add(new Statement.Line(d.getString(1), d.getString(2),
                            d.getBigDecimal(3), d.getBigDecimal(4)));
                }
                list.add(new Statement(rs.getInt(1), rs.getString(2), rs.getBigDecimal(3),
                        rs.getBigDecimal(4), lines));
            }
        }
        return list;
    }
    /** resident -> {estimated kWh, final kWh} */
    public Map<String, BigDecimal[]> comparison(int periodId) throws SQLException {
        try (Connection c = DbConnection.open(); PreparedStatement ps = prepare(c,
                "SELECT r.full_name, SUM(a.raw_kwh), s.final_kwh FROM bill_summary s "
                + "JOIN resident r ON r.resident_id = s.resident_id "
                + "JOIN allocation a ON a.period_id = s.period_id "
                + "AND a.resident_id = s.resident_id "
                + "WHERE s.period_id = ? "
                + "GROUP BY s.resident_id, r.full_name, s.final_kwh ORDER BY r.full_name", periodId);
                ResultSet rs = ps.executeQuery()) {
            Map<String, BigDecimal[]> map = new LinkedHashMap<>();
            while (rs.next()) {
                map.put(rs.getString(1),
                        new BigDecimal[] {rs.getBigDecimal(2), rs.getBigDecimal(3)});
            }
            return map;
        }
    }
    
}