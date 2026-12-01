package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import model.User;

/** Akses tabel users: login, profil (nama lengkap, email, no HP, foto), dan password. */
public class UserDAO {

    private static final String KOLOM =
            "id_user, username, role, aktif, nama_lengkap, email, no_hp, foto";

    private static boolean kolomSiap;

    /**
     * Pastikan kolom profil ada di tabel users. Jika belum (database lama),
     * kolom ditambahkan otomatis sekali saja, sehingga aplikasi langsung jalan
     * tanpa harus menjalankan SQL manual.
     */
    private static synchronized void siapkanKolom(Connection conn) throws SQLException {
        if (kolomSiap) {
            return;
        }
        String[][] kolom = {
            {"nama_lengkap", "VARCHAR(100) NULL"},
            {"email", "VARCHAR(100) NULL"},
            {"no_hp", "VARCHAR(20) NULL"},
            {"foto", "VARCHAR(255) NULL"}
        };
        String cek = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = ?";
        for (String[] k : kolom) {
            boolean ada;
            try (PreparedStatement ps = conn.prepareStatement(cek)) {
                ps.setString(1, k[0]);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    ada = rs.getInt(1) > 0;
                }
            }
            if (!ada) {
                try (Statement st = conn.createStatement()) {
                    st.executeUpdate("ALTER TABLE users ADD COLUMN " + k[0] + " " + k[1]);
                }
            }
        }
        kolomSiap = true;
    }

    private Connection buka() throws SQLException {
        Connection conn = Database.getConnection();
        try {
            siapkanKolom(conn);
        } catch (SQLException e) {
            conn.close();
            throw e;
        }
        return conn;
    }

    private static User petakan(ResultSet rs) throws SQLException {
        User u = new User();
        u.setIdUser(rs.getInt("id_user"));
        u.setUsername(rs.getString("username"));
        u.setRole(rs.getString("role"));
        u.setAktif(rs.getInt("aktif") == 1);
        u.setNamaLengkap(rs.getString("nama_lengkap"));
        u.setEmail(rs.getString("email"));
        u.setNoHp(rs.getString("no_hp"));
        u.setFoto(rs.getString("foto"));
        return u;
    }

    /** Untuk login: akun dengan username tersebut yang masih aktif, atau null. */
    public User cariAktifByUsername(String username) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM users WHERE username = ? AND aktif = 1";
        try (Connection conn = buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    public User cariById(int idUser) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM users WHERE id_user = ?";
        try (Connection conn = buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    public String ambilHash(int idUser) throws SQLException {
        try (Connection conn = buka();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT password_hash FROM users WHERE id_user = ?")) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    public boolean updateProfil(int idUser, String namaLengkap, String email,
            String noHp, String foto) throws SQLException {
        String sql = "UPDATE users SET nama_lengkap = ?, email = ?, no_hp = ?, foto = ? "
                + "WHERE id_user = ?";
        try (Connection conn = buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaLengkap);
            ps.setString(2, email);
            ps.setString(3, noHp);
            ps.setString(4, foto);
            ps.setInt(5, idUser);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updatePassword(int idUser, String hashBaru) throws SQLException {
        try (Connection conn = buka();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE users SET password_hash = ? WHERE id_user = ?")) {
            ps.setString(1, hashBaru);
            ps.setInt(2, idUser);
            return ps.executeUpdate() > 0;
        }
    }
}
