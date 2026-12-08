package view;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicPanelUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;
import javax.swing.text.JTextComponent;

/**
 * Tema tampilan bersama SIKURSUS Desktop: "Biru Dongker".
 *
 * Ciri gaya: latar biru pucat, kartu putih membulat dengan bayangan halus,
 * tombol berbentuk pil, sidebar terang, header berupa pita membulat, serta
 * tabel berkepala biru muda. Semua form cukup memakai Tema.xxx() agar seragam.
 */
public final class Tema {

    // ------------------------------------------------------------------
    // Palet warna (variasi biru dongker)
    // ------------------------------------------------------------------
    public static final Color PRIMER        = new Color(31, 64, 122);
    public static final Color PRIMER_HOVER  = new Color(44, 84, 150);
    public static final Color PRIMER_GELAP  = new Color(16, 33, 68);
    public static final Color MINT          = new Color(224, 232, 247);
    public static final Color MINT_MUDA     = new Color(239, 243, 251);
    public static final Color LATAR         = new Color(243, 246, 252);
    public static final Color KARTU         = Color.WHITE;
    public static final Color GARIS         = new Color(213, 221, 238);
    public static final Color TEKS          = new Color(22, 33, 58);
    public static final Color TEKS_REDUP    = new Color(104, 118, 148);
    public static final Color SIDEBAR       = new Color(230, 236, 248);
    public static final Color SIDEBAR_HOVER = new Color(211, 222, 244);
    public static final Color BAHAYA        = new Color(205, 104, 92);
    public static final Color BAHAYA_HOVER  = new Color(186, 86, 74);
    public static final Color BARIS_GANJIL  = new Color(246, 248, 253);
    public static final Color PILIHAN       = new Color(203, 216, 243);

    // pita header (gradasi biru dongker)
    private static final Color PITA_1 = new Color(18, 38, 82);
    private static final Color PITA_2 = new Color(62, 96, 168);

    // ------------------------------------------------------------------
    // Ukuran standar (dipakai SEMUA halaman supaya seragam)
    // ------------------------------------------------------------------
    public static final int HALAMAN_LEBAR   = 1240;
    public static final int HALAMAN_TINGGI  = 720;
    public static final int HALAMAN_MIN_W   = 900;
    public static final int HALAMAN_MIN_H   = 520;
    public static final int FORM_LEBAR      = 340;   // lebar kartu form di kiri
    public static final int TINGGI_INPUT    = 38;    // tinggi field & combo
    public static final int TINGGI_TOMBOL   = 40;    // tinggi semua tombol

    private static boolean terpasang;

    static {
        pasang();
    }

    private Tema() {
    }

    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    // ------------------------------------------------------------------
    // Pemasangan tema ke Look & Feel Swing
    // ------------------------------------------------------------------
    /** Aman dipanggil berulang kali. Dipanggil otomatis saat class dimuat. */
    public static synchronized void pasang() {
        if (terpasang) {
            return;
        }
        terpasang = true;
        try {
            MetalLookAndFeel.setCurrentTheme(new TemaBiru());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception ignored) {
            // tetap lanjut dengan L&F bawaan
        }
        UIManager.put("OptionPane.messageFont", font(Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", font(Font.BOLD, 12));
        UIManager.put("OptionPane.messageForeground", TEKS);
        UIManager.put("OptionPane.yesButtonText", "Ya");
        UIManager.put("OptionPane.noButtonText", "Tidak");
        UIManager.put("OptionPane.cancelButtonText", "Batal");
        UIManager.put("OptionPane.okButtonText", "OK");
        UIManager.put("ToolTip.background", MINT_MUDA);
        UIManager.put("ToolTip.foreground", TEKS);
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(GARIS));
        UIManager.put("PopupMenu.border", BorderFactory.createLineBorder(GARIS));
        UIManager.put("MenuItem.selectionBackground", PILIHAN);
        UIManager.put("MenuItem.selectionForeground", PRIMER_GELAP);
        UIManager.put("ComboBox.selectionBackground", PILIHAN);
        UIManager.put("ComboBox.selectionForeground", PRIMER_GELAP);
        UIManager.put("List.selectionBackground", PILIHAN);
        UIManager.put("List.selectionForeground", PRIMER_GELAP);
        UIManager.put("TextField.selectionBackground", PILIHAN);
        UIManager.put("TextField.selectionForeground", PRIMER_GELAP);
        UIManager.put("PasswordField.selectionBackground", PILIHAN);
        UIManager.put("PasswordField.selectionForeground", PRIMER_GELAP);
        UIManager.put("Button.disabledText", TEKS_REDUP);
    }

    /** Tema Metal berwarna biru dongker, termasuk font Segoe UI. */
    private static final class TemaBiru extends DefaultMetalTheme {
        private final ColorUIResource p1 = new ColorUIResource(31, 64, 122);
        private final ColorUIResource p2 = new ColorUIResource(170, 188, 224);
        private final ColorUIResource p3 = new ColorUIResource(203, 216, 243);
        private final ColorUIResource s1 = new ColorUIResource(134, 152, 190);
        private final ColorUIResource s2 = new ColorUIResource(192, 203, 226);
        private final ColorUIResource s3 = new ColorUIResource(243, 246, 252);
        private final FontUIResource normal = new FontUIResource(font(Font.PLAIN, 13));
        private final FontUIResource tebal = new FontUIResource(font(Font.BOLD, 13));

        @Override public String getName() { return "Biru Dongker"; }
        @Override protected ColorUIResource getPrimary1() { return p1; }
        @Override protected ColorUIResource getPrimary2() { return p2; }
        @Override protected ColorUIResource getPrimary3() { return p3; }
        @Override protected ColorUIResource getSecondary1() { return s1; }
        @Override protected ColorUIResource getSecondary2() { return s2; }
        @Override protected ColorUIResource getSecondary3() { return s3; }
        @Override public ColorUIResource getBlack() { return new ColorUIResource(TEKS); }
        @Override public FontUIResource getControlTextFont() { return normal; }
        @Override public FontUIResource getSystemTextFont() { return normal; }
        @Override public FontUIResource getUserTextFont() { return normal; }
        @Override public FontUIResource getMenuTextFont() { return normal; }
        @Override public FontUIResource getWindowTitleFont() { return tebal; }
        @Override public FontUIResource getSubTextFont() { return new FontUIResource(font(Font.PLAIN, 12)); }
    }

    // ------------------------------------------------------------------
    // Utilitas gambar
    // ------------------------------------------------------------------
    static Graphics2D g2(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    private static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    /** Warna latar nyata di belakang komponen (melewati panel transparan). */
    static Color latarDi(Component c) {
        for (Component p = c.getParent(); p != null; p = p.getParent()) {
            if (p instanceof Kartu) {
                return KARTU;
            }
            if (p instanceof JComponent && ((JComponent) p).isOpaque()) {
                return p.getBackground();
            }
        }
        return LATAR;
    }

    /** Lukis lingkaran-lingkaran dekoratif transparan (motif daun/gelembung). */
    static void hiasan(Graphics2D g2, int w, int h) {
        g2.setColor(new Color(255, 255, 255, 34));
        g2.fill(new Ellipse2D.Double(w - 150, -70, 230, 230));
        g2.setColor(new Color(255, 255, 255, 24));
        g2.fill(new Ellipse2D.Double(w - 260, h - 70, 150, 150));
        g2.setColor(new Color(255, 255, 255, 20));
        g2.fill(new Ellipse2D.Double(w - 60, h - 55, 90, 90));
    }

    // ------------------------------------------------------------------
    // Ikon vektor sederhana
    // ------------------------------------------------------------------
    public enum Ikon { DATA, DAFTAR, KOIN, LAPORAN, KELUAR, DAUN, PROFIL }

    public static void gambarIkon(Graphics2D g, Ikon ikon, int x, int y, int s, Color warna) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        g2.setColor(warna);
        float sw = Math.max(1.6f, s / 11f);
        g2.setStroke(new BasicStroke(sw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (ikon) {
            case DATA:
                for (int i = 0; i < 3; i++) {
                    g2.draw(new RoundRectangle2D.Double(s * .12, s * (.14 + i * .29), s * .76, s * .2, s * .2, s * .2));
                }
                break;
            case DAFTAR:
                g2.draw(new RoundRectangle2D.Double(s * .2, s * .14, s * .6, s * .74, s * .14, s * .14));
                g2.draw(new RoundRectangle2D.Double(s * .36, s * .06, s * .28, s * .16, s * .08, s * .08));
                g2.drawLine((int) (s * .34), (int) (s * .44), (int) (s * .66), (int) (s * .44));
                g2.drawLine((int) (s * .34), (int) (s * .58), (int) (s * .66), (int) (s * .58));
                g2.drawLine((int) (s * .34), (int) (s * .72), (int) (s * .54), (int) (s * .72));
                break;
            case KOIN:
                g2.draw(new Ellipse2D.Double(s * .1, s * .1, s * .8, s * .8));
                g2.fill(new Ellipse2D.Double(s * .36, s * .36, s * .28, s * .28));
                break;
            case LAPORAN:
                g2.fill(new RoundRectangle2D.Double(s * .14, s * .5, s * .2, s * .38, s * .08, s * .08));
                g2.fill(new RoundRectangle2D.Double(s * .4, s * .26, s * .2, s * .62, s * .08, s * .08));
                g2.fill(new RoundRectangle2D.Double(s * .66, s * .12, s * .2, s * .76, s * .08, s * .08));
                break;
            case KELUAR:
                Path2D.Double pintu = new Path2D.Double();
                pintu.moveTo(s * .42, s * .14);
                pintu.lineTo(s * .18, s * .14);
                pintu.lineTo(s * .18, s * .86);
                pintu.lineTo(s * .42, s * .86);
                g2.draw(pintu);
                g2.drawLine((int) (s * .36), (int) (s * .5), (int) (s * .86), (int) (s * .5));
                g2.drawLine((int) (s * .86), (int) (s * .5), (int) (s * .7), (int) (s * .34));
                g2.drawLine((int) (s * .86), (int) (s * .5), (int) (s * .7), (int) (s * .66));
                break;
            case PROFIL:
                g2.draw(new Ellipse2D.Double(s * .32, s * .1, s * .36, s * .36));
                Path2D.Double bahu = new Path2D.Double();
                bahu.moveTo(s * .14, s * .9);
                bahu.quadTo(s * .14, s * .56, s * .5, s * .56);
                bahu.quadTo(s * .86, s * .56, s * .86, s * .9);
                g2.draw(bahu);
                break;
            case DAUN:
                Path2D.Double daun = new Path2D.Double();
                daun.moveTo(s * .14, s * .86);
                daun.quadTo(s * .06, s * .2, s * .88, s * .12);
                daun.quadTo(s * .8, s * .94, s * .14, s * .86);
                daun.closePath();
                g2.fill(daun);
                g2.setColor(new Color(255, 255, 255, 190));
                g2.drawLine((int) (s * .16), (int) (s * .84), (int) (s * .62), (int) (s * .38));
                break;
            default:
                break;
        }
        g2.dispose();
    }

    // ------------------------------------------------------------------
    // Tombol berbentuk pil
    // ------------------------------------------------------------------
    public enum Jenis { UTAMA, SEKUNDER, BAHAYA, MENU, MENU_BAHAYA }

    private static final class TombolUI extends BasicButtonUI {
        private final Jenis jenis;
        private final Ikon ikon;

        TombolUI(Jenis jenis, Ikon ikon) {
            this.jenis = jenis;
            this.ikon = ikon;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            ButtonModel m = b.getModel();
            boolean aktif = c.isEnabled();
            boolean hover = aktif && m.isRollover();
            boolean tekan = aktif && m.isArmed() && m.isPressed();
            int w = c.getWidth();
            int h = c.getHeight();
            Graphics2D g2 = g2(g);

            Color isi;
            Color garis = null;
            boolean menu = jenis == Jenis.MENU || jenis == Jenis.MENU_BAHAYA;
            switch (jenis) {
                case SEKUNDER:
                    isi = tekan ? MINT : hover ? MINT_MUDA : Color.WHITE;
                    garis = hover ? PRIMER : GARIS;
                    break;
                case BAHAYA:
                    isi = tekan ? BAHAYA_HOVER.darker() : hover ? BAHAYA_HOVER : BAHAYA;
                    break;
                case MENU:
                    isi = tekan || hover ? SIDEBAR_HOVER : null;
                    break;
                case MENU_BAHAYA:
                    isi = tekan || hover ? new Color(250, 226, 222) : null;
                    break;
                default:
                    isi = tekan ? PRIMER_GELAP : hover ? PRIMER_HOVER : PRIMER;
                    break;
            }
            if (!aktif && !menu) {
                isi = GARIS;
                garis = null;
            }

            int arc = menu ? 16 : h;
            if (isi != null) {
                g2.setColor(isi);
                g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
            }
            if (garis != null) {
                g2.setColor(garis);
                g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
            }
            if (menu && ikon != null) {
                Color warna = jenis == Jenis.MENU_BAHAYA ? BAHAYA : PRIMER;
                gambarIkon(g2, ikon, 16, (h - 20) / 2, 20, warna);
            }
            g2.dispose();
            super.paint(g, c);
        }
    }

    /** Terapkan gaya tombol pil ke tombol mana pun (juga tombol dari GUI Builder). */
    public static <T extends AbstractButton> T gayaTombol(T b, Jenis jenis, Ikon ikon) {
        b.setUI(new TombolUI(jenis, ikon));
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (jenis == Jenis.UTAMA || jenis == Jenis.SEKUNDER || jenis == Jenis.BAHAYA) {
            b.setHorizontalAlignment(SwingConstants.CENTER);
        }
        switch (jenis) {
            case UTAMA:
            case BAHAYA:
                b.setForeground(Color.WHITE);
                b.setFont(font(Font.BOLD, 13));
                b.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
                break;
            case SEKUNDER:
                b.setForeground(PRIMER_GELAP);
                b.setFont(font(Font.BOLD, 13));
                b.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
                break;
            case MENU_BAHAYA:
                b.setForeground(BAHAYA_HOVER);
                b.setFont(font(Font.PLAIN, 14));
                b.setHorizontalAlignment(SwingConstants.LEFT);
                b.setBorder(BorderFactory.createEmptyBorder(11, 50, 11, 14));
                break;
            default: // MENU
                b.setForeground(TEKS);
                b.setFont(font(Font.PLAIN, 14));
                b.setHorizontalAlignment(SwingConstants.LEFT);
                b.setBorder(BorderFactory.createEmptyBorder(11, 50, 11, 14));
                break;
        }
        return b;
    }

    public static JButton tombolUtama(String teks) {
        return gayaTombol(new JButton(teks), Jenis.UTAMA, null);
    }

    public static JButton tombolSekunder(String teks) {
        return gayaTombol(new JButton(teks), Jenis.SEKUNDER, null);
    }

    public static JButton tombolBahaya(String teks) {
        return gayaTombol(new JButton(teks), Jenis.BAHAYA, null);
    }

    /** Tombol menu sidebar: rata kiri, berikon, transparan sampai disorot. */
    public static JButton tombolMenu(String teks, Ikon ikon) {
        JButton b = gayaTombol(new JButton(teks), Jenis.MENU, ikon);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        return b;
    }

    public static JButton tombolMenuKeluar(String teks, Ikon ikon) {
        JButton b = gayaTombol(new JButton(teks), Jenis.MENU_BAHAYA, ikon);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        return b;
    }

    /** Menebak jenis tombol dari tulisannya (untuk form hasil GUI Builder). */
    private static Jenis tebakJenis(String teks) {
        String t = teks == null ? "" : teks.toLowerCase().replaceAll("<[^>]*>", "").trim();
        if (t.contains("hapus") || t.contains("delete") || t.contains("batal")) {
            return Jenis.BAHAYA;
        }
        if (t.contains("reset") || t.contains("resest") || t.contains("cari")
                || t.contains("muat") || t.contains("keluar") || t.contains("tutup")) {
            return Jenis.SEKUNDER;
        }
        return Jenis.UTAMA;
    }

    // ------------------------------------------------------------------
    // Kartu & header
    // ------------------------------------------------------------------
    /** Panel putih membulat dengan bayangan lembut. */
    public static class Kartu extends JPanel {
        private static final int R = 18;
        private Color aksen;

        public Kartu() {
            setOpaque(false);
            setBackground(KARTU);
            setBorder(BorderFactory.createEmptyBorder(24, 26, 26, 26));
        }

        public void setAksen(Color aksen) {
            this.aksen = aksen;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = g2(g);
            int w = getWidth();
            int h = getHeight();
            for (int i = 4; i >= 1; i--) {
                g2.setColor(new Color(20, 40, 90, 9));
                g2.fillRoundRect(4 - i, 4 - i, w - 8 + 2 * i, h - 8 + 2 * i, R + i, R + i);
            }
            g2.setColor(getBackground());
            g2.fillRoundRect(4, 2, w - 8, h - 8, R, R);
            g2.setColor(aksen != null ? aksen : GARIS);
            g2.drawRoundRect(4, 2, w - 9, h - 9, R, R);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static JPanel kartu() {
        return new Kartu();
    }

    /** Pita judul membulat (gradasi biru dongker) dengan judul dan subjudul. */
    public static JPanel header(String judul, String subjudul) {
        JPanel pembungkus = new JPanel(new BorderLayout());
        pembungkus.setOpaque(false);
        pembungkus.setBorder(BorderFactory.createEmptyBorder(16, 16, 0, 16));

        JPanel pita = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = g2(g);
                int w = getWidth();
                int h = getHeight();
                Shape bentuk = new RoundRectangle2D.Double(0, 0, w, h, 24, 24);
                g2.setPaint(new GradientPaint(0, 0, PITA_1, w, h, PITA_2));
                g2.fill(bentuk);
                g2.clip(bentuk);
                hiasan(g2, w, h);
                g2.dispose();
            }
        };
        pita.setOpaque(false);
        pita.setLayout(new BoxLayout(pita, BoxLayout.Y_AXIS));
        pita.setBorder(BorderFactory.createEmptyBorder(18, 30, 18, 30));

        JLabel l1 = new JLabel(judul);
        l1.setFont(font(Font.BOLD, 22));
        l1.setForeground(Color.WHITE);
        l1.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel l2 = new JLabel(subjudul);
        l2.setFont(font(Font.PLAIN, 13));
        l2.setForeground(new Color(222, 231, 250));
        l2.setAlignmentX(Component.LEFT_ALIGNMENT);
        pita.add(l1);
        pita.add(Box.createVerticalStrut(3));
        pita.add(l2);
        pembungkus.add(pita, BorderLayout.CENTER);
        return pembungkus;
    }

    /** Ubah panel hasil GUI Builder menjadi pita header membulat. */
    public static void jadikanHeader(JPanel p, JLabel... judul) {
        p.setOpaque(false);
        p.setUI(new BasicPanelUI() {
            @Override
            public void update(Graphics g, JComponent c) {
                Graphics2D g2 = g2(g);
                int w = c.getWidth();
                int h = c.getHeight();
                g2.setPaint(new GradientPaint(0, 0, PITA_1, w, h, PITA_2));
                g2.fillRect(0, 0, w, h);
                g2.clipRect(0, 0, w, h);
                hiasan(g2, w, h);
                g2.dispose();
            }
        });
        p.setOpaque(true);
        for (JLabel l : judul) {
            l.setFont(font(Font.BOLD, 22));
            l.setForeground(Color.WHITE);
        }
    }

    /** Judul besar untuk form tanpa pita header. */
    public static void jadikanJudul(JLabel l) {
        l.setFont(font(Font.BOLD, 20));
        l.setForeground(PRIMER_GELAP);
    }

    public static JLabel label(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(font(Font.BOLD, 11));
        l.setForeground(TEKS_REDUP);
        return l;
    }

    public static JLabel judulKartu(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(font(Font.BOLD, 17));
        l.setForeground(PRIMER_GELAP);
        return l;
    }

    /** Lencana kecil berlatar mint (mis. jumlah data). */
    public static JLabel lencana(String teks) {
        JLabel l = new JLabel(teks, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = g2(g);
                g2.setColor(MINT);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setOpaque(false);
        l.setFont(font(Font.BOLD, 12));
        l.setForeground(PRIMER_GELAP);
        l.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        return l;
    }

    // ------------------------------------------------------------------
    // Input
    // ------------------------------------------------------------------
    /** Border membulat; ketebalan/warna berubah saat fokus. */
    private static final class BorderBulat extends AbstractBorder {
        private final Color warna;
        private final int tebal;

        BorderBulat(Color warna, int tebal) {
            this.warna = warna;
            this.tebal = tebal;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = g2(g);
            Area sudut = new Area(new Rectangle(x, y, w, h));
            sudut.subtract(new Area(new RoundRectangle2D.Double(x, y, w - 1, h - 1, 14, 14)));
            g2.setColor(latarDi(c));
            g2.fill(sudut);
            g2.setColor(warna);
            g2.setStroke(new BasicStroke(tebal));
            float o = tebal / 2f;
            g2.draw(new RoundRectangle2D.Double(x + o, y + o, w - 1 - tebal, h - 1 - tebal, 14, 14));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(8, 13, 8, 13);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(8, 13, 8, 13);
            return insets;
        }
    }

    public static Border borderInput() {
        return new BorderBulat(GARIS, 1);
    }

    public static <T extends JTextComponent> T gayaField(final T f) {
        f.setFont(font(Font.PLAIN, 14));
        f.setForeground(TEKS);
        f.setBackground(Color.WHITE);
        f.setCaretColor(PRIMER_GELAP);
        f.setSelectionColor(PILIHAN);
        f.setSelectedTextColor(PRIMER_GELAP);
        f.setBorder(new BorderBulat(GARIS, 1));
        f.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                f.setBorder(new BorderBulat(PRIMER, 2));
            }

            @Override
            public void focusLost(FocusEvent e) {
                f.setBorder(new BorderBulat(GARIS, 1));
            }
        });
        if (f instanceof JTextField) {
            f.setPreferredSize(new Dimension(f.getPreferredSize().width, TINGGI_INPUT));
            f.setMinimumSize(new Dimension(40, TINGGI_INPUT));
        }
        return f;
    }

    /** Gaya untuk area teks banyak baris (ringkasan / hasil). */
    public static <T extends JTextComponent> T gayaArea(T a) {
        a.setFont(font(Font.PLAIN, 13));
        a.setForeground(TEKS);
        a.setBackground(MINT_MUDA);
        a.setCaretColor(PRIMER_GELAP);
        a.setSelectionColor(PILIHAN);
        a.setSelectedTextColor(PRIMER_GELAP);
        a.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        return a;
    }

    /** Combo box membulat, setinggi dan segaya dengan kolom isian (gayaField). */
    private static final class ComboUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override
                public void paint(Graphics g) {
                    Graphics2D g2 = g2(g);
                    int w = getWidth();
                    int h = getHeight();
                    g2.setColor(PRIMER_GELAP);
                    g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = w / 2;
                    int cy = h / 2;
                    g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                    g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                    g2.dispose();
                }
            };
            b.setBorder(BorderFactory.createEmptyBorder());
            b.setContentAreaFilled(false);
            b.setFocusable(false);
            b.setOpaque(false);
            b.setPreferredSize(new Dimension(26, TINGGI_INPUT));
            return b;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            g.setColor(Color.WHITE);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }

        /** Bawaan Swing memberi blok biru saat fokus; di sini tetap putih. */
        @Override
        public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            Component c = comboBox.getRenderer().getListCellRendererComponent(
                    listBox, comboBox.getSelectedItem(), -1, false, false);
            c.setFont(comboBox.getFont());
            c.setForeground(TEKS);
            c.setBackground(Color.WHITE);
            currentValuePane.paintComponent(g, c, comboBox,
                    bounds.x, bounds.y, bounds.width, bounds.height, c instanceof JPanel);
        }
    }

    public static <T extends JComboBox<?>> T gayaCombo(final T c) {
        c.setUI(new ComboUI());
        c.setFont(font(Font.PLAIN, 14));
        c.setBackground(Color.WHITE);
        c.setForeground(TEKS);
        c.setOpaque(false);
        c.setBorder(new BorderBulat(GARIS, 1));
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        c.setPreferredSize(new Dimension(c.getPreferredSize().width, TINGGI_INPUT));
        c.setMinimumSize(new Dimension(40, TINGGI_INPUT));
        @SuppressWarnings({"unchecked", "rawtypes"})
        JComboBox<Object> raw = (JComboBox) c;
        raw.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean selected, boolean fokus) {
                super.getListCellRendererComponent(list, value, index, selected, false);
                setBorder(index < 0 ? BorderFactory.createEmptyBorder()
                        : BorderFactory.createEmptyBorder(3, 4, 3, 4));
                setFont(font(Font.PLAIN, 14));
                if (selected && index >= 0) {
                    setBackground(PILIHAN);
                    setForeground(PRIMER_GELAP);
                } else {
                    setBackground(Color.WHITE);
                    setForeground(TEKS);
                }
                return this;
            }
        });
        c.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                c.setBorder(new BorderBulat(PRIMER, 2));
            }

            @Override
            public void focusLost(FocusEvent e) {
                c.setBorder(new BorderBulat(GARIS, 1));
            }
        });
        return c;
    }

    public static <T extends AbstractButton> T gayaPilihan(T b) {
        b.setFont(font(Font.PLAIN, 13));
        b.setForeground(TEKS);
        b.setOpaque(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ------------------------------------------------------------------
    // Tabel & scroll
    // ------------------------------------------------------------------
    public static void gayaTabel(JTable t) {
        t.setRowHeight(38);
        t.setFont(font(Font.PLAIN, 13));
        t.setForeground(TEKS);
        t.setBackground(Color.WHITE);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(new Color(230, 236, 247));
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(PILIHAN);
        t.setSelectionForeground(PRIMER_GELAP);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFillsViewportHeight(true);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        DefaultTableCellRenderer sel = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object v,
                    boolean selected, boolean fokus, int row, int col) {
                super.getTableCellRendererComponent(tbl, v, selected, false, row, col);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (selected) {
                    setBackground(PILIHAN);
                    setForeground(PRIMER_GELAP);
                } else {
                    setBackground(row % 2 == 0 ? Color.WHITE : BARIS_GANJIL);
                    setForeground(TEKS);
                }
                return this;
            }
        };
        t.setDefaultRenderer(Object.class, sel);
        t.setDefaultRenderer(Number.class, sel);

        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(h.getPreferredSize().width, 40));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object v,
                    boolean selected, boolean fokus, int row, int col) {
                super.getTableCellRendererComponent(tbl, v, false, false, row, col);
                setOpaque(true);
                setBackground(MINT);
                setForeground(PRIMER_GELAP);
                setFont(font(Font.BOLD, 12));
                setHorizontalAlignment(SwingConstants.LEFT);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(160, 180, 220)),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)));

                // Panah sorting: solid pada kolom yang sedang diurutkan,
                // samar (naik-turun) pada kolom lain yang bisa diurutkan.
                Icon ikon = null;
                javax.swing.RowSorter<?> rs = tbl.getRowSorter();
                if (rs != null) {
                    int kolomModel = tbl.convertColumnIndexToModel(col);
                    javax.swing.SortOrder urutan = javax.swing.SortOrder.UNSORTED;
                    for (javax.swing.RowSorter.SortKey k : rs.getSortKeys()) {
                        if (k.getColumn() == kolomModel) {
                            urutan = k.getSortOrder();
                            break;
                        }
                    }
                    ikon = new PanahUrut(urutan);
                }
                setIcon(ikon);
                setHorizontalTextPosition(SwingConstants.LEFT);
                setIconTextGap(6);
                return this;
            }
        });
    }

    /** Ikon panah sorting di header tabel (digambar sendiri agar sama di semua look and feel). */
    private static final class PanahUrut implements Icon {
        private final javax.swing.SortOrder urutan;

        PanahUrut(javax.swing.SortOrder urutan) {
            this.urutan = urutan;
        }

        @Override
        public int getIconWidth() {
            return 10;
        }

        @Override
        public int getIconHeight() {
            return 12;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean aktif = urutan != javax.swing.SortOrder.UNSORTED;
            g2.setColor(aktif ? PRIMER_GELAP : new Color(160, 180, 220));

            Path2D naik = new Path2D.Double();   // segitiga ke atas
            naik.moveTo(x + 5, y + 1);
            naik.lineTo(x + 9, y + 5.5);
            naik.lineTo(x + 1, y + 5.5);
            naik.closePath();

            Path2D turun = new Path2D.Double();  // segitiga ke bawah
            turun.moveTo(x + 1, y + 6.5);
            turun.lineTo(x + 9, y + 6.5);
            turun.lineTo(x + 5, y + 11);
            turun.closePath();

            if (urutan == javax.swing.SortOrder.ASCENDING) {
                g2.fill(naik);
            } else if (urutan == javax.swing.SortOrder.DESCENDING) {
                g2.fill(turun);
            } else {
                g2.fill(naik);
                g2.fill(turun);
            }
            g2.dispose();
        }
    }

    /**
     * Atur lebar kolom tabel (urut sesuai kolom yang TAMPIL). Lebar hanyalah
     * perbandingan: sisa ruang dibagi proporsional, header tidak terpotong
     * selama jumlahnya wajar. Kolom pertama (ID) otomatis dikunci sempit.
     */
    public static void aturKolom(JTable t, int... lebar) {
        for (int i = 0; i < lebar.length && i < t.getColumnCount(); i++) {
            javax.swing.table.TableColumn k = t.getColumnModel().getColumn(i);
            k.setPreferredWidth(lebar[i]);
            java.awt.FontMetrics fm = t.getTableHeader().getFontMetrics(font(Font.BOLD, 12));
            int judul = fm.stringWidth(String.valueOf(k.getHeaderValue())) + 24;
            k.setMinWidth(Math.min(lebar[i], Math.max(judul, 30)));
        }
        if (t.getColumnCount() > 0) {
            javax.swing.table.TableColumn id = t.getColumnModel().getColumn(0);
            id.setMaxWidth(Math.max(id.getPreferredWidth(), 56));
        }
    }

    /** Scrollbar tipis berujung bulat. */
    private static final class BarUI extends BasicScrollBarUI {
        @Override
        protected JButton createDecreaseButton(int orientation) {
            return nol();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return nol();
        }

        private JButton nol() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(MINT_MUDA);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = g2(g);
            g2.setColor(isThumbRollover() ? new Color(98, 120, 180) : new Color(156, 172, 210));
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 10, 10);
            g2.dispose();
        }
    }

    private static void gayaScrollBar(JScrollBar bar) {
        bar.setUI(new BarUI());
        bar.setPreferredSize(new Dimension(12, 12));
        bar.setUnitIncrement(16);
    }

    public static void gayaScroll(JScrollPane sp) {
        sp.setBorder(BorderFactory.createLineBorder(GARIS));
        sp.getViewport().setBackground(Color.WHITE);
        gayaScrollBar(sp.getVerticalScrollBar());
        gayaScrollBar(sp.getHorizontalScrollBar());
    }

    public static JScrollPane scroll(JComponent isi) {
        JScrollPane sp = new JScrollPane(isi);
        gayaScroll(sp);
        return sp;
    }

    // ------------------------------------------------------------------
    // Rangkaian siap pakai untuk halaman master / form sederhana
    // ------------------------------------------------------------------
    /** Bilah pencarian seragam (kolom isian + tombol Cari) untuk kartu tabel. */
    public static JPanel bilahCari(JTextField txt, JButton btn) {
        JPanel bilah = new JPanel(new BorderLayout(8, 0));
        bilah.setOpaque(false);
        bilah.setPreferredSize(new Dimension(340, TINGGI_TOMBOL));
        bilah.add(txt, BorderLayout.CENTER);
        bilah.add(btn, BorderLayout.EAST);
        return bilah;
    }

    /** Dua input berdampingan, masing-masing dengan label kecil sendiri. */
    public static JPanel duaKolom(String labelKiri, JComponent kiri, String labelKanan, JComponent kanan) {
        JPanel p = new JPanel(new GridLayout(1, 2, 10, 0));
        p.setOpaque(false);
        p.add(kolomBerlabel(labelKiri, kiri));
        p.add(kolomBerlabel(labelKanan, kanan));
        return p;
    }

    private static JPanel kolomBerlabel(String teks, JComponent isi) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = label(teks.toUpperCase());
        l.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 0));
        p.add(l, BorderLayout.NORTH);
        p.add(isi, BorderLayout.CENTER);
        return p;
    }

    /** Baris ringkasan "label ........ nilai" (nilai rata kanan). */
    public static JPanel barisNilai(String teks, JLabel nilai) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        JLabel l = new JLabel(teks);
        l.setFont(font(Font.PLAIN, 13));
        l.setForeground(TEKS_REDUP);
        nilai.setHorizontalAlignment(SwingConstants.RIGHT);
        p.add(l, BorderLayout.WEST);
        p.add(nilai, BorderLayout.EAST);
        return p;
    }

    /** Kartu form vertikal: judul, pasangan label + input, lalu deretan tombol. */
    public static JPanel kartuForm(String judul, String[] label, JComponent[] input, JButton... tombol) {
        JPanel k = kartu();
        k.setLayout(new GridBagLayout());
        k.setBorder(BorderFactory.createEmptyBorder(18, 26, 16, 26));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;

        int y = 0;
        g.gridy = y++;
        g.insets = new Insets(0, 0, 8, 0);
        k.add(judulKartu(judul), g);

        for (int i = 0; i < label.length; i++) {
            if (label[i] != null && !label[i].isEmpty()) {
                g.gridy = y++;
                g.insets = new Insets(0, 2, 4, 0);
                k.add(label(label[i].toUpperCase()), g);
            }
            g.gridy = y++;
            g.insets = new Insets(0, 0, 8, 0);
            k.add(input[i], g);
        }

        if (tombol.length > 0) {
            int kolom = tombol.length <= 2 ? tombol.length : 2;
            JPanel aksi = new JPanel(new GridBagLayout());
            aksi.setOpaque(false);
            for (int i = 0; i < tombol.length; i++) {
                GridBagConstraints c = new GridBagConstraints();
                c.gridx = i % kolom;
                c.gridy = i / kolom;
                c.weightx = 1;
                c.fill = GridBagConstraints.HORIZONTAL;
                c.insets = new Insets(i / kolom == 0 ? 0 : 8, i % kolom == 0 ? 0 : 5, 0, i % kolom == kolom - 1 ? 0 : 5);
                if (i == tombol.length - 1 && tombol.length % kolom == 1 && kolom > 1) {
                    c.gridwidth = kolom;
                    c.insets = new Insets(8, 0, 0, 0);
                }
                tombol[i].setPreferredSize(new Dimension(10, TINGGI_TOMBOL));
                aksi.add(tombol[i], c);
            }
            g.gridy = y++;
            g.insets = new Insets(8, 0, 0, 0);
            k.add(aksi, g);
        }

        g.gridy = y;
        g.weighty = 1;
        g.fill = GridBagConstraints.BOTH;
        k.add(Box.createGlue(), g);
        k.setPreferredSize(new Dimension(FORM_LEBAR, k.getPreferredSize().height));
        return k;
    }

    /** Kartu tabel: judul + lencana jumlah baris, (opsional) bilah atas, tabel. */
    public static JPanel kartuTabel(String judul, JTable tabel, JComponent bilahAtas) {
        JPanel k = kartu();
        k.setLayout(new BorderLayout(0, 14));

        JPanel atas = new JPanel(new BorderLayout(12, 0));
        atas.setOpaque(false);
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kiri.setOpaque(false);
        kiri.add(judulKartu(judul));
        final JLabel jumlah = lencana("0 data");
        kiri.add(jumlah);
        atas.add(kiri, BorderLayout.WEST);
        if (bilahAtas != null) {
            atas.add(bilahAtas, BorderLayout.EAST);
        }
        k.add(atas, BorderLayout.NORTH);

        gayaTabel(tabel);
        k.add(scroll(tabel), BorderLayout.CENTER);

        final javax.swing.event.TableModelListener pantau =
                e -> jumlah.setText(tabel.getModel().getRowCount() + " data");
        tabel.getModel().addTableModelListener(pantau);
        // jika model tabel diganti belakangan, pantau model yang baru
        tabel.addPropertyChangeListener("model", e -> {
            if (e.getOldValue() instanceof TableModel) {
                ((TableModel) e.getOldValue()).removeTableModelListener(pantau);
            }
            tabel.getModel().addTableModelListener(pantau);
            pantau.tableChanged(null);
        });
        pantau.tableChanged(null);
        return k;
    }

    /** Susun halaman: pita header di atas, kartu form di kiri, kartu tabel di kanan. */
    /** Atur ukuran jendela: ukuran standar, tapi tidak pernah melebihi layar. */
    public static void sesuaikanUkuran(JFrame f, int w, int h, int minW, int minH) {
        Rectangle layar = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int lebar = Math.min(w, layar.width - 10);
        int tinggi = Math.min(h, layar.height - 10);
        f.setSize(lebar, tinggi);
        f.setMinimumSize(new Dimension(Math.min(minW, lebar), Math.min(minH, tinggi)));
        f.setLocationRelativeTo(null);
    }

    /** Pembungkus yang melar mengikuti tinggi jendela, dan menggulir bila terlalu pendek. */
    private static final class PanelGulir extends JPanel implements Scrollable {
        PanelGulir(JComponent isi) {
            super(new BorderLayout());
            setOpaque(false);
            add(isi, BorderLayout.CENTER);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 24; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 120; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport
                    && getParent().getHeight() >= getPreferredSize().height;
        }
    }

    /** Susun halaman: pita header di atas, kartu form di kiri, kartu tabel di kanan. */
    public static void susunHalaman(JFrame f, String judul, String sub, JComponent kiri, JComponent kanan) {
        sesuaikanUkuran(f, HALAMAN_LEBAR, HALAMAN_TINGGI, HALAMAN_MIN_W, HALAMAN_MIN_H);
        f.getContentPane().setBackground(LATAR);
        f.setLayout(new BorderLayout());
        f.add(header(judul, sub), BorderLayout.NORTH);

        JScrollPane gulir = new JScrollPane(new PanelGulir(kiri),
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        gulir.setBorder(null);
        gulir.setOpaque(false);
        gulir.getViewport().setOpaque(false);
        gulir.getVerticalScrollBar().setUnitIncrement(16);
        gayaScrollBar(gulir.getVerticalScrollBar());
        gulir.setPreferredSize(new Dimension(kiri.getPreferredSize().width + 12, 0));

        JPanel isi = new JPanel(new BorderLayout(14, 0));
        isi.setOpaque(false);
        isi.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        isi.add(gulir, BorderLayout.WEST);
        isi.add(kanan, BorderLayout.CENTER);
        f.add(isi, BorderLayout.CENTER);
    }

    // ------------------------------------------------------------------
    // Pemoles otomatis untuk form hasil GUI Builder (NetBeans)
    // ------------------------------------------------------------------
    /**
     * Menyeragamkan seluruh komponen sebuah form tanpa mengubah layout/logika:
     * latar, label, kolom isian, pilihan, tombol, tabel, dan scroll.
     */
    public static void percantik(JFrame f) {
        f.getContentPane().setBackground(LATAR);
        terapkan(f.getContentPane(), false);
    }

    private static void terapkan(Component c, boolean dalamHeader) {
        boolean header = dalamHeader;

        if (c instanceof JPanel && !(c instanceof Kartu)) {
            JPanel p = (JPanel) c;
            if (sudahHeader(p)) {
                header = true;
            } else if (p.isOpaque()) {
                p.setBackground(LATAR);
            }
        } else if (c instanceof JLabel) {
            JLabel l = (JLabel) c;
            if (!header) {
                l.setFont(font(l.getFont().isBold() ? Font.BOLD : Font.PLAIN, 13));
                l.setForeground(TEKS);
            }
        } else if (c instanceof JButton) {
            JButton b = (JButton) c;
            gayaTombol(b, tebakJenis(b.getText()), null);
            b.setText(b.getText().replaceAll("<[^>]*>", ""));
            // ukuran tombol dari GUI Builder tetap, jadi padding dibuat ramping
            b.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        } else if (c instanceof JTextField) {
            gayaField((JTextField) c);
        } else if (c instanceof JTextComponent) {
            gayaArea((JTextComponent) c);
        } else if (c instanceof JComboBox) {
            gayaCombo((JComboBox<?>) c);
        } else if (c instanceof AbstractButton) {
            gayaPilihan((AbstractButton) c);
        } else if (c instanceof JTable) {
            gayaTabel((JTable) c);
        } else if (c instanceof JScrollPane) {
            gayaScroll((JScrollPane) c);
        }

        if (c instanceof Container && !(c instanceof JComboBox) && !(c instanceof JTable)) {
            for (Component anak : ((Container) c).getComponents()) {
                terapkan(anak, header);
            }
        }
    }

    private static boolean sudahHeader(JPanel p) {
        return p.getUI() != null && p.getUI().getClass() != BasicPanelUI.class
                && p.getUI().getClass().getName().startsWith("view.Tema");
    }
}