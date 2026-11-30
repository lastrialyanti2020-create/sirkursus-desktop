package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** CRUD tabel instruktur: nama, keahlian, no_hp, email. */
public class InstrukturDAO {

    public List<Object[]> daftar(String kataKunci) throws SQLException {
        String sql = "SELECT id_instruktur, nama, keahlian, no_hp, email "
                + "FROM instruktur "
                + "WHERE nama LIKE ? OR keahlian LIKE ? OR no_hp LIKE ? OR email LIKE ? "
                + "ORDER BY id_instruktur DESC";
        List<Object[]> data = new ArrayList<Object[]>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String key = "%" + (kataKunci == null ? "" : kataKunci.trim()) + "%";
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, key);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(new Object[]{
                        rs.getInt("id_instruktur"),
                        rs.getString("nama"),
                        rs.getString("keahlian"),
                        rs.getString("no_hp"),
                        rs.getString("email")
                    });
                }
            }
        }
        return data;
    }

    public boolean insert(String nama, String keahlian, String noHp, String email)
            throws SQLException {
        String sql = "INSERT INTO instruktur (nama, keahlian, no_hp, email) VALUES (?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, keahlian);
            ps.setString(3, noHp);
            ps.setString(4, email);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(int id, String nama, String keahlian, String noHp, String email)
            throws SQLException {
        String sql = "UPDATE instruktur SET nama=?, keahlian=?, no_hp=?, email=? "
                + "WHERE id_instruktur=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, keahlian);
            ps.setString(3, noHp);
            ps.setString(4, email);
            ps.setInt(5, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "DELETE FROM instruktur WHERE id_instruktur=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}