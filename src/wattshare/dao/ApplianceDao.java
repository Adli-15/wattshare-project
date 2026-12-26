package wattshare.dao;

import java.sql.*;
import java.util.*;
import wattshare.model.Appliance;
import wattshare.util.DbConnection;

public class ApplianceDao {

    public List<Appliance> search(String keyword) throws SQLException {
        return find(keyword, "is_active = 1 AND ");
    }

    public List<Appliance> searchAll(String keyword) throws SQLException {
        return find(keyword, "");
    }

    private List<Appliance> find(String keyword, String filter) throws SQLException {
        String sql = "SELECT * FROM appliance WHERE " + filter
                + "LOWER(name) LIKE '%' || LOWER(?) || '%' ORDER BY is_active DESC, name";
        try (Connection c = DbConnection.open(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, keyword);
            try (ResultSet rs = ps.executeQuery()) {
                List<Appliance> list = new ArrayList<>();
                while (rs.next()) {
                    Appliance a = new Appliance(rs.getString("name"), rs.getString("category"),
                            rs.getObject("owner_id", Integer.class),
                            rs.getString("allocation_method"), rs.getString("calc_method"),
                            rs.getBigDecimal("rated_wattage"),
                            rs.getBigDecimal("daily_kwh_estimate"),
                            rs.getBigDecimal("kwh_per_unit"), rs.getString("usage_unit"));
                    a.setId(rs.getInt("appliance_id"));
                    a.setActive(rs.getInt("is_active") == 1);
                    a.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    list.add(a);
                }
                return list;
            }
        }
    }

    public void insert(Appliance a) throws SQLException {
        execute("INSERT INTO appliance (name, category, owner_id, allocation_method, "
                + "calc_method, rated_wattage, daily_kwh_estimate, kwh_per_unit, usage_unit) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                a.getName(), a.getCategory(), a.getOwnerId(), a.getAllocationMethod(),
                a.getCalcMethod(), a.getRatedWattage(), a.getDailyKwh(),
                a.getKwhPerUnit(), a.getUsageUnit());
    }

    public void update(Appliance a) throws SQLException {
        execute("UPDATE appliance SET name = ?, category = ?, owner_id = ?, "
                + "allocation_method = ?, calc_method = ?, rated_wattage = ?, "
                + "daily_kwh_estimate = ?, kwh_per_unit = ?, usage_unit = ? "
                + "WHERE appliance_id = ?",
                a.getName(), a.getCategory(), a.getOwnerId(), a.getAllocationMethod(),
                a.getCalcMethod(), a.getRatedWattage(), a.getDailyKwh(),
                a.getKwhPerUnit(), a.getUsageUnit(), a.getId());
    }

    public void deactivate(int id) throws SQLException {
        execute("UPDATE appliance SET is_active = 0 WHERE appliance_id = ?", id);
    }

    public void activate(int id) throws SQLException {
        execute("UPDATE appliance SET is_active = 1 WHERE appliance_id = ?", id);
    }

    private void execute(String sql, Object... values) throws SQLException {
        try (Connection c = DbConnection.open(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) ps.setObject(i + 1, values[i]);
            ps.executeUpdate();
        }
    }
}