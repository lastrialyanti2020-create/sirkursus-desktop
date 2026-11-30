package dao;

import config.Database;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** CRUD tabel kursus: kode_kursus, nama_kursus, level, biaya. */
public class KursusDAO {

    public List<Object[]> daftar(String kataKunci) throws SQLException {
        String sql = "SELECT id_kursus, kode_kursus, nama_kursus, level, biaya "
                + "FROM kursus "
                + "WHERE kode_kursus LIKE ? OR nama_kursus LIKE ? OR level LIKE ? "
                + "ORDER BY id_kursus DESC";
        List<Object[]> data = new ArrayList<Object[]>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String key = "%" + (kataKunci == null ? "" : kataKunci.trim()) + "%";
            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(new Object[]{
                        rs.getInt("id_kursus"),
                        rs.getString("kode_kursus"),
                        rs.getString("nama_kursus"),
                        rs.getString("level"),
                        rs.getBigDecimal("biaya")
                    });
                }
            }
        }
        return data;
    }

    public boolean insert(String kode, String nama, String level, BigDecimal biaya)
            throws SQLException {
        String sql = "INSERT INTO kursus (kode_kursus, nama_kursus, level, biaya) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            ps.setString(2, nama);
            ps.setString(3, level);
            ps.setBigDecimal(4, biaya);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(int id, String kode, String nama, String level, BigDecimal biaya)
            throws SQLException {
        String sql = "UPDATE kursus SET kode_kursus=?, nama_kursus=?, level=?, biaya=? "
                + "WHERE id_kursus=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            ps.setString(2, nama);
            ps.setString(3, level);
            ps.setBigDecimal(4, biaya);
            ps.setInt(5, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "DELETE FROM kursus WHERE id_kursus=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Isi pilihan Level dibaca dari kolom ENUM di database (jika kolomnya ENUM),
     * sehingga selalu sama dengan database. Jika bukan ENUM dipakai nilai cadangan.
     */
    public String[] daftarLevel() {
        String[] cadangan = {"BASIC", "INTERMEDIATE", "ADVANCED"};
        String sql = "SELECT COLUMN_TYPE FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'kursus' "
                + "AND COLUMN_NAME = 'level'";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                String tipe = rs.getString(1);
                if (tipe != null && tipe.toLowerCase().startsWith("enum(")) {
                    List<String> hasil = new ArrayList<String>();
                    Matcher m = Pattern.compile("'((?:[^']|'')*)'").matcher(tipe);
                    while (m.find()) {
                        hasil.add(m.group(1).replace("''", "'"));
                    }
                    if (!hasil.isEmpty()) {
                        return hasil.toArray(new String[0]);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return cadangan;
    }
}