package view;

import java.awt.*;
import javax.swing.*;

/** Dialog pemilih data master: empat kartu pil bergaya tema hijau. */
public final class MasterMenu {

    private MasterMenu() {
    }

    public static void tampilkan(Component parent) {
        Tema.pasang();
        Window pemilik = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        if (pemilik == null && parent instanceof Window) {
            pemilik = (Window) parent;
        }
        final JDialog dlg = new JDialog(pemilik, "Master Data", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dlg.getContentPane().setBackground(Tema.LATAR);
        dlg.setLayout(new BorderLayout());
        dlg.add(Tema.header("Master Data", "Pilih data master yang akan dibuka"), BorderLayout.NORTH);

        JPanel kartu = Tema.kartu();
        kartu.setLayout(new GridLayout(2, 2, 12, 12));
        kartu.setBorder(BorderFactory.createEmptyBorder(24, 24, 26, 24));

        JButton bPeserta = Tema.tombolUtama("Peserta");
        JButton bKursus = Tema.tombolUtama("Kursus");
        JButton bKelas = Tema.tombolUtama("Kelas");
        JButton bInstruktur = Tema.tombolUtama("Instruktur");
        for (JButton b : new JButton[]{bPeserta, bKursus, bKelas, bInstruktur}) {
            b.setFont(Tema.font(Font.BOLD, 14));
            b.setPreferredSize(new Dimension(160, 46));
            kartu.add(b);
        }

        bPeserta.addActionListener(e -> { dlg.dispose(); new MasterPeserta().setVisible(true); });
        bKursus.addActionListener(e -> { dlg.dispose(); new MasterKursus().setVisible(true); });
        bKelas.addActionListener(e -> { dlg.dispose(); new MasterKelas().setVisible(true); });
        bInstruktur.addActionListener(e -> { dlg.dispose(); new MasterInstruktur().setVisible(true); });

        JPanel isi = new JPanel(new BorderLayout());
        isi.setOpaque(false);
        isi.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));
        isi.add(kartu, BorderLayout.CENTER);
        dlg.add(isi, BorderLayout.CENTER);

        dlg.pack();
        dlg.setMinimumSize(new Dimension(460, dlg.getHeight()));
        dlg.setLocationRelativeTo(parent);
        dlg.setVisible(true);
    }
}