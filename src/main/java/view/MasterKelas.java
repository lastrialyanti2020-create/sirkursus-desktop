package view;

import dao.KelasDAO;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MasterKelas extends JFrame {

    /** Pasangan id + teks untuk isi JComboBox. */
    private static class Item {
        final int id;
        final String label;

        Item(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final KelasDAO dao = new KelasDAO();
    private int idTerpilih = -1;

    private final JTextField txtNama = new JTextField();
    private final JComboBox<Item> cmbKursus = new JComboBox<Item>();
    private final JComboBox<Item> cmbInstruktur = new JComboBox<Item>();
    private final JTextField txtTanggalMulai = new JTextField(LocalDate.now().toString());
    private final JTextField txtKapasitas = new JTextField();
    private final JTextField txtCari = new JTextField();

    // kolom 6 & 7 (id_kursus, id_instruktur) disimpan di model tetapi disembunyikan
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nama Kelas", "Kursus", "Instruktur", "Tanggal Mulai",
                "Kapasitas", "id_kursus", "id_instruktur"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private JButton btnUbah;
    private JButton btnHapus;

    public MasterKelas() {
        Tema.pasang();
        setTitle("Master Data Kelas - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        Tema.gayaField(txtNama);
        Tema.gayaCombo(cmbKursus);
        Tema.gayaCombo(cmbInstruktur);
        Tema.gayaField(txtTanggalMulai);
        Tema.gayaField(txtKapasitas);
        Tema.gayaField(txtCari);

        JButton btnSimpan = Tema.tombolUtama("Simpan");
        btnUbah = Tema.tombolUtama("Ubah");
        btnHapus = Tema.tombolBahaya("Hapus");
        JButton btnReset = Tema.tombolSekunder("Reset");
        JButton btnCari = Tema.tombolUtama("Cari");

        JPanel kartuForm = Tema.kartuForm("Input Kelas",
                new String[]{"Nama Kelas", "Kursus", "Instruktur",
                    "Tanggal Mulai (yyyy-MM-dd)", "Kapasitas"},
                new JComponent[]{txtNama, cmbKursus, cmbInstruktur, txtTanggalMulai, txtKapasitas},
                btnSimpan, btnUbah, btnHapus, btnReset);

        JPanel bilahCari = Tema.bilahCari(txtCari, btnCari);

        JPanel kartuTabel = Tema.kartuTabel("Daftar Kelas", tabel, bilahCari);
        tabel.setAutoCreateRowSorter(true);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // sembunyikan kolom id relasi (data tetap ada di model)
        tabel.removeColumn(tabel.getColumnModel().getColumn(7));
        tabel.removeColumn(tabel.getColumnModel().getColumn(6));
        //                 ID  Kelas Kursus Instr. TglMulai Kapasitas
        Tema.aturKolom(tabel, 50, 150, 220, 160, 110, 85);

        Tema.susunHalaman(this, "Master Data Kelas",
                "Kelola kelas: kursus, instruktur, tanggal mulai, dan kapasitas", kartuForm, kartuTabel);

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
        if (muatCombo()) {
            muatTabel();
        }
    }

    private boolean muatCombo() {
        try {
            cmbKursus.removeAllItems();
            for (Object[] r : dao.daftarKursus()) {
                cmbKursus.addItem(new Item((Integer) r[0], (String) r[1]));
            }
            cmbInstruktur.removeAllItems();
            for (Object[] r : dao.daftarInstruktur()) {
                cmbInstruktur.addItem(new Item((Integer) r[0], (String) r[1]));
            }
            return true;
        } catch (Exception ex) {
            error("Gagal memuat pilihan kursus/instruktur", ex);
            return false;
        }
    }

    private void muatTabel() {
        try {
            List<Object[]> data = dao.daftar(txtCari.getText());
            model.setRowCount(0);
            for (Object[] r : data) {
                model.addRow(r);
            }
        } catch (Exception ex) {
            error("Gagal memuat data kelas", ex);
        }
    }

    private void pilihBaris() {
        int b = tabel.convertRowIndexToModel(tabel.getSelectedRow());
        idTerpilih = Integer.parseInt(model.getValueAt(b, 0).toString());
        txtNama.setText(String.valueOf(model.getValueAt(b, 1)));
        txtTanggalMulai.setText(String.valueOf(model.getValueAt(b, 4)));
        txtKapasitas.setText(String.valueOf(model.getValueAt(b, 5)));
        pilihItem(cmbKursus, Integer.parseInt(model.getValueAt(b, 6).toString()));
        pilihItem(cmbInstruktur, Integer.parseInt(model.getValueAt(b, 7).toString()));
        aturTombol();
    }

    /** Ubah/Hapus aktif hanya jika ada baris dipilih. */
    private void aturTombol() {
        btnUbah.setEnabled(idTerpilih > 0);
        btnHapus.setEnabled(idTerpilih > 0);
    }

    private static void pilihItem(JComboBox<Item> c, int id) {
        for (int i = 0; i < c.getItemCount(); i++) {
            if (c.getItemAt(i).id == id) {
                c.setSelectedIndex(i);
                return;
            }
        }
    }

    /** Validasi input; mengembalikan {tanggal, kapasitas} atau null jika ada yang salah. */
    private Object[] validasi() {
        if (txtNama.getText().trim().isEmpty()) {
            peringatan("Nama kelas wajib diisi!");
            txtNama.requestFocus();
            return null;
        }
        if (cmbKursus.getSelectedItem() == null || cmbInstruktur.getSelectedItem() == null) {
            peringatan("Pilih kursus dan instruktur terlebih dahulu.\n"
                    + "Jika kosong, isi dulu Master Kursus dan Master Instruktur.");
            return null;
        }
        java.sql.Date tgl;
        try {
            tgl = java.sql.Date.valueOf(LocalDate.parse(txtTanggalMulai.getText().trim()));
        } catch (DateTimeParseException ex) {
            peringatan("Format tanggal mulai harus yyyy-MM-dd, contoh 2026-11-01.");
            txtTanggalMulai.requestFocus();
            return null;
        }
        int kapasitas;
        try {
            kapasitas = Integer.parseInt(txtKapasitas.getText().trim());
        } catch (NumberFormatException ex) {
            kapasitas = 0;
        }
        if (kapasitas <= 0) {
            peringatan("Kapasitas harus berupa angka lebih dari 0.");
            txtKapasitas.requestFocus();
            return null;
        }
        return new Object[]{tgl, Integer.valueOf(kapasitas)};
    }

    private void simpan() {
        Object[] v = validasi();
        if (v == null) {
            return;
        }
        try {
            dao.insert(((Item) cmbKursus.getSelectedItem()).id,
                    ((Item) cmbInstruktur.getSelectedItem()).id,
                    txtNama.getText().trim(), (java.sql.Date) v[0], (Integer) v[1]);
            muatTabel();
            resetForm();
            JOptionPane.showMessageDialog(this, "Data kelas berhasil ditambahkan!");
        } catch (Exception ex) {
            error("Gagal menyimpan kelas", ex);
        }
    }

    private void ubah() {
        if (idTerpilih < 0) {
            peringatan("Pilih data kelas pada tabel terlebih dahulu.");
            return;
        }
        Object[] v = validasi();
        if (v == null) {
            return;
        }
        try {
            dao.update(idTerpilih, ((Item) cmbKursus.getSelectedItem()).id,
                    ((Item) cmbInstruktur.getSelectedItem()).id,
                    txtNama.getText().trim(), (java.sql.Date) v[0], (Integer) v[1]);
            muatTabel();
            resetForm();
            JOptionPane.showMessageDialog(this, "Data kelas berhasil diubah!");
        } catch (Exception ex) {
            error("Gagal mengubah kelas", ex);
        }
    }

    private void hapus() {
        if (idTerpilih < 0) {
            peringatan("Pilih data kelas pada tabel terlebih dahulu.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus kelas ID " + idTerpilih + "?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.delete(idTerpilih);
            muatTabel();
            resetForm();
        } catch (Exception ex) {
            error("Gagal menghapus (kemungkinan kelas sudah punya data pendaftaran)", ex);
        }
    }

    private void resetForm() {
        idTerpilih = -1;
        txtNama.setText("");
        txtKapasitas.setText("");
        txtTanggalMulai.setText(LocalDate.now().toString());
        if (cmbKursus.getItemCount() > 0) {
            cmbKursus.setSelectedIndex(0);
        }
        if (cmbInstruktur.getItemCount() > 0) {
            cmbInstruktur.setSelectedIndex(0);
        }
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
        SwingUtilities.invokeLater(() -> new MasterKelas().setVisible(true));
    }
}