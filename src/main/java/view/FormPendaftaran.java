package view;

import dao.PendaftaranDAO;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import report.ReportService;

/**
 * Form Pendaftaran (Pertemuan 13).
 * Tampilan dan alur sama seperti halaman Master:
 * form + semua tombol di kartu kiri, tabel di kartu kanan,
 * klik baris tabel -> data muncul di input.
 */
public class FormPendaftaran extends JFrame {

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

    // kolom model tabel
    private static final int KOL_ID = 0;
    private static final int KOL_NIM = 1;
    private static final int KOL_KELAS = 3;
    private static final int KOL_TANGGAL = 5;
    private static final int KOL_STATUS = 6;
    private static final int KOL_ID_PESERTA = 7;   // disembunyikan
    private static final int KOL_ID_KELAS = 8;     // disembunyikan

    private final PendaftaranDAO dao = new PendaftaranDAO();
    private int idTerpilih = -1;
    private boolean sedangIsi = false;

    // ---- input ----
    // peserta & kelas DIKETIK (seperti di Master), lalu dicocokkan dengan data yang ada
    private final JTextField txtNim = Tema.gayaField(new JTextField());
    private final JTextField txtKelas = Tema.gayaField(new JTextField());
    private List<Item> daftarPeserta = new java.util.ArrayList<Item>();   // label "NIM - Nama"
    private List<Item> daftarKelas = new java.util.ArrayList<Item>();     // label "Kelas - Kursus"
    private final JTextField txtTanggalDaftar = Tema.gayaField(new JTextField(LocalDate.now().toString()));
    private final JComboBox<String> cmbStatus = Tema.gayaCombo(
            new JComboBox<String>(new String[]{"AKTIF", "SELESAI", "BATAL"}));
    private final JTextField txtCari = Tema.gayaField(new JTextField());

    // ---- tombol ----
    private final JButton btnSimpan = Tema.tombolUtama("Simpan");
    private final JButton btnUbah = Tema.tombolUtama("Ubah");
    private final JButton btnHapus = Tema.tombolBahaya("Hapus");
    private final JButton btnReset = Tema.tombolSekunder("Reset");
    private final JButton btnCetakTerpilih = Tema.tombolSekunder("Cetak Terpilih");
    private final JButton btnCari = Tema.tombolUtama("Cari");

    // ---- tabel (kolom 7 & 8 = id_peserta, id_kelas; disimpan di model tetapi disembunyikan) ----
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "NIM", "Nama Peserta", "Kelas", "Kursus",
                "Tanggal Daftar", "Status", "id_peserta", "id_kelas"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblPendaftaran = new JTable(model);

    public FormPendaftaran() {
        Tema.pasang();
        setTitle("Pendaftaran Kursus - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        txtCari.setToolTipText("Cari NIM / nama peserta / kelas");
        txtNim.setToolTipText("Ketik NIM peserta yang sudah ada di Master Peserta");
        txtKelas.setToolTipText("Ketik nama kelas yang sudah ada di Master Kelas");

        // ----- kartu form: input + SEMUA tombol (sama seperti Master) -----
        JPanel kartuForm = Tema.kartuForm("Form Pendaftaran",
                new String[]{"NIM Peserta", "Nama Kelas", "Tanggal Daftar (yyyy-MM-dd)", "Status"},
                new JComponent[]{txtNim, txtKelas, txtTanggalDaftar, cmbStatus},
                btnSimpan, btnUbah, btnHapus, btnReset, btnCetakTerpilih);

        // ----- kartu tabel: hanya judul, pencarian, dan tabel -----
        JPanel bilahCari = Tema.bilahCari(txtCari, btnCari);

        JPanel kartuTabel = Tema.kartuTabel("Daftar Pendaftaran", tblPendaftaran, bilahCari);
        tblPendaftaran.setAutoCreateRowSorter(true);
        tblPendaftaran.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // sembunyikan kolom id relasi (data tetap ada di model)
        tblPendaftaran.removeColumn(tblPendaftaran.getColumnModel().getColumn(KOL_ID_KELAS));
        tblPendaftaran.removeColumn(tblPendaftaran.getColumnModel().getColumn(KOL_ID_PESERTA));
        //                          ID  NIM  Nama  Kelas Kursus TglDaftar Status
        Tema.aturKolom(tblPendaftaran, 50, 90, 170, 110, 200, 110, 80);

        Tema.susunHalaman(this, "Pendaftaran Kursus",
                "Kelola pendaftaran peserta: tambah, ubah, hapus, cari, dan cetak laporan",
                kartuForm, kartuTabel);

        // ----- event -----
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> segarkanSemua());
        btnCetakTerpilih.addActionListener(e -> btnCetakTerpilihActionPerformed());
        btnCari.addActionListener(e -> muatTabel());
        txtCari.addActionListener(e -> muatTabel());
        // klik baris (atau tombol panah) -> data tampil di input
        tblPendaftaran.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblPendaftaran.getSelectedRow() >= 0) {
                pilihBaris();
            }
        });

        aturTombol();
        // jika database bermasalah, cukup satu pesan error (bukan dua)
        if (muatCombo()) {
            muatTabel();
        }
    }

    // ------------------------------------------------------------------
    // Memuat data
    // ------------------------------------------------------------------
    /** Muat daftar peserta & kelas (untuk mencocokkan NIM / nama kelas yang diketik). */
    private boolean muatCombo() {
        try {
            daftarPeserta = new java.util.ArrayList<Item>();
            for (Object[] r : dao.daftarPeserta()) {
                daftarPeserta.add(new Item((Integer) r[0], (String) r[1]));
            }
            daftarKelas = new java.util.ArrayList<Item>();
            for (Object[] r : dao.daftarKelas()) {
                daftarKelas.add(new Item((Integer) r[0], (String) r[1]));
            }
            return true;
        } catch (Exception ex) {
            tampilkanError("Gagal memuat data peserta/kelas", ex);
            return false;
        }
    }

    /** Cari item yang labelnya diawali teks + " - " (tanpa membedakan huruf besar/kecil). */
    private static Item cocok(List<Item> daftar, String teks) {
        String kunci = (teks.trim() + " - ").toLowerCase();
        for (Item it : daftar) {
            if (it.label.toLowerCase().startsWith(kunci)) {
                return it;
            }
        }
        return null;
    }

    private void muatTabel() {
        try {
            List<Object[]> data = dao.daftar(txtCari.getText());
            model.setRowCount(0);
            for (Object[] baris : data) {
                model.addRow(baris);
            }
        } catch (Exception ex) {
            tampilkanError("Gagal memuat data pendaftaran", ex);
        }
    }

    // ------------------------------------------------------------------
    // Klik baris tabel -> isi input
    // ------------------------------------------------------------------
    private void pilihBaris() {
        // convertRowIndexToModel: tetap benar walau tabel sedang di-sort
        int b = tblPendaftaran.convertRowIndexToModel(tblPendaftaran.getSelectedRow());
        sedangIsi = true;
        try {
            idTerpilih = Integer.parseInt(model.getValueAt(b, KOL_ID).toString());
            txtNim.setText(String.valueOf(model.getValueAt(b, KOL_NIM)));
            txtKelas.setText(String.valueOf(model.getValueAt(b, KOL_KELAS)));
            txtTanggalDaftar.setText(String.valueOf(model.getValueAt(b, KOL_TANGGAL)));
            pilihTeks(cmbStatus, String.valueOf(model.getValueAt(b, KOL_STATUS)));
        } finally {
            sedangIsi = false;
        }
        aturTombol();
    }

    private static void pilihTeks(JComboBox<String> c, String teks) {
        for (int i = 0; i < c.getItemCount(); i++) {
            if (c.getItemAt(i).equalsIgnoreCase(teks)) {
                c.setSelectedIndex(i);
                return;
            }
        }
        c.addItem(teks);              // nilai dari database yang belum ada di pilihan
        c.setSelectedItem(teks);
    }

    /** Ubah/Hapus aktif hanya jika ada baris dipilih; Simpan selalu aktif untuk data baru. */
    private void aturTombol() {
        boolean adaPilihan = idTerpilih > 0;
        btnSimpan.setEnabled(true);   // selalu aktif: tambah data baru kapan saja
        btnUbah.setEnabled(adaPilihan);
        btnHapus.setEnabled(adaPilihan);
        // btnCetakTerpilih sengaja selalu aktif: jika belum ada baris dipilih, tampil pesan (uji skenario 4)
    }

    // ------------------------------------------------------------------
    // Aksi CRUD
    // ------------------------------------------------------------------
    /** Validasi input; mengembalikan {peserta, kelas, tanggal} atau null jika ada yang salah. */
    private Object[] validasi() {
        if (txtNim.getText().trim().isEmpty()) {
            peringatan("NIM peserta wajib diisi.");
            txtNim.requestFocus();
            return null;
        }
        if (txtKelas.getText().trim().isEmpty()) {
            peringatan("Nama kelas wajib diisi.");
            txtKelas.requestFocus();
            return null;
        }
        Item peserta = cocok(daftarPeserta, txtNim.getText());
        if (peserta == null) {
            peringatan("NIM \"" + txtNim.getText().trim() + "\" tidak ditemukan.\n"
                    + "Tambahkan dulu di Master Peserta.");
            txtNim.requestFocus();
            return null;
        }
        Item kelas = cocok(daftarKelas, txtKelas.getText());
        if (kelas == null) {
            peringatan("Kelas \"" + txtKelas.getText().trim() + "\" tidak ditemukan.\n"
                    + "Tambahkan dulu di Master Kelas.");
            txtKelas.requestFocus();
            return null;
        }
        java.sql.Date tgl;
        try {
            tgl = java.sql.Date.valueOf(LocalDate.parse(txtTanggalDaftar.getText().trim()));
        } catch (DateTimeParseException ex) {
            peringatan("Format tanggal daftar harus yyyy-MM-dd, contoh 2026-11-01.");
            txtTanggalDaftar.requestFocus();
            return null;
        }
        return new Object[]{peserta, kelas, tgl};
    }

    private void simpan() {
        Object[] v = validasi();
        if (v == null) {
            return;
        }
        try {
            dao.insert(((Item) v[0]).id, ((Item) v[1]).id, (java.sql.Date) v[2],
                    (String) cmbStatus.getSelectedItem());
            muatTabel();
            resetForm();
            JOptionPane.showMessageDialog(this, "Pendaftaran berhasil disimpan.");
        } catch (Exception ex) {
            tampilkanError("Gagal menyimpan pendaftaran", ex);
        }
    }

    private void ubah() {
        if (idTerpilih <= 0) {
            peringatan("Pilih data pendaftaran pada tabel terlebih dahulu.");
            return;
        }
        Object[] v = validasi();
        if (v == null) {
            return;
        }
        try {
            dao.update(idTerpilih, ((Item) v[0]).id, ((Item) v[1]).id, (java.sql.Date) v[2],
                    (String) cmbStatus.getSelectedItem());
            muatTabel();
            resetForm();
            JOptionPane.showMessageDialog(this, "Pendaftaran berhasil diubah.");
        } catch (Exception ex) {
            tampilkanError("Gagal mengubah pendaftaran", ex);
        }
    }

    private void hapus() {
        if (idTerpilih <= 0) {
            peringatan("Pilih data pendaftaran pada tabel terlebih dahulu.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus pendaftaran ID " + idTerpilih + "?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.delete(idTerpilih);
            muatTabel();
            resetForm();
        } catch (Exception ex) {
            tampilkanError("Gagal menghapus (kemungkinan sudah punya data pembayaran)", ex);
        }
    }

    /** Kosongkan input saja (tabel tidak dimuat ulang). */
    private void resetForm() {
        idTerpilih = -1;
        sedangIsi = true;
        try {
            txtNim.setText("");
            txtKelas.setText("");
            cmbStatus.setSelectedIndex(0);
            txtTanggalDaftar.setText(LocalDate.now().toString());
        } finally {
            sedangIsi = false;
        }
        tblPendaftaran.clearSelection();
        aturTombol();
        txtNim.requestFocus();
    }

    /** Tombol Reset: kosongkan input, hapus pencarian, muat ulang pilihan dan tabel. */
    private void segarkanSemua() {
        idTerpilih = -1;
        txtCari.setText("");
        if (muatCombo()) {
            muatTabel();
        }
        resetForm();
    }

    // ------------------------------------------------------------------
    // Laporan (Pertemuan 13, tahap 6 + 7)
    // ------------------------------------------------------------------
    /**
     * Tahap 6B + 7C: baca id_pendaftaran dari baris terpilih (kolom 0),
     * lalu kirim ke ReportService -> Map<String,Object> -> Jasper.
     */
    private void btnCetakTerpilihActionPerformed() {
        int row = tblPendaftaran.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu data pendaftaran terlebih dahulu.");
            return;
        }

        // kolom pertama (indeks 0) = id_pendaftaran
        int idPendaftaran = Integer.parseInt(
                tblPendaftaran.getValueAt(row, 0).toString()
        );

        System.out.println("ID terpilih: " + idPendaftaran);   // bukti tahap 6C

        ReportService.cetakPendaftaran(idPendaftaran);
    }

    // ------------------------------------------------------------------
    // Util
    // ------------------------------------------------------------------
    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private void tampilkanError(String judul, Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, judul + ":\n" + ex.getMessage(),
                "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormPendaftaran().setVisible(true));
    }
}