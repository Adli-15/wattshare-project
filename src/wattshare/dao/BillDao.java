package wattshare.dao;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import wattshare.model.*;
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
}