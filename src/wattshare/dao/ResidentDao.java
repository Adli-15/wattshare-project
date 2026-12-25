package wattshare.dao;

import java.sql.*;
import java.util.*;
import wattshare.model.Resident;
import wattshare.util.DbConnection;

public class ResidentDao {

    /** Active residents whose name contains the keyword. Use "" for all. */
    public List<Resident> search(String keyword) throws SQLException {
        String sql = "SELECT * FROM resident WHERE is_active = 1 "
                + "AND LOWER(full_name) LIKE '%' || LOWER(?) || '%' ORDER BY full_name";
        try (Connection c = DbConnection.open(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, keyword);
            try (ResultSet rs = ps.executeQuery()) {
                List<Resident> list = new ArrayList<>();
                while (rs.next()) {
                    Resident r = new Resident(rs.getString("full_name"),
                            rs.getString("room_number"), rs.getInt("is_admin") == 1);
                    r.setId(rs.getInt("resident_id"));
                    r.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    list.add(r);
                }
                return list;
            }
        }
    }

    public void insert(Resident r) throws SQLException {
        String sql = "INSERT INTO resident (full_name, room_number, is_admin) VALUES (?, ?, ?)";
        try (Connection c = DbConnection.open();
                PreparedStatement ps = c.prepareStatement(sql, new String[] {"resident_id"})) {
            ps.setString(1, r.getFullName());
            ps.setString(2, r.getRoomNumber());
            ps.setInt(3, r.isAdmin() ? 1 : 0);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) r.setId(keys.getInt(1));
            }
        }
    }

    public void update(Resident r) throws SQLException {
        String sql = "UPDATE resident SET full_name = ?, room_number = ?, is_admin = ? "
                + "WHERE resident_id = ?";
        try (Connection c = DbConnection.open(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.getFullName());
            ps.setString(2, r.getRoomNumber());
            ps.setInt(3, r.isAdmin() ? 1 : 0);
            ps.setInt(4, r.getId());
            ps.executeUpdate();
        }
    }

    public void deactivate(int id) throws SQLException {
        String sql = "UPDATE resident SET is_active = 0 WHERE resident_id = ?";
        try (Connection c = DbConnection.open(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}