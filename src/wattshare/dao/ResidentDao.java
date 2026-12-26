package wattshare.dao;

import java.sql.*;
import java.util.*;
import wattshare.model.Resident;
import wattshare.util.DbConnection;

public class ResidentDao {

    public List<Resident> search(String keyword) throws SQLException {
        return find(keyword, "is_active = 1 AND ");
    }

    public List<Resident> searchAll(String keyword) throws SQLException {
        return find(keyword, "");
    }

    private List<Resident> find(String keyword, String filter) throws SQLException {
        String sql = "SELECT * FROM resident WHERE " + filter
                + "LOWER(full_name) LIKE '%' || LOWER(?) || '%' ORDER BY is_active DESC, full_name";
        try (Connection c = DbConnection.open(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, keyword);
            try (ResultSet rs = ps.executeQuery()) {
                List<Resident> list = new ArrayList<>();
                while (rs.next()) {
                    Resident r = new Resident(rs.getString("full_name"), rs.getString("room_number"));
                    r.setId(rs.getInt("resident_id"));
                    r.setActive(rs.getInt("is_active") == 1);
                    r.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    list.add(r);
                }
                return list;
            }
        }
    }

    public void insert(Resident r) throws SQLException {
        execute("INSERT INTO resident (full_name, room_number) VALUES (?, ?)",
                r.getFullName(), r.getRoomNumber());
    }

    public void update(Resident r) throws SQLException {
        execute("UPDATE resident SET full_name = ?, room_number = ? WHERE resident_id = ?",
                r.getFullName(), r.getRoomNumber(), r.getId());
    }

    public void deactivate(int id) throws SQLException {
        execute("UPDATE resident SET is_active = 0 WHERE resident_id = ?", id);
    }

    public void activate(int id) throws SQLException {
        execute("UPDATE resident SET is_active = 1 WHERE resident_id = ?", id);
    }

    private void execute(String sql, Object... values) throws SQLException {
        try (Connection c = DbConnection.open(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) ps.setObject(i + 1, values[i]);
            ps.executeUpdate();
        }
    }
}