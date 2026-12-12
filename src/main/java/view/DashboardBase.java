package view;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;
import util.Sesi;

/**
 * Kerangka dashboard (sidebar terang + pita sambutan + kartu pintasan)
 * yang dipakai Admin dan Operator.
 */
public class DashboardBase extends JFrame {

    private JButton btnLaporan;
    private final String role;
    private final boolean tampilLaporan;
    private JPopupMenu menuKlikKanan;
    private ProfilSaya jendelaProfil;

    protected DashboardBase(String role, boolean tampilLaporan) {
        this.role = role;
        this.tampilLaporan = tampilLaporan;
        Tema.pasang();
        setTitle("Dashboard " + role + " - SIKURSUS Desktop");
        Tema.sesuaikanUkuran(this, 1120, 680, 940, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(Tema.LATAR);
        setLayout(new BorderLayout());

        menuKlikKanan = buatMenuKlikKanan();
        susunTampilan();
    }

    /** Susun sidebar + konten; dipanggil saat pertama dibuka dan saat "Refresh Dashboard". */
    private void susunTampilan() {
        getContentPane().removeAll();
        add(buatSidebar(role, tampilLaporan), BorderLayout.WEST);
        add(buatKonten(role, tampilLaporan), BorderLayout.CENTER);
        pasangMenuKlikKanan(getContentPane());
        getContentPane().revalidate();
        getContentPane().repaint();
    }

    // ------------------------------------------------------------------
    // Pop up klik kanan (Admin & Operator)
    // ------------------------------------------------------------------
    private JPopupMenu buatMenuKlikKanan() {
        JPopupMenu menu = new JPopupMenu();
        menu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.GARIS),
                BorderFactory.createEmptyBorder(6, 4, 6, 4)));

        JMenuItem tentang = new JMenuItem("Tentang Aplikasi");
        JMenuItem profil = new JMenuItem("Profil Saya");
        JMenuItem refresh = new JMenuItem("Refresh Dashboard");
        for (JMenuItem item : new JMenuItem[]{tentang, profil, refresh}) {
            item.setFont(Tema.font(Font.PLAIN, 13));
            item.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 40));
        }
        tentang.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "SIKURSUS Desktop\nSistem Informasi Kursus\n\nLogin sebagai: " + role,
                "Tentang Aplikasi", JOptionPane.INFORMATION_MESSAGE));
        profil.addActionListener(e -> bukaProfil());
        refresh.addActionListener(e -> susunTampilan());
        menu.add(tentang);
        menu.add(profil);
        menu.add(refresh);
        return menu;
    }

    /** Pasang pop up ke semua komponen, supaya klik kanan di mana pun di dashboard memunculkannya. */
    private void pasangMenuKlikKanan(Container wadah) {
        if (wadah instanceof JComponent) {
            ((JComponent) wadah).setComponentPopupMenu(menuKlikKanan);
        }
        for (Component anak : wadah.getComponents()) {
            if (anak instanceof Container) {
                pasangMenuKlikKanan((Container) anak);
            }
        }
    }

    // ------------------------------------------------------------------
    // Sidebar terang berlatar mint
    // ------------------------------------------------------------------
    private JPanel buatSidebar(String role, boolean tampilLaporan) {
        JPanel side = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Tema.g2(g);
                g2.setPaint(new GradientPaint(0, 0, new Color(238, 243, 252),
                        0, getHeight(), new Color(224, 232, 247)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Tema.GARIS);
                g2.fillRect(getWidth() - 1, 0, 1, getHeight());
                g2.dispose();
            }
        };
        side.setOpaque(false);
        side.setPreferredSize(new Dimension(250, 0));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(BorderFactory.createEmptyBorder(26, 16, 20, 16));

        side.add(buatMerek(role));
        side.add(Box.createVerticalStrut(30));

        JLabel judulMenu = Tema.label("MENU UTAMA");
        judulMenu.setAlignmentX(Component.LEFT_ALIGNMENT);
        judulMenu.setBorder(BorderFactory.createEmptyBorder(0, 14, 8, 0));
        side.add(judulMenu);

        JButton btnMaster = Tema.tombolMenu("Master Data", Tema.Ikon.DATA);
        JButton btnPendaftaran = Tema.tombolMenu("Pendaftaran", Tema.Ikon.DAFTAR);
        JButton btnTransaksi = Tema.tombolMenu("Transaksi Kursus", Tema.Ikon.KOIN);
        JButton btnKehadiran = Tema.tombolMenu("Kehadiran", Tema.Ikon.DAFTAR);   // [BARU - UAS III]
        btnLaporan = Tema.tombolMenu("Laporan", Tema.Ikon.LAPORAN);
        JButton btnProfil = Tema.tombolMenu("Profil Saya", Tema.Ikon.PROFIL);
        JButton btnLogout = Tema.tombolMenuKeluar("Logout", Tema.Ikon.KELUAR);

        btnMaster.addActionListener(e -> bukaMaster());
        btnPendaftaran.addActionListener(e -> bukaPendaftaran());
        btnTransaksi.addActionListener(e -> bukaTransaksi());
        btnKehadiran.addActionListener(e -> bukaKehadiran());   // [BARU - UAS III]
        btnLaporan.addActionListener(e -> tampilkanMenuLaporan(btnLaporan));
        btnProfil.addActionListener(e -> bukaProfil());
        btnLogout.addActionListener(e -> logout());

        side.add(btnMaster);
        side.add(Box.createVerticalStrut(4));
        side.add(btnPendaftaran);
        side.add(Box.createVerticalStrut(4));
        side.add(btnTransaksi);
        side.add(Box.createVerticalStrut(4));
        side.add(btnKehadiran);   // [BARU - UAS III]
        if (tampilLaporan) {
            side.add(Box.createVerticalStrut(4));
            side.add(btnLaporan);
        }
        side.add(Box.createVerticalGlue());
        side.add(btnProfil);
        side.add(Box.createVerticalStrut(4));
        side.add(btnLogout);
        return side;
    }

    /** Logo daun bulat + nama aplikasi + lencana peran. */
    private JPanel buatMerek(String role) {
        JPanel merek = new JPanel(new BorderLayout(12, 0));
        merek.setOpaque(false);
        merek.setAlignmentX(Component.LEFT_ALIGNMENT);
        merek.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        JComponent logo = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Tema.g2(g);
                g2.setPaint(new GradientPaint(0, 0, new Color(62, 96, 168),
                        getWidth(), getHeight(), new Color(18, 38, 82)));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 16, 16));
                Tema.gambarIkon(g2, Tema.Ikon.DAUN, 10, 10, 26, Color.WHITE);
                g2.dispose();
            }
        };
        logo.setPreferredSize(new Dimension(46, 46));
        merek.add(logo, BorderLayout.WEST);

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        JLabel nama = new JLabel("SIKURSUS");
        nama.setFont(Tema.font(Font.BOLD, 21));
        nama.setForeground(Tema.PRIMER_GELAP);
        JLabel sub = new JLabel("Desktop  •  " + role);
        sub.setFont(Tema.font(Font.PLAIN, 12));
        sub.setForeground(Tema.TEKS_REDUP);
        teks.add(Box.createVerticalGlue());
        teks.add(nama);
        teks.add(sub);
        teks.add(Box.createVerticalGlue());
        merek.add(teks, BorderLayout.CENTER);
        return merek;
    }

    // ------------------------------------------------------------------
    // Konten: pita sambutan + kartu pintasan
    // ------------------------------------------------------------------
    private JPanel buatKonten(String role, boolean tampilLaporan) {
        JPanel konten = new JPanel(new BorderLayout(0, 22));
        konten.setOpaque(false);
        konten.setBorder(BorderFactory.createEmptyBorder(26, 30, 30, 30));

        konten.add(buatSambutan(role), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        // jumlah kartu 4 (Admin) -> 2x2; jumlah 3 (Operator) -> kartu terakhir melebar 2 kolom
        tambahKartu(grid, new KartuMenu("Master Data", "Peserta, kursus, kelas, dan instruktur",
                Tema.Ikon.DATA, new Color(31, 64, 122), p -> bukaMaster()), 0, 0, 1);
        tambahKartu(grid, new KartuMenu("Pendaftaran", "Data pendaftaran + cetak laporan",
                Tema.Ikon.DAFTAR, new Color(44, 110, 172), p -> bukaPendaftaran()), 1, 0, 1);
        if (tampilLaporan) {
            tambahKartu(grid, new KartuMenu("Transaksi Kursus", "Catat pembayaran kursus peserta",
                    Tema.Ikon.KOIN, new Color(84, 96, 176), p -> bukaTransaksi()), 0, 1, 1);
            tambahKartu(grid, new KartuMenu("Laporan", "Peserta, pendaftaran, pembayaran",
                    Tema.Ikon.LAPORAN, new Color(54, 128, 160), p -> tampilkanMenuLaporan(p)), 1, 1, 1);
        } else {
            tambahKartu(grid, new KartuMenu("Transaksi Kursus", "Catat pembayaran kursus peserta",
                    Tema.Ikon.KOIN, new Color(84, 96, 176), p -> bukaTransaksi()), 0, 1, 2);
        }
        konten.add(grid, BorderLayout.CENTER);
        return konten;
    }

    /** Taruh kartu di grid 2 kolom x 2 baris; jarak antar kartu 20 px, tepi luar rata. */
    private static void tambahKartu(JPanel grid, JComponent kartu, int x, int y, int lebar) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = y;
        c.gridwidth = lebar;
        c.weightx = 1;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(y == 0 ? 0 : 10, x == 0 ? 0 : 10,
                y == 1 ? 0 : 10, x + lebar >= 2 ? 0 : 10);
        grid.add(kartu, c);
    }

    private JPanel buatSambutan(String role) {
        JPanel pita = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Tema.g2(g);
                int w = getWidth();
                int h = getHeight();
                Shape bentuk = new RoundRectangle2D.Double(0, 0, w, h, 26, 26);
                g2.setPaint(new GradientPaint(0, 0, new Color(18, 38, 82),
                        w, h, new Color(74, 110, 182)));
                g2.fill(bentuk);
                g2.clip(bentuk);
                Tema.hiasan(g2, w, h);
                g2.setColor(new Color(255, 255, 255, 40));
                g2.fill(new Ellipse2D.Double(w - 330, 14, 26, 26));
                g2.dispose();
            }
        };
        pita.setOpaque(false);
        pita.setLayout(new BoxLayout(pita, BoxLayout.Y_AXIS));
        pita.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        String hari = LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", new Locale("id", "ID")));
        JLabel tanggal = new JLabel(hari.toUpperCase());
        tanggal.setFont(Tema.font(Font.BOLD, 11));
        tanggal.setForeground(new Color(206, 220, 248));
        JLabel l1 = new JLabel("Selamat datang, " + role + "!");
        l1.setFont(Tema.font(Font.BOLD, 28));
        l1.setForeground(Color.WHITE);
        JLabel l2 = new JLabel("Pilih menu di samping atau pintasan di bawah untuk mulai bekerja.");
        l2.setFont(Tema.font(Font.PLAIN, 14));
        l2.setForeground(new Color(226, 234, 250));
        pita.add(tanggal);
        pita.add(Box.createVerticalStrut(6));
        pita.add(l1);
        pita.add(Box.createVerticalStrut(4));
        pita.add(l2);
        return pita;
    }

    private interface AksiKartu {
        void jalankan(Component sumber);
    }

    /** Kartu pintasan membulat dengan lingkaran ikon, naik halus saat disorot. */
    private static final class KartuMenu extends Tema.Kartu {

        private final Tema.Ikon ikon;
        private final Color aksen;
        private boolean disorot;

        KartuMenu(String judul, String deskripsi, Tema.Ikon ikon, Color aksen, AksiKartu aksi) {
            this.ikon = ikon;
            this.aksen = aksen;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(24, 26, 22, 26));
            setLayout(new BorderLayout(0, 6));

            JLabel a = new JLabel(judul);
            a.setFont(Tema.font(Font.BOLD, 19));
            a.setForeground(Tema.TEKS);
            JLabel b = new JLabel("<html>" + deskripsi + "</html>");
            b.setFont(Tema.font(Font.PLAIN, 13));
            b.setForeground(Tema.TEKS_REDUP);
            JPanel teks = new JPanel(new BorderLayout(0, 6));
            teks.setOpaque(false);
            teks.add(a, BorderLayout.NORTH);
            teks.add(b, BorderLayout.CENTER);
            add(teks, BorderLayout.SOUTH);

            final KartuMenu diri = this;
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e)) {   // klik kanan = pop up, bukan buka menu
                        aksi.jalankan(diri);
                    }
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    disorot = true;
                    setBackground(new Color(246, 249, 254));
                    setAksen(aksen);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    disorot = false;
                    setBackground(Color.WHITE);
                    setAksen(null);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = Tema.g2(g);
            int d = 58;
            int x = 30;
            int y = 26;
            g2.setColor(new Color(aksen.getRed(), aksen.getGreen(), aksen.getBlue(), disorot ? 60 : 38));
            g2.fill(new Ellipse2D.Double(x, y, d, d));
            Tema.gambarIkon(g2, ikon, x + 15, y + 15, 28, aksen.darker());
            // tanda panah "buka" di sudut kanan atas
            g2.setColor(disorot ? aksen.darker() : Tema.TEKS_REDUP);
            g2.setFont(Tema.font(Font.BOLD, 13));
            String buka = "Buka  →";
            g2.drawString(buka, getWidth() - 30 - g2.getFontMetrics().stringWidth(buka), 46);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------
    // Aksi menu
    // ------------------------------------------------------------------
    private void bukaMaster() {
        MasterMenu.tampilkan(this);
    }

    private void bukaPendaftaran() {
        new FormPendaftaran().setVisible(true);
    }

    /** [BARU - UAS III] Modul Kehadiran. */
    private void bukaKehadiran() {
        new FormKehadiran().setVisible(true);
    }

    private void bukaTransaksi() {
        new FormPembayaran().setVisible(true);
    }

    private void tampilkanMenuLaporan(Component sumber) {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem peserta = new JMenuItem("Laporan Peserta");
        JMenuItem pendaftaran = new JMenuItem("Laporan Pendaftaran");
        JMenuItem pembayaran = new JMenuItem("Laporan Pembayaran");
        peserta.setFont(Tema.font(Font.PLAIN, 13));
        pendaftaran.setFont(Tema.font(Font.PLAIN, 13));
        pembayaran.setFont(Tema.font(Font.PLAIN, 13));
        peserta.addActionListener(e -> report.ReportService.tampilkanLaporanPeserta());
        pendaftaran.addActionListener(e -> bukaPendaftaran());
        pembayaran.addActionListener(e -> bukaTransaksi());
        menu.add(peserta);
        menu.add(pendaftaran);
        menu.add(pembayaran);
        menu.show(sumber, 0, sumber.getHeight());
    }

    /** Buka Profil Saya (data dari sesi login). Hanya satu jendela profil pada satu waktu. */
    private void bukaProfil() {
        if (!Sesi.sudahLogin()) {
            JOptionPane.showMessageDialog(this,
                    "Sesi login tidak ditemukan. Silakan login kembali.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (jendelaProfil != null && jendelaProfil.isDisplayable()) {
            jendelaProfil.setState(Frame.NORMAL);
            jendelaProfil.toFront();
            return;
        }
        jendelaProfil = new ProfilSaya();
        jendelaProfil.setVisible(true);
    }

    private void logout() {
        Sesi.akhiri();
        new LoginPage().setVisible(true);
        // tutup dashboard beserta semua jendela lain yang masih terbuka (master, form, profil)
        for (Window w : Window.getWindows()) {
            if (!(w instanceof LoginPage)) {
                w.dispose();
            }
        }
    }
}