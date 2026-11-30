package view;

import dao.InstrukturDAO;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MasterInstruktur extends JFrame {

    private final InstrukturDAO dao = new InstrukturDAO();
    private int idTerpilih = -1;

    private final JTextField txtNama = new JTextField();
    private final JTextField txtKeahlian = new JTextField();
    private final JTextField txtNoHp = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtCari = new JTextField();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nama Instruktur", "Keahlian", "Nomor HP", "Email"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private JButton btnUbah;
    private JButton btnHapus;

    public MasterInstruktur() {
        Tema.pasang();
        setTitle("Master Data Instruktur - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        Tema.gayaField(txtNama);
        Tema.gayaField(txtKeahlian);
        Tema.gayaField(txtNoHp);
        Tema.gayaField(txtEmail);
        Tema.gayaField(txtCari);

        JButton btnSimpan = Tema.tombolUtama("Simpan");
        btnUbah = Tema.tombolUtama("Ubah");
        btnHapus = Tema.tombolBahaya("Hapus");
        JButton btnReset = Tema.tombolSekunder("Reset");
        JButton btnCari = Tema.tombolUtama("Cari");

        JPanel kartuForm = Tema.kartuForm("Input Instruktur",
                new String[]{"Nama Instruktur", "Keahlian", "Nomor HP", "Email"},
                new JComponent[]{txtNama, txtKeahlian, txtNoHp, txtEmail},
                btnSimpan, btnUbah, btnHapus, btnReset);

        JPanel bilahCari = Tema.bilahCari(txtCari, btnCari);

        JPanel kartuTabel = Tema.kartuTabel("Daftar Instruktur", tabel, bilahCari);
        tabel.setAutoCreateRowSorter(true);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        //                 ID  Nama Keahlian NoHP Email
        Tema.aturKolom(tabel, 50, 200, 180, 120, 220);

        Tema.susunHalaman(this, "Master Data Instruktur",
                "Kelola data instruktur: keahlian dan kontak", kartuForm, kartuTabel);

        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> muatTabel());
        txtCari.addActionListener(e -> muatTabel());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabel.getSelectedRow() >= 0) {
                pilihBaris();
            }
        });

        aturTombol();
        muatTabel();
    }

    private void muatTabel() {
        try {
            List<Object[]> data = dao.daftar(txtCari.getText());
            model.setRowCount(0);
            for (Object[] r : data) {
                model.addRow(r);
            }
        } catch (Exception ex) {
            error("Gagal memuat data instruktur", ex);
        }
    }

    private void pilihBaris() {
        int b = tabel.convertRowIndexToModel(tabel.getSelectedRow());
        idTerpilih = Integer.parseInt(model.getValueAt(b, 0).toString());
        txtNama.setText(teks(model.getValueAt(b, 1)));
        txtKeahlian.setText(teks(model.getValueAt(b, 2)));
        txtNoHp.setText(teks(model.getValueAt(b, 3)));
        txtEmail.setText(teks(model.getValueAt(b, 4)));
        aturTombol();
    }

    /** Ubah/Hapus aktif hanya jika ada baris dipilih. */
    private void aturTombol() {
        btnUbah.setEnabled(idTerpilih > 0);
        btnHapus.setEnabled(idTerpilih > 0);
    }

    private static String teks(Object o) {
        return o == null ? "" : o.toString();
    }

    private boolean valid() {
        if (txtNama.getText().trim().isEmpty() || txtKeahlian.getText().trim().isEmpty()
                || txtNoHp.getText().trim().isEmpty()) {
            peringatan("Nama, keahlian, dan nomor HP wajib diisi!");
            return false;
        }
        String email = txtEmail.getText().trim();
        if (!email.isEmpty() && !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            peringatan("Format email tidak valid.");
            txtEmail.requestFocus();
            return false;
        }
        return true;
    }

    private void simpan() {
        if (!valid()) {
            return;
        }
        try {
            dao.insert(txtNama.getText().trim(), txtKeahlian.getText().trim(),
                    txtNoHp.getText().trim(), txtEmail.getText().trim());
            muatTabel();
            resetForm();
            JOptionPane.showMessageDialog(this, "Data instruktur berhasil ditambahkan!");
        } catch (Exception ex) {
            error("Gagal menyimpan instruktur", ex);
        }
    }

    private void ubah() {
        if (idTerpilih < 0) {
            peringatan("Pilih data instruktur pada tabel terlebih dahulu.");
            return;
        }
        if (!valid()) {
            return;
        }
        try {
            dao.update(idTerpilih, txtNama.getText().trim(), txtKeahlian.getText().trim(),
                    txtNoHp.getText().trim(), txtEmail.getText().trim());
            muatTabel();
            resetForm();
            JOptionPane.showMessageDialog(this, "Data instruktur berhasil diubah!");
        } catch (Exception ex) {
            error("Gagal mengubah instruktur", ex);
        }
    }

    private void hapus() {
        if (idTerpilih < 0) {
            peringatan("Pilih data instruktur pada tabel terlebih dahulu.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus instruktur ID " + idTerpilih + "?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.delete(idTerpilih);
            muatTabel();
            resetForm();
        } catch (Exception ex) {
            error("Gagal menghapus (kemungkinan instruktur sudah dipakai di data kelas)", ex);
        }
    }

    private void resetForm() {
        idTerpilih = -1;
        txtNama.setText("");
        txtKeahlian.setText("");
        txtNoHp.setText("");
        txtEmail.setText("");
        tabel.clearSelection();
        aturTombol();
        txtNama.requestFocus();
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private void error(String judul, Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, judul + ":\n" + ex.getMessage(),
                "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MasterInstruktur().setVisible(true));
    }
}