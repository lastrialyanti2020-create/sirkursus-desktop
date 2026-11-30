package dao;

import config.Database;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PembayaranDAO {

    /**
     * Data untuk JTable. Kolom 0 WAJIB id_pembayaran.
     * Urutan: id, nim, nama, kursus, tanggal_bayar, nominal, metode, status,
     * lalu (tersembunyi di tabel) id_pendaftaran untuk mengisi combo saat baris diklik.
     */
    public List<Object[]> daftar(String kataKunci) throws SQLException {
        return daftar(kataKunci, null, null);
    }

    /** Sama seperti daftar(kataKunci), tetapi dibatasi tanggal bayar awal s.d. akhir (null = semua tanggal). */
    public List<Object[]> daftar(String kataKunci, Date awal, Date akhir) throws SQLException {
        boolean pakaiTanggal = awal != null && akhir != null;
        String sql = "SELECT pb.id_pembayaran, ps.nim, ps.nama, krs.nama_kursus, "
                + "pb.tanggal_bayar, pb.nominal, pb.metode, pb.status, pb.id_pendaftaran "
                + "FROM pembayaran pb "
                + "INNER JOIN pendaftaran p ON pb.id_pendaftaran = p.id_pendaftaran "
                + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
                + "WHERE (ps.nim LIKE ? OR ps.nama LIKE ? OR krs.nama_kursus LIKE ?) "
                + (pakaiTanggal ? "AND pb.tanggal_bayar BETWEEN ? AND ? " : "")
                + "ORDER BY pb.tanggal_bayar DESC, pb.id_pembayaran DESC";

        List<Object[]> hasil = new ArrayList<Object[]>();
        String like = "%" + (kataKunci == null ? "" : kataKunci.trim()) + "%";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            if (pakaiTanggal) {
                ps.setDate(4, awal);
                ps.setDate(5, akhir);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Object[]{
                        rs.getInt("id_pembayaran"),
                        rs.getString("nim"),
                        rs.getString("nama"),
                        rs.getString("nama_kursus"),
                        rs.getDate("tanggal_bayar"),
                        rs.getBigDecimal("nominal"),
                        rs.getString("metode"),
                        rs.getString("status"),
                        rs.getInt("id_pendaftaran")
                    });
                }
            }
        }
        return hasil;
    }

    /** Isi combo pendaftaran yang masih berjalan: {id_pendaftaran, "#id NIM - Nama | Kelas - Kursus"}. */
    public List<Object[]> daftarPendaftaran() throws SQLException {
        String sql = "SELECT p.id_pendaftaran, "
                + "CONCAT('#', p.id_pendaftaran, '  ', ps.nim, ' - ', ps.nama, "
                + "' | ', kls.nama_kelas, ' - ', krs.nama_kursus) AS label "
                + "FROM pendaftaran p "
                + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
                + "WHERE p.status <> 'BATAL' "
                + "ORDER BY p.id_pendaftaran DESC";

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

    /** Mengembalikan {biaya kursus, total yang sudah dibayar} untuk satu pendaftaran. */
    public BigDecimal[] tagihan(int idPendaftaran) throws SQLException {
        return tagihan(idPendaftaran, -1);
    }

    /**
     * Sama seperti tagihan(id), tetapi satu pembayaran (kecualiIdPembayaran) tidak ikut
     * dihitung. Dipakai saat Ubah, agar nominal lama tidak dianggap sudah terbayar dua kali.
     */
    public BigDecimal[] tagihan(int idPendaftaran, int kecualiIdPembayaran) throws SQLException {
        String sql = "SELECT krs.biaya, "
                + "COALESCE((SELECT SUM(pb.nominal) FROM pembayaran pb "
                + "          WHERE pb.id_pendaftaran = p.id_pendaftaran "
                + "          AND pb.id_pembayaran <> ?), 0) AS dibayar "
                + "FROM pendaftaran p "
                + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
                + "WHERE p.id_pendaftaran = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kecualiIdPembayaran);
            ps.setInt(2, idPendaftaran);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal biaya = rs.getBigDecimal("biaya");
                    BigDecimal dibayar = rs.getBigDecimal("dibayar");
                    return new BigDecimal[]{
                        biaya == null ? BigDecimal.ZERO : biaya,
                        dibayar == null ? BigDecimal.ZERO : dibayar
                    };
                }
            }
        }
        return new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO};
    }

    public boolean insert(int idPendaftaran, Date tanggalBayar, BigDecimal nominal,
                          String metode, String status) throws SQLException {
        String sql = "INSERT INTO pembayaran "
                + "(id_pendaftaran, tanggal_bayar, nominal, metode, status) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPendaftaran);
            ps.setDate(2, tanggalBayar);
            ps.setBigDecimal(3, nominal);
            ps.setString(4, metode);
            ps.setString(5, status);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(int idPembayaran, int idPendaftaran, Date tanggalBayar,
                          BigDecimal nominal, String metode, String status) throws SQLException {
        String sql = "UPDATE pembayaran SET id_pendaftaran = ?, tanggal_bayar = ?, "
                + "nominal = ?, metode = ?, status = ? WHERE id_pembayaran = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPendaftaran);
            ps.setDate(2, tanggalBayar);
            ps.setBigDecimal(3, nominal);
            ps.setString(4, metode);
            ps.setString(5, status);
            ps.setInt(6, idPembayaran);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int idPembayaran) throws SQLException {
        String sql = "DELETE FROM pembayaran WHERE id_pembayaran = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPembayaran);
            return ps.executeUpdate() > 0;
        }
    }
}