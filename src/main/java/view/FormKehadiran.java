package view;

import dao.KehadiranDAO;
import java.awt.Dimension;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Kehadiran;

/**
 * UAS III - Modul Kehadiran: mencatat kehadiran peserta pada setiap pertemuan kelas.
 * Tampilan mengikuti FormPembayaran: form + tombol di kartu kiri, tabel di kartu kanan,
 * klik baris tabel -> data muncul di input.
 */
public class FormKehadiran extends JFrame {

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

    private static final int KOL_ID = 0;
    private static final int KOL_ID_PENDAFTARAN = 1;
    private static final int KOL_NIM = 2;
    private static final int KOL_NAMA = 3;
    private static final int KOL_KELAS = 4;
    private static final int KOL_PERTEMUAN = 5;
    private static final int KOL_TANGGAL = 6;
    private static final int KOL_STATUS = 7;
    private static final int KOL_KETERANGAN = 8;

    private final KehadiranDAO dao = new KehadiranDAO();
    private int idTerpilih = -1;

    private final JComboBox<Item> cmbPendaftaran = Tema.gayaCombo(new JComboBox<Item>());
    private final JSpinner spnPertemuan = new JSpinner(new SpinnerNumberModel(1, 1, 40, 1));
    private final JTextField txtTanggal = Tema.gayaField(new JTextField(LocalDate.now().toString()));
    private final JComboBox<String> cmbStatus = Tema.gayaCombo(new JComboBox<String>(Kehadiran.STATUS));
    private final JTextField txtKeterangan = Tema.gayaField(new JTextField());
    private final JTextField txtCari = Tema.gayaField(new JTextField());

    private final JButton btnSimpan = Tema.tombolUtama("Simpan");
    private final JButton btnUbah = Tema.tombolUtama("Ubah");
    private final JButton btnHapus = Tema.tombolBahaya("Hapus");
    private final JButton btnReset = Tema.tombolSekunder("Reset");
    private final JButton btnCari = Tema.tombolUtama("Cari");

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "id_pendaftaran", "NIM", "Nama Peserta", "Kelas",
                "Pertemuan", "Tanggal", "Status", "Keterangan"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblKehadiran = new JTable(model);

    public FormKehadiran() {
        Tema.pasang();
        setTitle("Kehadiran - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        txtCari.setToolTipText("Cari NIM / nama peserta / kelas / status");
        txtTanggal.setToolTipText("Format yyyy-MM-dd, contoh 2026-11-02");
        spnPertemuan.setPreferredSize(new Dimension(10, Tema.TINGGI_INPUT));
        btnCari.setPreferredSize(new Dimension(90, Tema.TINGGI_TOMBOL));

        JPanel pertemuanTanggal = Tema.duaKolom("Pertemuan ke-", spnPertemuan, "Tanggal", txtTanggal);

        JPanel kartuForm = Tema.kartuForm("Form Kehadiran",
                new String[]{"Peserta / Pendaftaran", "", "Status", "Keterangan"},
                new JComponent[]{cmbPendaftaran, pertemuanTanggal, cmbStatus, txtKeterangan},
                btnSimpan, btnUbah, btnHapus, btnReset);

        JPanel kartuTabel = Tema.kartuTabel("Data Kehadiran", tblKehadiran,
                Tema.bilahCari(txtCari, btnCari));
        tblKehadiran.setAutoCreateRowSorter(true);
        tblKehadiran.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // id_pendaftaran tetap di model, tapi tidak ditampilkan
        tblKehadiran.removeColumn(tblKehadiran.getColumnModel().getColumn(KOL_ID_PENDAFTARAN));
        //                          ID  NIM  Nama Kelas Pert Tanggal Status Ket
        Tema.aturKolom(tblKehadiran, 45, 85, 150, 110, 80, 100, 80, 160);

        Tema.susunHalaman(this, "Kehadiran Peserta",
                "Catat kehadiran peserta pada setiap pertemuan kelas", kartuForm, kartuTabel);

        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> segarkanSemua());
        btnCari.addActionListener(e -> muatTabel());
        txtCari.addActionListener(e -> muatTabel());
        tblKehadiran.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblKehadiran.getSelectedRow() >= 0) {
                pilihBaris();
            }
        });

        aturTombol();
        if (muatCombo()) {
            muatTabel();
        }
    }

    // ---------------- memuat data ----------------
    private boolean muatCombo() {
        try {
            cmbPendaftaran.removeAllItems();
            for (Object[] r : dao.daftarPendaftaran()) {
                cmbPendaftaran.addItem(new Item((Integer) r[0], (String) r[1]));
            }
            return true;
        } catch (Exception ex) {
            tampilkanError("Gagal memuat daftar pendaftaran", ex);
            return false;
        }
    }

    private void muatTabel() {
        try {
            List<Kehadiran> data = dao.cari(txtCari.getText());
            model.setRowCount(0);
            for (Kehadiran x : data) {
                model.addRow(new Object[]{x.getIdKehadiran(), x.getIdPendaftaran(), x.getNim(),
                    x.getNamaPeserta(), x.getNamaKelas(), x.getPertemuan(), x.getTanggal(),
                    x.getStatus(), x.getKeterangan() == null ? "" : x.getKeterangan()});
            }
        } catch (Exception ex) {
            tampilkanError("Gagal memuat data kehadiran", ex);
        }
    }

    private void pilihBaris() {
        int b = tblKehadiran.convertRowIndexToModel(tblKehadiran.getSelectedRow());
        idTerpilih = Integer.parseInt(model.getValueAt(b, KOL_ID).toString());
        int idPendaftaran = Integer.parseInt(model.getValueAt(b, KOL_ID_PENDAFTARAN).toString());
        for (int i = 0; i < cmbPendaftaran.getItemCount(); i++) {
            if (cmbPendaftaran.getItemAt(i).id == idPendaftaran) {
                cmbPendaftaran.setSelectedIndex(i);
                break;
            }
        }
        spnPertemuan.setValue(Integer.parseInt(model.getValueAt(b, KOL_PERTEMUAN).toString()));
        txtTanggal.setText(String.valueOf(model.getValueAt(b, KOL_TANGGAL)));
        cmbStatus.setSelectedItem(String.valueOf(model.getValueAt(b, KOL_STATUS)));
        txtKeterangan.setText(String.valueOf(model.getValueAt(b, KOL_KETERANGAN)));
        aturTombol();
    }

    private void aturTombol() {
        boolean adaPilihan = idTerpilih > 0;
        btnSimpan.setEnabled(true);
        btnUbah.setEnabled(adaPilihan);
        btnHapus.setEnabled(adaPilihan);
    }

    // ---------------- aksi CRUD ----------------
    /** Baca & validasi input; mengembalikan null (setelah menampilkan peringatan) bila ada yang salah. */
    private Kehadiran baca() {
        Item p = (Item) cmbPendaftaran.getSelectedItem();
        if (p == null) {
            peringatan("Belum ada pendaftaran. Tambahkan pendaftaran terlebih dahulu.");
            return null;
        }
        Kehadiran x = new Kehadiran();
        try {
            x.setIdKehadiran(Math.max(idTerpilih, 0));
            x.setIdPendaftaran(p.id);
            try {
                spnPertemuan.commitEdit();
            } catch (java.text.ParseException ex) {
                throw new IllegalArgumentException("Pertemuan harus berupa angka 1-40");
            }
            x.setPertemuan(((Number) spnPertemuan.getValue()).intValue());
            try {
                x.setTanggal(Date.valueOf(LocalDate.parse(txtTanggal.getText().trim())));
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("Format tanggal harus yyyy-MM-dd, contoh 2026-11-02");
            }
            x.setStatus((String) cmbStatus.getSelectedItem());
            x.setKeterangan(txtKeterangan.getText());
        } catch (IllegalArgumentException ex) {
            peringatan(ex.getMessage());
            return null;
        }
        return x;
    }

    private void simpan() {
        Kehadiran x = baca();
        if (x == null) {
            return;
        }
        try {
            if (dao.sudahAda(x.getIdPendaftaran(), x.getPertemuan(), 0)) {
                peringatan("Kehadiran peserta ini pada pertemuan " + x.getPertemuan()
                        + " sudah dicatat. Pilih datanya di tabel lalu klik Ubah.");
                return;
            }
            dao.insert(x);
            muatTabel();
            resetForm();
            JOptionPane.showMessageDialog(this, "Kehadiran berhasil disimpan.");
        } catch (Exception ex) {
            tampilkanError("Gagal menyimpan kehadiran", ex);
        }
    }

    private void ubah() {
        if (idTerpilih <= 0) {
            peringatan("Pilih data kehadiran pada tabel terlebih dahulu.");
            return;
        }
        Kehadiran x = baca();
        if (x == null) {
            return;
        }
        try {
            if (dao.sudahAda(x.getIdPendaftaran(), x.getPertemuan(), idTerpilih)) {
                peringatan("Kehadiran peserta ini pada pertemuan " + x.getPertemuan() + " sudah dicatat.");
                return;
            }
            dao.update(x);
            muatTabel();
            resetForm();
            JOptionPane.showMessageDialog(this, "Kehadiran berhasil diubah.");
        } catch (Exception ex) {
            tampilkanError("Gagal mengubah kehadiran", ex);
        }
    }

    private void hapus() {
        if (idTerpilih <= 0) {
            peringatan("Pilih data kehadiran pada tabel terlebih dahulu.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this, "Hapus data kehadiran ID " + idTerpilih + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.delete(idTerpilih);
            muatTabel();
            resetForm();
        } catch (Exception ex) {
            tampilkanError("Gagal menghapus kehadiran", ex);
        }
    }

    private void resetForm() {
        idTerpilih = -1;
        spnPertemuan.setValue(1);
        txtTanggal.setText(LocalDate.now().toString());
        cmbStatus.setSelectedIndex(0);
        txtKeterangan.setText("");
        tblKehadiran.clearSelection();
        aturTombol();
    }

    /** Tombol Reset: kosongkan input + pencarian, muat ulang pilihan dan tabel. */
    private void segarkanSemua() {
        txtCari.setText("");
        resetForm();
        if (muatCombo()) {
            muatTabel();
        }
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private void tampilkanError(String judul, Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, judul + ":\n" + ex.getMessage(),
                "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormKehadiran().setVisible(true));
    }
}
