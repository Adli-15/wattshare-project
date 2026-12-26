package wattshare.dao;

import java.sql.*;
import java.util.*;
import wattshare.model.Appliance;
import wattshare.util.DbConnection;

public class ApplianceDao {

    public List<Appliance> search(String keyword) throws SQLException {
        String sql = "SELECT * FROM appliance WHERE is_active = 1 "
                + "AND LOWER(name) LIKE '%' || LOWER(?) || '%' ORDER BY name";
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
                    a.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    list.add(a);
                }
                return list;
            }
        }
    }

    public void insert(Appliance a) throws SQLException {
        String sql = "INSERT INTO appliance (name, category, owner_id, allocation_method, "
                + "calc_method, rated_wattage, daily_kwh_estimate, kwh_per_unit, usage_unit) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DbConnection.open(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, a);
            ps.executeUpdate();
        }
    }

    public void update(Appliance a) throws SQLException {
        String sql = "UPDATE appliance SET name = ?, category = ?, owner_id = ?, "
                + "allocation_method = ?, calc_method = ?, rated_wattage = ?, "
                + "daily_kwh_estimate = ?, kwh_per_unit = ?, usage_unit = ? "
                + "WHERE appliance_id = ?";
        try (Connection c = DbConnection.open(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, a);
            ps.setInt(10, a.getId());
            ps.executeUpdate();
        }
    }

    public void deactivate(int id) throws SQLException {
        try (Connection c = DbConnection.open(); PreparedStatement ps = c.prepareStatement(
                "UPDATE appliance SET is_active = 0 WHERE appliance_id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void bind(PreparedStatement ps, Appliance a) throws SQLException {
        ps.setString(1, a.getName());
        ps.setString(2, a.getCategory());
        ps.setObject(3, a.getOwnerId(), Types.NUMERIC);
        ps.setString(4, a.getAllocationMethod());
        ps.setString(5, a.getCalcMethod());
        ps.setBigDecimal(6, a.getRatedWattage());
        ps.setBigDecimal(7, a.getDailyKwh());
        ps.setBigDecimal(8, a.getKwhPerUnit());
        ps.setString(9, a.getUsageUnit());
    }
}