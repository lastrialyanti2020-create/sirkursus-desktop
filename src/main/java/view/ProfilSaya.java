package view;

import dao.UserDAO;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.User;
import util.FotoUtil;
import util.PasswordUtil;
import util.Sesi;

/**
 * Halaman "Profil Saya" untuk user yang sedang login. Data diambil langsung
 * dari sesi (Sesi), user tidak perlu memilih dirinya dari tabel.
 *
 * Kiri   : foto profil, username, role, status akun (tidak dapat diubah).
 * Tengah : Edit Profil (nama lengkap, email, nomor HP, foto).
 * Kanan  : Ganti Password (password lama, baru, konfirmasi).
 */
public class ProfilSaya extends JFrame {

    /** Panjang minimal password baru (sama dengan aturan pembuatan akun di CreateUsers). */
    public static final int MIN_PASSWORD = 8;

    private final UserDAO dao;
    private User user;

    private final JTextField txtNama = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtNoHp = new JTextField();

    private final JPasswordField txtLama = new JPasswordField();
    private final JPasswordField txtBaru = new JPasswordField();
    private final JPasswordField txtKonfirmasi = new JPasswordField();

    private final JLabel lblNamaBesar = new JLabel("", SwingConstants.CENTER);
    private final JLabel lblUsername = new JLabel();
    private final JLabel lblRole = new JLabel();
    private final JLabel lblStatus = new JLabel();
    private final JLabel lencanaRole = Tema.lencana("-");
    private final Avatar avatar = new Avatar();

    /** Foto yang baru dipilih (belum disimpan) dan penanda hapus foto. */
    private BufferedImage fotoBaru;
    private boolean hapusFoto;

    public ProfilSaya() {
        this(new UserDAO());
    }

    public ProfilSaya(UserDAO dao) {
        this.dao = dao;
        Tema.pasang();
        setTitle("Profil Saya - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // data profil diambil dari SESSION user yang sedang login
        User sesi = Sesi.getPengguna();
        if (sesi == null) {
            throw new IllegalStateException("Tidak ada user yang sedang login.");
        }
        user = sesi;
        try {
            User segar = dao.cariById(sesi.getIdUser());
            if (segar != null) {
                user = segar;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        Tema.gayaField(txtNama);
        Tema.gayaField(txtEmail);
        Tema.gayaField(txtNoHp);
        Tema.gayaField(txtLama);
        Tema.gayaField(txtBaru);
        Tema.gayaField(txtKonfirmasi);

        JButton btnSimpan = Tema.tombolUtama("Simpan Perubahan");
        JButton btnReset = Tema.tombolSekunder("Reset");
        JButton btnGanti = Tema.tombolUtama("Ganti Password");

        final JCheckBox cbTampil = Tema.gayaPilihan(new JCheckBox("Tampilkan password"));
        cbTampil.setForeground(Tema.TEKS_REDUP);
        final char echo = txtBaru.getEchoChar();
        cbTampil.addActionListener(e -> {
            char c = cbTampil.isSelected() ? (char) 0 : echo;
            txtLama.setEchoChar(c);
            txtBaru.setEchoChar(c);
            txtKonfirmasi.setEchoChar(c);
        });

        JPanel kartuProfil = Tema.kartuForm("Edit Profil",
                new String[]{"Nama Lengkap", "Email", "Nomor HP"},
                new JComponent[]{txtNama, txtEmail, txtNoHp},
                btnSimpan, btnReset);

        JPanel kartuPassword = Tema.kartuForm("Ganti Password",
                new String[]{"Password Lama", "Password Baru", "Konfirmasi Password Baru", ""},
                new JComponent[]{txtLama, txtBaru, txtKonfirmasi, cbTampil},
                btnGanti);

        JPanel kanan = new JPanel(new GridLayout(1, 2, 14, 0));
        kanan.setOpaque(false);
        kanan.add(kartuProfil);
        kanan.add(kartuPassword);

        Tema.susunHalaman(this, "Profil Saya",
                "Kelola data profil dan keamanan akun Anda", buatKartuAkun(), kanan);

        btnSimpan.addActionListener(e -> simpanProfil());
        btnReset.addActionListener(e -> tampilkanData());
        btnGanti.addActionListener(e -> gantiPassword());
        txtKonfirmasi.addActionListener(e -> gantiPassword());

        tampilkanData();
    }

    // ------------------------------------------------------------------
    // Kartu kiri: foto + info akun (hanya baca)
    // ------------------------------------------------------------------
    private JPanel buatKartuAkun() {
        JPanel k = Tema.kartu();
        k.setLayout(new GridBagLayout());
        k.setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        int y = 0;

        g.gridy = y++;
        g.fill = GridBagConstraints.NONE;
        g.anchor = GridBagConstraints.CENTER;
        g.insets = new Insets(4, 0, 12, 0);
        k.add(avatar, g);

        g.fill = GridBagConstraints.HORIZONTAL;
        lblNamaBesar.setFont(Tema.font(Font.BOLD, 18));
        lblNamaBesar.setForeground(Tema.PRIMER_GELAP);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 6, 0);
        k.add(lblNamaBesar, g);

        JPanel barisRole = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        barisRole.setOpaque(false);
        barisRole.add(lencanaRole);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 16, 0);
        k.add(barisRole, g);

        g.gridy = y++;
        g.insets = new Insets(0, 0, 14, 0);
        k.add(garis(), g);

        for (JLabel nilai : new JLabel[]{lblUsername, lblRole, lblStatus}) {
            nilai.setFont(Tema.font(Font.BOLD, 13));
            nilai.setForeground(Tema.TEKS);
        }
        g.gridy = y++;
        g.insets = new Insets(0, 0, 10, 0);
        k.add(Tema.barisNilai("Username", lblUsername), g);
        g.gridy = y++;
        k.add(Tema.barisNilai("Role", lblRole), g);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 14, 0);
        k.add(Tema.barisNilai("Status akun", lblStatus), g);

        g.gridy = y++;
        g.insets = new Insets(0, 0, 14, 0);
        k.add(garis(), g);

        JButton btnPilih = Tema.tombolSekunder("Pilih Foto");
        JButton btnHapusFoto = Tema.tombolSekunder("Hapus Foto");
        JPanel barisFoto = new JPanel(new GridLayout(1, 2, 10, 0));
        barisFoto.setOpaque(false);
        btnPilih.setPreferredSize(new Dimension(10, Tema.TINGGI_TOMBOL));
        btnHapusFoto.setPreferredSize(new Dimension(10, Tema.TINGGI_TOMBOL));
        barisFoto.add(btnPilih);
        barisFoto.add(btnHapusFoto);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 10, 0);
        k.add(barisFoto, g);

        JLabel petunjuk = new JLabel("<html><div style='width:236px'>Format JPG, PNG, atau GIF "
                + "(maks. 2 MB). Foto baru tersimpan setelah menekan <b>Simpan Perubahan</b>.</div></html>");
        petunjuk.setFont(Tema.font(Font.PLAIN, 12));
        petunjuk.setForeground(Tema.TEKS_REDUP);
        g.gridy = y++;
        g.insets = new Insets(0, 2, 0, 0);
        k.add(petunjuk, g);

        g.gridy = y;
        g.weighty = 1;
        g.fill = GridBagConstraints.BOTH;
        k.add(Box.createGlue(), g);
        k.setPreferredSize(new Dimension(Tema.FORM_LEBAR, k.getPreferredSize().height));

        btnPilih.addActionListener(e -> pilihFoto());
        btnHapusFoto.addActionListener(e -> tandaiHapusFoto());
        return k;
    }

    private static JComponent garis() {
        JPanel p = new JPanel();
        p.setBackground(Tema.GARIS);
        p.setPreferredSize(new Dimension(10, 1));
        p.setMinimumSize(new Dimension(10, 1));
        return p;
    }

    // ------------------------------------------------------------------
    // Tampilkan data dari objek user ke form
    // ------------------------------------------------------------------
    private void tampilkanData() {
        fotoBaru = null;
        hapusFoto = false;

        txtNama.setText(teks(user.getNamaLengkap()));
        txtEmail.setText(teks(user.getEmail()));
        txtNoHp.setText(teks(user.getNoHp()));

        lblNamaBesar.setText(user.getNamaTampil());
        lblUsername.setText(user.getUsername());
        lblRole.setText(user.getRole());
        lblStatus.setText(user.getStatusTeks());
        lencanaRole.setText(user.getRole());
        avatar.set(FotoUtil.muat(user.getFoto()), inisial());
    }

    private String inisial() {
        String[] kata = user.getNamaTampil().trim().split("\\s+");
        String hasil = kata[0].isEmpty() ? "?" : kata[0].substring(0, 1);
        if (kata.length > 1 && !kata[1].isEmpty()) {
            hasil += kata[1].substring(0, 1);
        }
        return hasil.toUpperCase();
    }

    private static String teks(String s) {
        return s == null ? "" : s;
    }

    // ------------------------------------------------------------------
    // Foto
    // ------------------------------------------------------------------
    private void pilihFoto() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Pilih Foto Profil");
        fc.setFileFilter(new FileNameExtensionFilter("Gambar (JPG, PNG, GIF)",
                "jpg", "jpeg", "png", "gif"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File berkas = fc.getSelectedFile();
        try {
            fotoBaru = FotoUtil.bacaKotak(berkas);
            hapusFoto = false;
            avatar.set(fotoBaru, inisial());
        } catch (Exception ex) {
            peringatan(ex.getMessage());
        }
    }

    private void tandaiHapusFoto() {
        boolean adaFoto = fotoBaru != null
                || (!hapusFoto && user.getFoto() != null && !user.getFoto().trim().isEmpty());
        if (!adaFoto) {
            peringatan("Belum ada foto profil yang dapat dihapus.");
            return;
        }
        fotoBaru = null;
        hapusFoto = true;
        avatar.set(null, inisial());
        JOptionPane.showMessageDialog(this,
                "Foto akan dihapus setelah Anda menekan Simpan Perubahan.");
    }

    // ------------------------------------------------------------------
    // Bagian A - Edit Profil
    // ------------------------------------------------------------------
    private void simpanProfil() {
        String nama = txtNama.getText().trim();
        String email = txtEmail.getText().trim();
        String noHp = txtNoHp.getText().trim();

        if (nama.isEmpty()) {
            peringatan("Nama lengkap wajib diisi!");
            txtNama.requestFocus();
            return;
        }
        if (!email.isEmpty() && !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            peringatan("Format email tidak valid.");
            txtEmail.requestFocus();
            return;
        }
        if (!noHp.isEmpty() && !noHp.matches("^\\+?[0-9]{8,15}$")) {
            peringatan("Nomor HP tidak valid (hanya angka, 8-15 digit).");
            txtNoHp.requestFocus();
            return;
        }

        try {
            String foto = user.getFoto();
            boolean hapusBerkas = false;
            if (hapusFoto) {
                hapusBerkas = true;
            } else if (fotoBaru != null) {
                foto = FotoUtil.simpan(fotoBaru, user.getIdUser());
            }

            String pathFotoLama = user.getFoto();
            if (hapusBerkas) {
                foto = null;
            }

            dao.updateProfil(user.getIdUser(), nama,
                    email.isEmpty() ? null : email,
                    noHp.isEmpty() ? null : noHp, foto);
            if (hapusBerkas) {
                FotoUtil.hapus(pathFotoLama);
            }

            // muat ulang dari database supaya yang tampil benar-benar yang tersimpan
            User segar = dao.cariById(user.getIdUser());
            if (segar != null) {
                user = segar;
                Sesi.mulai(segar);
            }
            tampilkanData();
            JOptionPane.showMessageDialog(this, "Profil berhasil diperbarui!");
        } catch (Exception ex) {
            error("Gagal menyimpan profil", ex);
        }
    }

    // ------------------------------------------------------------------
    // Bagian B - Ganti Password
    // ------------------------------------------------------------------
    private void gantiPassword() {
        char[] lama = txtLama.getPassword();
        char[] baru = txtBaru.getPassword();
        char[] konfirmasi = txtKonfirmasi.getPassword();

        try {
            // 1. periksa password lama
            if (lama.length == 0) {
                peringatan("Password lama wajib diisi!");
                txtLama.requestFocus();
                return;
            }
            String hashTersimpan = dao.ambilHash(user.getIdUser());
            if (!PasswordUtil.verifyPassword(lama, hashTersimpan)) {
                peringatan("Password lama salah!");
                txtLama.setText("");
                txtLama.requestFocus();
                return;
            }

            // 2. validasi password baru
            if (baru.length == 0) {
                peringatan("Password baru tidak boleh kosong!");
                txtBaru.requestFocus();
                return;
            }
            if (!Arrays.equals(baru, konfirmasi)) {
                peringatan("Konfirmasi password baru tidak sama!");
                txtKonfirmasi.setText("");
                txtKonfirmasi.requestFocus();
                return;
            }
            if (Arrays.equals(baru, lama)) {
                peringatan("Password baru tidak boleh sama dengan password lama!");
                txtBaru.requestFocus();
                return;
            }
            if (baru.length < MIN_PASSWORD) {
                peringatan("Password baru minimal " + MIN_PASSWORD + " karakter!");
                txtBaru.requestFocus();
                return;
            }

            // 3. hash lalu simpan ke database (tidak pernah disimpan sebagai teks biasa)
            String hashBaru = PasswordUtil.hashPassword(baru);
            dao.updatePassword(user.getIdUser(), hashBaru);

            txtLama.setText("");
            txtBaru.setText("");
            txtKonfirmasi.setText("");
            JOptionPane.showMessageDialog(this,
                    "Password berhasil diubah!\nGunakan password baru saat login berikutnya.");
        } catch (Exception ex) {
            error("Gagal mengganti password", ex);
        } finally {
            Arrays.fill(lama, '\0');
            Arrays.fill(baru, '\0');
            Arrays.fill(konfirmasi, '\0');
        }
    }

    // ------------------------------------------------------------------
    // Pesan
    // ------------------------------------------------------------------
    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private void error(String judul, Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, judul + ":\n" + ex.getMessage(),
                "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    // ------------------------------------------------------------------
    // Foto bulat; bila belum ada foto tampil inisial pada lingkaran biru
    // ------------------------------------------------------------------
    private static final class Avatar extends JComponent {

        private static final int UKURAN = 116;
        private BufferedImage gambar;
        private String inisial = "?";

        Avatar() {
            Dimension d = new Dimension(UKURAN, UKURAN);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
        }

        void set(BufferedImage gambar, String inisial) {
            this.gambar = gambar;
            this.inisial = inisial;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.g2(g);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            int d = UKURAN - 8;
            Ellipse2D bulat = new Ellipse2D.Double(4, 4, d, d);

            Shape klip = g2.getClip();
            g2.clip(bulat);
            if (gambar != null) {
                g2.drawImage(gambar, 4, 4, d, d, null);
            } else {
                g2.setPaint(new GradientPaint(0, 0, new Color(62, 96, 168),
                        UKURAN, UKURAN, new Color(18, 38, 82)));
                g2.fill(bulat);
                g2.setColor(Color.WHITE);
                g2.setFont(Tema.font(Font.BOLD, 38));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(inisial, (UKURAN - fm.stringWidth(inisial)) / 2,
                        (UKURAN - fm.getHeight()) / 2 + fm.getAscent());
            }
            g2.setClip(klip);
            g2.setColor(Tema.PILIHAN);
            g2.setStroke(new BasicStroke(3f));
            g2.draw(bulat);
            g2.dispose();
        }
    }
}
