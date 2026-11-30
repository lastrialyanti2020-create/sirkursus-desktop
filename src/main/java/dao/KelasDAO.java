package dao;

import config.Database;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD tabel kelas. Kelas adalah penghubung relasi:
 * kelas.id_kursus -> kursus, kelas.id_instruktur -> instruktur.
 */
public class KelasDAO {

    /** Kolom: 0 id, 1 nama kelas, 2 kursus, 3 instruktur, 4 tgl mulai, 5 kapasitas, 6 id_kursus, 7 id_instruktur */
    public List<Object[]> daftar(String kataKunci) throws SQLException {
        String sql = "SELECT kls.id_kelas, kls.nama_kelas, krs.nama_kursus, "
                + "ins.nama AS nama_instruktur, kls.tanggal_mulai, kls.kapasitas, "
                + "kls.id_kursus, kls.id_instruktur "
                + "FROM kelas kls "
                + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
                + "INNER JOIN instruktur ins ON kls.id_instruktur = ins.id_instruktur "
                + "WHERE kls.nama_kelas LIKE ? OR krs.nama_kursus LIKE ? OR ins.nama LIKE ? "
                + "ORDER BY kls.id_kelas DESC";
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
                        rs.getInt("id_kelas"),
                        rs.getString("nama_kelas"),
                        rs.getString("nama_kursus"),
                        rs.getString("nama_instruktur"),
                        rs.getDate("tanggal_mulai"),
                        rs.getInt("kapasitas"),
                        rs.getInt("id_kursus"),
                        rs.getInt("id_instruktur")
                    });
                }
            }
        }
        return data;
    }

    /** Pilihan kursus untuk JComboBox: {id, label}. */
    public List<Object[]> daftarKursus() throws SQLException {
        return pilihan("SELECT id_kursus, CONCAT(kode_kursus, ' - ', nama_kursus) "
                + "FROM kursus ORDER BY nama_kursus");
    }

    /** Pilihan instruktur untuk JComboBox: {id, label}. */
    public List<Object[]> daftarInstruktur() throws SQLException {
        return pilihan("SELECT id_instruktur, nama FROM instruktur ORDER BY nama");
    }

    private List<Object[]> pilihan(String sql) throws SQLException {
        List<Object[]> data = new ArrayList<Object[]>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                data.add(new Object[]{rs.getInt(1), rs.getString(2)});
            }
        }
        return data;
    }

    public boolean insert(int idKursus, int idInstruktur, String namaKelas,
                          Date tanggalMulai, int kapasitas) throws SQLException {
        String sql = "INSERT INTO kelas (id_kursus, id_instruktur, nama_kelas, "
                + "tanggal_mulai, kapasitas) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKursus);
            ps.setInt(2, idInstruktur);
            ps.setString(3, namaKelas);
            ps.setDate(4, tanggalMulai);
            ps.setInt(5, kapasitas);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(int idKelas, int idKursus, int idInstruktur, String namaKelas,
                          Date tanggalMulai, int kapasitas) throws SQLException {
        String sql = "UPDATE kelas SET id_kursus=?, id_instruktur=?, nama_kelas=?, "
                + "tanggal_mulai=?, kapasitas=? WHERE id_kelas=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKursus);
            ps.setInt(2, idInstruktur);
            ps.setString(3, namaKelas);
            ps.setDate(4, tanggalMulai);
            ps.setInt(5, kapasitas);
            ps.setInt(6, idKelas);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int idKelas) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "DELETE FROM kelas WHERE id_kelas=?")) {
            ps.setInt(1, idKelas);
            return ps.executeUpdate() > 0;
        }
    }
}