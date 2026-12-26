package wattshare.dao;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import wattshare.model.UsageLog;
import wattshare.util.DbConnection;

public class UsageLogDao {

    private static final String OPEN_DATE = "NOT EXISTS (SELECT 1 FROM bill_period p "
            + "WHERE p.status = 'FINALIZED' AND %s BETWEEN p.start_date AND p.end_date)";

    /** Search by resident or appliance name within a date range. */
    public List<UsageLog> search(String keyword, LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT u.* FROM usage_log u "
                + "JOIN resident r ON r.resident_id = u.resident_id "
                + "JOIN appliance a ON a.appliance_id = u.appliance_id "
                + "WHERE u.is_deleted = 0 AND u.usage_date BETWEEN ? AND ? "
                + "AND LOWER(r.full_name || ' ' || a.name) LIKE '%' || LOWER(?) || '%' "
                + "ORDER BY u.usage_date, u.log_id";
        try (Connection c = DbConnection.open(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(from));
            ps.setDate(2, java.sql.Date.valueOf(to));
            ps.setString(3, keyword);
            try (ResultSet rs = ps.executeQuery()) {
                List<UsageLog> list = new ArrayList<>();
                while (rs.next()) {
                    UsageLog log = new UsageLog(rs.getInt("appliance_id"), rs.getInt("resident_id"),
                            rs.getDate("usage_date").toLocalDate(), rs.getBigDecimal("quantity"));
                    log.setId(rs.getInt("log_id"));
                    list.add(log);
                }
                return list;
            }
        }
    }

    public void insert(UsageLog log) throws SQLException {
        String sql = "INSERT INTO usage_log (appliance_id, resident_id, usage_date, quantity) "
                + "SELECT appliance_id, ?, ?, ? FROM appliance WHERE appliance_id = ? "
                + "AND allocation_method = 'USAGE_BASED' AND is_active = 1 AND "
                + OPEN_DATE.formatted("?");
        java.sql.Date date = java.sql.Date.valueOf(log.getDate());
        change(sql, log.getResidentId(), date, log.getQuantity(), log.getApplianceId(), date);
    }

    public void update(int logId, LocalDate newDate, BigDecimal quantity) throws SQLException {
        String sql = "UPDATE usage_log u SET usage_date = ?, quantity = ? "
                + "WHERE log_id = ? AND is_deleted = 0 AND " + OPEN_DATE.formatted("u.usage_date")
                + " AND " + OPEN_DATE.formatted("?");
        java.sql.Date date = java.sql.Date.valueOf(newDate);
        change(sql, date, quantity, logId, date);
    }

    public void softDelete(int logId) throws SQLException {
        change("UPDATE usage_log u SET is_deleted = 1 WHERE log_id = ? AND "
                + OPEN_DATE.formatted("u.usage_date"), logId);
    }

    /** appliance ID -> (resident ID -> total quantity) */
    public Map<Integer, Map<Integer, BigDecimal>> totals(LocalDate from, LocalDate to)
            throws SQLException {
        String sql = "SELECT appliance_id, resident_id, SUM(quantity) FROM usage_log "
                + "WHERE is_deleted = 0 AND usage_date BETWEEN ? AND ? "
                + "GROUP BY appliance_id, resident_id";
        try (Connection c = DbConnection.open(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(from));
            ps.setDate(2, java.sql.Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                Map<Integer, Map<Integer, BigDecimal>> result = new TreeMap<>();
                while (rs.next()) {
                    result.computeIfAbsent(rs.getInt(1), k -> new TreeMap<>())
                            .put(rs.getInt(2), rs.getBigDecimal(3));
                }
                return result;
            }
        }
    }

    private void change(String sql, Object... params) throws SQLException {
        try (Connection c = DbConnection.open(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            if (ps.executeUpdate() == 0)
                throw new SQLException("Not saved: record not allowed or month is finalized");
        }
    }
}