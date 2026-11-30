package view;

import dao.KursusDAO;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MasterKursus extends JFrame {

    private final KursusDAO dao = new KursusDAO();
    private int idTerpilih = -1;

    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JComboBox<String> cmbLevel = new JComboBox<String>();
    private final JTextField txtBiaya = new JTextField();
    private final JTextField txtCari = new JTextField();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Kode", "Nama Kursus", "Level", "Biaya"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private JButton btnUbah;
    private JButton btnHapus;

    public MasterKursus() {
        Tema.pasang();
        setTitle("Master Data Kursus - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        Tema.gayaField(txtKode);
        Tema.gayaField(txtNama);
        Tema.gayaField(txtBiaya);
        Tema.gayaField(txtCari);
        Tema.gayaCombo(cmbLevel);
        for (String lv : dao.daftarLevel()) {
            cmbLevel.addItem(lv);
        }

        JButton btnSimpan = Tema.tombolUtama("Simpan");
        btnUbah = Tema.tombolUtama("Ubah");
        btnHapus = Tema.tombolBahaya("Hapus");
        JButton btnReset = Tema.tombolSekunder("Reset");
        JButton btnCari = Tema.tombolUtama("Cari");

        JPanel kartuForm = Tema.kartuForm("Input Kursus",
                new String[]{"Kode Kursus", "Nama Kursus", "Level", "Biaya (Rp)"},
                new JComponent[]{txtKode, txtNama, cmbLevel, txtBiaya},
                btnSimpan, btnUbah, btnHapus, btnReset);

        JPanel bilahCari = Tema.bilahCari(txtCari, btnCari);

        JPanel kartuTabel = Tema.kartuTabel("Daftar Kursus", tabel, bilahCari);
        tabel.setAutoCreateRowSorter(true);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        //                 ID  Kode Nama Level Biaya
        Tema.aturKolom(tabel, 50, 90, 280, 110, 130);

        Tema.susunHalaman(this, "Master Data Kursus",
                "Kelola daftar kursus: kode, nama, level, dan biaya", kartuForm, kartuTabel);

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
                r[4] = rupiah((BigDecimal) r[4]);
                model.addRow(r);
            }
        } catch (Exception ex) {
            error("Gagal memuat data kursus", ex);
        }
    }

    private void pilihBaris() {
        int b = tabel.convertRowIndexToModel(tabel.getSelectedRow());
        idTerpilih = Integer.parseInt(model.getValueAt(b, 0).toString());
        txtKode.setText(String.valueOf(model.getValueAt(b, 1)));
        txtNama.setText(String.valueOf(model.getValueAt(b, 2)));
        cmbLevel.setSelectedItem(String.valueOf(model.getValueAt(b, 3)));
        txtBiaya.setText(String.valueOf(model.getValueAt(b, 4)).replaceAll("[^0-9]", ""));
        aturTombol();
    }

    /** Ubah/Hapus aktif hanya jika ada baris dipilih. */
    private void aturTombol() {
        btnUbah.setEnabled(idTerpilih > 0);
        btnHapus.setEnabled(idTerpilih > 0);
    }

    /** Validasi input; mengembalikan biaya, atau null jika ada yang salah. */
    private BigDecimal validasi() {
        if (txtKode.getText().trim().isEmpty() || txtNama.getText().trim().isEmpty()
                || cmbLevel.getSelectedItem() == null) {
            peringatan("Kode, nama, dan level kursus wajib diisi!");
            return null;
        }
        String angka = txtBiaya.getText().replaceAll("[^0-9]", "");
        if (angka.isEmpty() || new BigDecimal(angka).signum() <= 0) {
            peringatan("Biaya harus berupa angka lebih dari 0.");
            txtBiaya.requestFocus();
            return null;
        }
        return new BigDecimal(angka);
    }

    private void simpan() {
        BigDecimal biaya = validasi();
        if (biaya == null) {
            return;
        }
        try {
            dao.insert(txtKode.getText().trim(), txtNama.getText().trim(),
                    (String) cmbLevel.getSelectedItem(), biaya);
            muatTabel();
            resetForm();
            JOptionPane.showMessageDialog(this, "Data kursus berhasil ditambahkan!");
        } catch (Exception ex) {
            error("Gagal menyimpan kursus (kode mungkin sudah dipakai)", ex);
        }
    }

    private void ubah() {
        if (idTerpilih < 0) {
            peringatan("Pilih data kursus pada tabel terlebih dahulu.");
            return;
        }
        BigDecimal biaya = validasi();
        if (biaya == null) {
            return;
        }
        try {
            dao.update(idTerpilih, txtKode.getText().trim(), txtNama.getText().trim(),
                    (String) cmbLevel.getSelectedItem(), biaya);
            muatTabel();
            resetForm();
            JOptionPane.showMessageDialog(this, "Data kursus berhasil diubah!");
        } catch (Exception ex) {
            error("Gagal mengubah kursus", ex);
        }
    }

    private void hapus() {
        if (idTerpilih < 0) {
            peringatan("Pilih data kursus pada tabel terlebih dahulu.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus kursus ID " + idTerpilih + "?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.delete(idTerpilih);
            muatTabel();
            resetForm();
        } catch (Exception ex) {
            error("Gagal menghapus (kemungkinan kursus sudah dipakai di data kelas)", ex);
        }
    }

    private void resetForm() {
        idTerpilih = -1;
        txtKode.setText("");
        txtNama.setText("");
        txtBiaya.setText("");
        if (cmbLevel.getItemCount() > 0) {
            cmbLevel.setSelectedIndex(0);
        }
        tabel.clearSelection();
        aturTombol();
        txtKode.requestFocus();
    }

    private static String rupiah(BigDecimal v) {
        if (v == null) {
            return "Rp 0";
        }
        return String.format(Locale.US, "Rp %,.0f", v.doubleValue()).replace(',', '.');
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
        SwingUtilities.invokeLater(() -> new MasterKursus().setVisible(true));
    }
}