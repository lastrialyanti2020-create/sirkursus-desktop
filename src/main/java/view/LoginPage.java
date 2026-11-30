package view;

import config.Database;
import config.PasswordUtil;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.*;

/**
 * Halaman login: latar biru lembut bermotif gelembung, dengan satu kartu
 * login membulat di tengah.
 */
public class LoginPage extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;

    public LoginPage() {
        Tema.pasang();
        setTitle("Login - SIKURSUS Desktop");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        setContentPane(buatLatar());
    }

    /** Latar gradasi biru dongker + gelembung dekoratif; kartu login diletakkan di tengah. */
    private JPanel buatLatar() {
        JPanel latar = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Tema.g2(g);
                int w = getWidth();
                int h = getHeight();
                g2.setPaint(new GradientPaint(0, 0, new Color(222, 230, 247),
                        w, h, new Color(160, 178, 220)));
                g2.fillRect(0, 0, w, h);
                g2.setColor(new Color(255, 255, 255, 70));
                g2.fill(new Ellipse2D.Double(-110, -90, 360, 360));
                g2.setColor(new Color(255, 255, 255, 50));
                g2.fill(new Ellipse2D.Double(w - 250, h - 230, 400, 400));
                g2.setColor(new Color(31, 64, 122, 40));
                g2.fill(new Ellipse2D.Double(w - 190, 50, 110, 110));
                g2.setColor(new Color(31, 64, 122, 32));
                g2.fill(new Ellipse2D.Double(90, h - 150, 90, 90));
                g2.setColor(new Color(255, 255, 255, 90));
                g2.fill(new Ellipse2D.Double(w / 2 + 250, h - 120, 36, 36));
                g2.dispose();
            }
        };
        latar.add(buatKartuLogin());
        return latar;
    }

    private JPanel buatKartuLogin() {
        Tema.Kartu kartu = new Tema.Kartu();
        kartu.setLayout(new GridBagLayout());
        kartu.setBorder(BorderFactory.createEmptyBorder(30, 40, 34, 40));
        kartu.setPreferredSize(new Dimension(410, 470));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        int y = 0;

        // logo bulat berdaun
        JComponent logo = new JComponent() {
            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g2 = Tema.g2(g0);
                g2.setPaint(new GradientPaint(0, 0, new Color(62, 96, 168),
                        getWidth(), getHeight(), new Color(18, 38, 82)));
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                Tema.gambarIkon(g2, Tema.Ikon.DAUN, 17, 17, 32, Color.WHITE);
                g2.dispose();
            }
        };
        Dimension d = new Dimension(66, 66);
        logo.setPreferredSize(d);
        logo.setMinimumSize(d);
        logo.setMaximumSize(d);
        JPanel barisLogo = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        barisLogo.setOpaque(false);
        barisLogo.add(logo);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 14, 0);
        kartu.add(barisLogo, g);

        JLabel judul = new JLabel("SIKURSUS Desktop", SwingConstants.CENTER);
        judul.setFont(Tema.font(Font.BOLD, 24));
        judul.setForeground(Tema.PRIMER_GELAP);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 4, 0);
        kartu.add(judul, g);

        JLabel sub = new JLabel("Silakan masuk ke akun Anda", SwingConstants.CENTER);
        sub.setFont(Tema.font(Font.PLAIN, 13));
        sub.setForeground(Tema.TEKS_REDUP);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 26, 0);
        kartu.add(sub, g);

        txtUsername = Tema.gayaField(new JTextField());
        txtPassword = Tema.gayaField(new JPasswordField());
        txtUsername.setPreferredSize(new Dimension(300, 42));
        txtPassword.setPreferredSize(new Dimension(300, 42));

        g.gridy = y++;
        g.insets = new Insets(0, 2, 5, 0);
        kartu.add(Tema.label("USERNAME"), g);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 14, 0);
        kartu.add(txtUsername, g);

        g.gridy = y++;
        g.insets = new Insets(0, 2, 5, 0);
        kartu.add(Tema.label("PASSWORD"), g);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 8, 0);
        kartu.add(txtPassword, g);

        final JCheckBox cbTampil = Tema.gayaPilihan(new JCheckBox("Tampilkan password"));
        cbTampil.setFont(Tema.font(Font.PLAIN, 12));
        cbTampil.setForeground(Tema.TEKS_REDUP);
        final char echo = txtPassword.getEchoChar();
        cbTampil.addActionListener(e -> txtPassword.setEchoChar(cbTampil.isSelected() ? (char) 0 : echo));
        g.gridy = y++;
        g.insets = new Insets(0, 0, 20, 0);
        kartu.add(cbTampil, g);

        JButton btnLogin = Tema.tombolUtama("MASUK");
        btnLogin.setFont(Tema.font(Font.BOLD, 14));
        btnLogin.setPreferredSize(new Dimension(300, 44));
        g.gridy = y++;
        g.insets = new Insets(0, 0, 0, 0);
        kartu.add(btnLogin, g);

        g.gridy = y;
        g.weighty = 1;
        g.fill = GridBagConstraints.BOTH;
        kartu.add(Box.createGlue(), g);

        btnLogin.addActionListener(e -> prosesLogin());
        txtPassword.addActionListener(e -> prosesLogin());
        txtUsername.addActionListener(e -> txtPassword.requestFocus());
        getRootPane().setDefaultButton(btnLogin);
        return kartu;
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        char[] password = txtPassword.getPassword();

        try {
            if (username.isEmpty() || password.length == 0) {
                JOptionPane.showMessageDialog(this,
                        "Username dan password wajib diisi!");
                return;
            }

            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT password_hash, role FROM users "
                         + "WHERE username = ? AND aktif = 1")) {

                ps.setString(1, username);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        JOptionPane.showMessageDialog(this,
                                "Username tidak ditemukan atau akun nonaktif!");
                        return;
                    }

                    String storedHash = rs.getString("password_hash");
                    String role = rs.getString("role");

                    try {
                        if (PasswordUtil.verifyPassword(password, storedHash)) {
                            JOptionPane.showMessageDialog(this,
                                    "Login berhasil! Role: " + role);

                            if ("ADMIN".equals(role)) {
                                new DashboardAdmin().setVisible(true);
                                dispose();
                            } else if ("OPERATOR".equals(role)) {
                                new DashboardOperator().setVisible(true);
                                dispose();
                            }
                        } else {
                            JOptionPane.showMessageDialog(this, "Password salah!");
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this,
                                "Verifikasi password gagal: " + ex.getMessage());
                    }
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Koneksi database gagal: " + ex.getMessage());
            }
        } finally {
            java.util.Arrays.fill(password, '\0');
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginPage().setVisible(true));
    }
}