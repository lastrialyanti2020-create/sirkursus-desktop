package dao;

import config.Database;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PendaftaranDAO {

    /**
     * Data untuk JTable. Kolom 0 WAJIB id_pendaftaran (aturan tahap 6A).
     * Urutan: id, nim, nama, kelas, kursus, tanggal, status,
     * lalu (tersembunyi di tabel) id_peserta dan id_kelas untuk mengisi combo saat baris diklik.
     */
    public List<Object[]> daftar(String kataKunci) throws SQLException {
        String sql = "SELECT p.id_pendaftaran, ps.nim, ps.nama, kls.nama_kelas, "
                + "krs.nama_kursus, p.tanggal_daftar, p.status, "
                + "p.id_peserta, p.id_kelas "
                + "FROM pendaftaran p "
                + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
                + "WHERE ps.nim LIKE ? OR ps.nama LIKE ? OR kls.nama_kelas LIKE ? "
                + "ORDER BY p.id_pendaftaran";

        List<Object[]> hasil = new ArrayList<Object[]>();
        String like = "%" + (kataKunci == null ? "" : kataKunci.trim()) + "%";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Object[]{
                        rs.getInt("id_pendaftaran"),
                        rs.getString("nim"),
                        rs.getString("nama"),
                        rs.getString("nama_kelas"),
                        rs.getString("nama_kursus"),
                        rs.getDate("tanggal_daftar"),
                        rs.getString("status"),
                        rs.getInt("id_peserta"),
                        rs.getInt("id_kelas")
                    });
                }
            }
        }
        return hasil;
    }

    /** Isi combo peserta: {id_peserta, "NIM - Nama"}. */
    public List<Object[]> daftarPeserta() throws SQLException {
        return ambilPasangan(
                "SELECT id_peserta, CONCAT(nim, ' - ', nama) AS label "
                + "FROM peserta ORDER BY nama");
    }

    /** Isi combo kelas: {id_kelas, "Kelas - Kursus"}. */
    public List<Object[]> daftarKelas() throws SQLException {
        return ambilPasangan(
                "SELECT kls.id_kelas, CONCAT(kls.nama_kelas, ' - ', krs.nama_kursus) AS label "
                + "FROM kelas kls INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
                + "ORDER BY kls.nama_kelas");
    }

    private List<Object[]> ambilPasangan(String sql) throws SQLException {
        List<Object[]> hasil = new ArrayList<Object[]>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Object[]{rs.getInt(1), rs.getString(2)});
            }
        }
        return hasil;
    }

    public boolean insert(int idPeserta, int idKelas, Date tanggal, String status)
            throws SQLException {
        String sql = "INSERT INTO pendaftaran (id_peserta, id_kelas, tanggal_daftar, status) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPeserta);
            ps.setInt(2, idKelas);
            ps.setDate(3, tanggal);
            ps.setString(4, status);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(int idPendaftaran, int idPeserta, int idKelas,
                          Date tanggal, String status) throws SQLException {
        String sql = "UPDATE pendaftaran SET id_peserta = ?, id_kelas = ?, "
                + "tanggal_daftar = ?, status = ? WHERE id_pendaftaran = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPeserta);
            ps.setInt(2, idKelas);
            ps.setDate(3, tanggal);
            ps.setString(4, status);
            ps.setInt(5, idPendaftaran);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int idPendaftaran) throws SQLException {
        String sql = "DELETE FROM pendaftaran WHERE id_pendaftaran = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPendaftaran);
            return ps.executeUpdate() > 0;
        }
    }
}