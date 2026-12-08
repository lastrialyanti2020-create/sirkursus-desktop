package view;

import dao.PembayaranDAO;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import report.ReportService;

/**
 * Form Transaksi Kursus = PEMBAYARAN (Pertemuan 13).
 * Tampilan dan alur sama seperti halaman Master:
 * form + semua tombol di kartu kiri, tabel di kartu kanan,
 * klik baris tabel -> data muncul di input.
 * Laporan rentang tanggal dibuka lewat tombol "Cetak Laporan".
 *
 * [BARU - UAS II] Tombol "Cetak Kuitansi": pilih satu pembayaran di JTable,
 * id_pembayaran dikirim ke JasperReports (parameter P_ID_PEMBAYARAN),
 * lalu tampil kuitansi HANYA untuk pembayaran tersebut.
 */
public class FormPembayaran extends JFrame {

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
    private static final int KOL_NAMA = 2;
    private static final int KOL_KURSUS = 3;
    private static final int KOL_TANGGAL = 4;
    private static final int KOL_NOMINAL = 5;
    private static final int KOL_METODE = 6;
    private static final int KOL_STATUS = 7;
    private static final int KOL_ID_PENDAFTARAN = 8;   // disembunyikan

    private final PembayaranDAO dao = new PembayaranDAO();
    private int idTerpilih = -1;
    private boolean sedangIsi = false;
    private BigDecimal sisaTagihan = BigDecimal.ZERO;

    // ---- input pembayaran ----
    // ID pendaftaran DIKETIK (seperti di Master); info peserta muncul di bawahnya
    private final JTextField txtIdPendaftaran = Tema.gayaField(new JTextField());
    private final JLabel lblInfo = new JLabel(" ");
    private List<Item> daftarPendaftaran = new java.util.ArrayList<Item>();
    private BigDecimal biayaTagihan = BigDecimal.ZERO;
    private final JLabel lblBiaya = nilai();
    private final JLabel lblDibayar = nilai();
    private final JLabel lblSisa = nilai();
    private final JTextField txtTanggalBayar = Tema.gayaField(new JTextField(LocalDate.now().toString()));
    private final JTextField txtNominal = Tema.gayaField(new JTextField());
    // SESUAIKAN isi combo di bawah dengan nilai yang dipakai kolom metode/status di tabel pembayaran
    private final JComboBox<String> cmbMetode = Tema.gayaCombo(
            new JComboBox<String>(new String[]{"TUNAI", "TRANSFER", "QRIS"}));
    private final JComboBox<String> cmbStatus = Tema.gayaCombo(
            new JComboBox<String>(new String[]{"LUNAS", "PENDING"}));
    private final JTextField txtCari = Tema.gayaField(new JTextField());

    // ---- periode (Awal / Akhir) untuk Cari dan Cetak Terpilih ----
    private final JTextField txtTanggalAwal = Tema.gayaField(
            new JTextField(LocalDate.now().withDayOfMonth(1).toString()));
    private final JTextField txtTanggalAkhir = Tema.gayaField(
            new JTextField(LocalDate.now().toString()));

    // ---- tombol ----
    private final JButton btnSimpan = Tema.tombolUtama("Bayar");
    private final JButton btnUbah = Tema.tombolUtama("Ubah");
    private final JButton btnHapus = Tema.tombolBahaya("Hapus");
    private final JButton btnReset = Tema.tombolSekunder("Reset");
    private final JButton btnCetakTerpilih = Tema.tombolSekunder("Cetak Terpilih");
    private final JButton btnCetakSemua = Tema.tombolSekunder("Cetak Semua");
    private final JButton btnCari = Tema.tombolUtama("Cari");
    private final JButton btnCetakKuitansi = Tema.tombolUtama("Cetak Kuitansi");   // [BARU - UAS II]

    // ---- tabel riwayat (kolom 8 = id_pendaftaran; disimpan di model tetapi disembunyikan) ----
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "NIM", "Nama Peserta", "Kursus", "Tanggal Bayar",
                "Nominal", "Metode", "Status", "id_pendaftaran"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblPembayaran = new JTable(model);

    public FormPembayaran() {
        Tema.pasang();
        setTitle("Transaksi Pembayaran - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        txtCari.setToolTipText("Cari NIM / nama peserta / kursus");
        txtIdPendaftaran.setToolTipText("Ketik ID pendaftaran (lihat di Form Pendaftaran), lalu Enter");
        lblInfo.setFont(Tema.font(Font.PLAIN, 12));
        lblInfo.setForeground(Tema.TEKS_REDUP);
        JPanel kolomId = new JPanel(new BorderLayout(0, 4));
        kolomId.setOpaque(false);
        kolomId.add(txtIdPendaftaran, BorderLayout.NORTH);
        kolomId.add(lblInfo, BorderLayout.CENTER);

        // ringkasan tagihan (3 baris: label di kiri, nilai rata kanan)
        JPanel tagihan = new JPanel(new GridLayout(3, 1, 0, 3));
        tagihan.setOpaque(false);
        tagihan.add(Tema.barisNilai("Biaya kursus", lblBiaya));
        tagihan.add(Tema.barisNilai("Sudah dibayar", lblDibayar));
        tagihan.add(Tema.barisNilai("Sisa tagihan", lblSisa));

        // tanggal + nominal dan metode + status: dua kolom, tiap kolom punya label sendiri
        txtTanggalBayar.setToolTipText("Format yyyy-MM-dd, contoh 2026-11-01");
        JPanel tanggalNominal = Tema.duaKolom("Tanggal Bayar", txtTanggalBayar,
                "Nominal (Rp)", txtNominal);
        JPanel metodeStatus = Tema.duaKolom("Metode", cmbMetode, "Status", cmbStatus);

        // ----- kartu form: input + SEMUA tombol (sama seperti Master) -----
        JPanel kartuForm = Tema.kartuForm("Form Pembayaran",
                new String[]{"ID Pendaftaran", "Ringkasan Tagihan", "", ""},
                new JComponent[]{kolomId, tagihan, tanggalNominal, metodeStatus},
                btnSimpan, btnUbah, btnHapus, btnReset, btnCetakTerpilih, btnCetakSemua,
                btnCetakKuitansi);   // [DIUBAH - UAS II] tombol Cetak Kuitansi ditambahkan (baris paling bawah)

        // ----- kartu tabel: hanya judul, pencarian, dan tabel -----
        txtTanggalAwal.setToolTipText("Tanggal awal (yyyy-MM-dd)");
        txtTanggalAkhir.setToolTipText("Tanggal akhir (yyyy-MM-dd)");
        txtTanggalAwal.setPreferredSize(new Dimension(120, Tema.TINGGI_TOMBOL));
        txtTanggalAkhir.setPreferredSize(new Dimension(120, Tema.TINGGI_TOMBOL));
        btnCari.setPreferredSize(new Dimension(90, Tema.TINGGI_TOMBOL));

        JPanel bilahCari = new JPanel(new GridBagLayout());
        bilahCari.setOpaque(false);
        bilahCari.setBorder(BorderFactory.createEmptyBorder(0, 0, 2, 0));
        taruh(bilahCari, txtCari, 0, 1.0, 0);
        taruh(bilahCari, btnCari, 1, 0, 8);
        taruh(bilahCari, Tema.label("AWAL"), 2, 0, 18);
        taruh(bilahCari, txtTanggalAwal, 3, 0, 6);
        taruh(bilahCari, Tema.label("AKHIR"), 4, 0, 14);
        taruh(bilahCari, txtTanggalAkhir, 5, 0, 6);

        JPanel kartuTabel = Tema.kartuTabel("Riwayat Pembayaran", tblPembayaran, null);
        // baris filter (Cari + Awal + Akhir) ditaruh di bawah judul kartu, selebar kartu
        BorderLayout tata = (BorderLayout) kartuTabel.getLayout();
        Component judulBaris = tata.getLayoutComponent(BorderLayout.NORTH);
        kartuTabel.remove(judulBaris);
        JPanel utara = new JPanel(new BorderLayout(0, 12));
        utara.setOpaque(false);
        utara.add(judulBaris, BorderLayout.NORTH);
        utara.add(bilahCari, BorderLayout.CENTER);
        kartuTabel.add(utara, BorderLayout.NORTH);
        tblPembayaran.setAutoCreateRowSorter(true);
        tblPembayaran.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // sembunyikan kolom id relasi (data tetap ada di model)
        tblPembayaran.removeColumn(tblPembayaran.getColumnModel().getColumn(KOL_ID_PENDAFTARAN));
        //                          ID  NIM  Nama Kursus TglBayar Nominal Metode Status
        Tema.aturKolom(tblPembayaran, 50, 85, 145, 160, 110, 110, 80, 80);

        Tema.susunHalaman(this, "Transaksi Pembayaran",
                "Catat, ubah, hapus pembayaran, cetak laporan, dan cetak kuitansi per pembayaran",   // [DIUBAH - UAS II]
                kartuForm, kartuTabel);

        // ----- event -----
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> segarkanSemua());
        btnCetakTerpilih.addActionListener(e -> cetakTerpilih());
        btnCetakSemua.addActionListener(e -> cetakSemua());
        btnCetakKuitansi.addActionListener(e -> cetakKuitansi());   // [BARU - UAS II]
        btnCari.addActionListener(e -> cari());
        txtCari.addActionListener(e -> cari());
        txtIdPendaftaran.addActionListener(e -> perbaruiTagihan(idTerpilih < 0));
        txtIdPendaftaran.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (!sedangIsi) {
                    perbaruiTagihan(idTerpilih < 0);
                }
            }
        });
        // klik baris (atau tombol panah) -> data tampil di input
        tblPembayaran.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblPembayaran.getSelectedRow() >= 0) {
                pilihBaris();
            }
        });

        aturTombol();
        // jika database bermasalah, cukup satu pesan error (bukan dua)
        if (muatCombo()) {
            muatTabel();
        }
    }

    private static JLabel nilai() {
        JLabel l = new JLabel("Rp 0");
        l.setFont(Tema.font(Font.BOLD, 13));
        l.setForeground(Tema.PRIMER_GELAP);
        return l;
    }

    // ------------------------------------------------------------------
    // Memuat data
    // ------------------------------------------------------------------
    /** Muat daftar pendaftaran aktif (untuk mengecek ID yang diketik). */
    private boolean muatCombo() {
        try {
            daftarPendaftaran = new java.util.ArrayList<Item>();
            for (Object[] r : dao.daftarPendaftaran()) {
                daftarPendaftaran.add(new Item((Integer) r[0], (String) r[1]));
            }
        } catch (Exception ex) {
            tampilkanError("Gagal memuat daftar pendaftaran", ex);
            return false;
        }
        perbaruiTagihan(idTerpilih < 0);
        return true;
    }

    /** ID pendaftaran yang diketik, atau -1 jika kosong / bukan angka. */
    private int idDiketik() {
        try {
            return Integer.parseInt(txtIdPendaftaran.getText().trim().replace("#", ""));
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private Item cariPendaftaran(int id) {
        for (Item it : daftarPendaftaran) {
            if (it.id == id) {
                return it;
            }
        }
        return null;
    }

    /** Muat tabel TANPA batas tanggal (kata kunci tetap dipakai). */
    private void muatTabel() {
        tampilData(null, null);
    }

    /** Tombol Cari: kata kunci + periode Awal/Akhir. */
    private void cari() {
        LocalDate[] p = bacaPeriode();
        if (p == null) {
            return;
        }
        tampilData(java.sql.Date.valueOf(p[0]), java.sql.Date.valueOf(p[1]));
    }

    private void tampilData(java.sql.Date awal, java.sql.Date akhir) {
        try {
            List<Object[]> data = dao.daftar(txtCari.getText(), awal, akhir);
            model.setRowCount(0);
            for (Object[] baris : data) {
                baris[KOL_NOMINAL] = rupiah((BigDecimal) baris[KOL_NOMINAL]);
                model.addRow(baris);
            }
        } catch (Exception ex) {
            tampilkanError("Gagal memuat data pembayaran", ex);
        }
    }

    /**
     * Hitung ulang biaya / sudah dibayar / sisa untuk pendaftaran yang dipilih.
     * Saat mengubah data, pembayaran yang sedang diedit tidak ikut dihitung.
     *
     * @param isiNominal true = nominal otomatis diisi sebesar sisa tagihan (untuk data baru)
     */
    private void perbaruiTagihan(boolean isiNominal) {
        int id = idDiketik();
        Item dipilih = id > 0 ? cariPendaftaran(id) : null;
        lblInfo.setText(dipilih != null ? "<html>" + dipilih.label.replaceFirst("^#\\d+\\s+", "") + "</html>"
                : (id > 0 ? "ID tidak ditemukan / berstatus BATAL" : " "));
        if (id <= 0) {
            kosongkanTagihan(isiNominal);
            return;
        }
        try {
            BigDecimal[] t = dao.tagihan(id, idTerpilih);
            biayaTagihan = t[0];
            sisaTagihan = t[0].subtract(t[1]).max(BigDecimal.ZERO);
            lblBiaya.setText(rupiah(t[0]));
            lblDibayar.setText(rupiah(t[1]));
            lblSisa.setText(rupiah(sisaTagihan));
            if (isiNominal) {
                txtNominal.setText(sisaTagihan.signum() > 0 ? sisaTagihan.toPlainString() : "");
            }
        } catch (Exception ex) {
            tampilkanError("Gagal menghitung tagihan", ex);
        }
    }

    private void kosongkanTagihan(boolean isiNominal) {
        lblBiaya.setText("Rp 0");
        lblDibayar.setText("Rp 0");
        lblSisa.setText("Rp 0");
        sisaTagihan = BigDecimal.ZERO;
        biayaTagihan = BigDecimal.ZERO;
        if (isiNominal) {
            txtNominal.setText("");
        }
    }

    // ------------------------------------------------------------------
    // Klik baris tabel -> isi input
    // ------------------------------------------------------------------
    private void pilihBaris() {
        // convertRowIndexToModel: tetap benar walau tabel sedang di-sort
        int b = tblPembayaran.convertRowIndexToModel(tblPembayaran.getSelectedRow());
        sedangIsi = true;
        try {
            idTerpilih = Integer.parseInt(model.getValueAt(b, KOL_ID).toString());

            txtIdPendaftaran.setText(String.valueOf(model.getValueAt(b, KOL_ID_PENDAFTARAN)));

            txtTanggalBayar.setText(String.valueOf(model.getValueAt(b, KOL_TANGGAL)));
            txtNominal.setText(String.valueOf(model.getValueAt(b, KOL_NOMINAL)).replaceAll("[^0-9]", ""));
            pilihTeks(cmbMetode, String.valueOf(model.getValueAt(b, KOL_METODE)));
            pilihTeks(cmbStatus, String.valueOf(model.getValueAt(b, KOL_STATUS)));
        } finally {
            sedangIsi = false;
        }
        perbaruiTagihan(false);     // nominal tetap milik baris yang dipilih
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

    /** Ubah/Hapus aktif hanya jika ada baris dipilih; Bayar selalu aktif untuk data baru. */
    private void aturTombol() {
        boolean adaPilihan = idTerpilih > 0;
        btnSimpan.setEnabled(true);   // selalu aktif: tambah data baru kapan saja
        btnUbah.setEnabled(adaPilihan);
        btnHapus.setEnabled(adaPilihan);
        btnCetakKuitansi.setEnabled(adaPilihan);   // [BARU - UAS II] kuitansi hanya bila ada baris dipilih
    }

    // ------------------------------------------------------------------
    // Aksi CRUD
    // ------------------------------------------------------------------
    /** Validasi input; mengembalikan {pendaftaran, tanggal, nominal} atau null jika ada yang salah. */
    private Object[] validasi() {
        int idPendaftaran = idDiketik();
        if (idPendaftaran <= 0) {
            peringatan("ID pendaftaran wajib diisi (angka).");
            txtIdPendaftaran.requestFocus();
            return null;
        }
        perbaruiTagihan(false);
        // data baru hanya boleh untuk pendaftaran aktif; saat Ubah cukup pendaftaran yang ada
        if ((idTerpilih < 0 && cariPendaftaran(idPendaftaran) == null)
                || biayaTagihan.signum() == 0) {
            peringatan("Pendaftaran ID " + idPendaftaran + " tidak ditemukan atau berstatus BATAL.");
            txtIdPendaftaran.requestFocus();
            return null;
        }

        java.sql.Date tgl;
        try {
            tgl = java.sql.Date.valueOf(LocalDate.parse(txtTanggalBayar.getText().trim()));
        } catch (DateTimeParseException ex) {
            peringatan("Format tanggal bayar harus yyyy-MM-dd, contoh 2026-11-01.");
            txtTanggalBayar.requestFocus();
            return null;
        }

        // buang titik/koma pemisah ribuan: "500.000" -> 500000
        String angka = txtNominal.getText().replaceAll("[^0-9]", "");
        if (angka.isEmpty()) {
            peringatan("Nominal wajib diisi (angka rupiah).");
            txtNominal.requestFocus();
            return null;
        }
        BigDecimal nominal = new BigDecimal(angka);
        if (nominal.signum() <= 0) {
            peringatan("Nominal harus lebih dari 0.");
            txtNominal.requestFocus();
            return null;
        }
        if (sisaTagihan.signum() == 0) {
            peringatan("Tagihan pendaftaran ini sudah lunas.");
            return null;
        }
        if (nominal.compareTo(sisaTagihan) > 0) {
            peringatan("Nominal melebihi sisa tagihan (" + rupiah(sisaTagihan) + ").");
            txtNominal.requestFocus();
            return null;
        }
        return new Object[]{Integer.valueOf(idPendaftaran), tgl, nominal};
    }

    private void simpan() {
        Object[] v = validasi();
        if (v == null) {
            return;
        }
        try {
            dao.insert(((Integer) v[0]).intValue(), (java.sql.Date) v[1], (BigDecimal) v[2],
                    (String) cmbMetode.getSelectedItem(),
                    (String) cmbStatus.getSelectedItem());
            muatTabel();
            resetForm();
            JOptionPane.showMessageDialog(this,
                    "Pembayaran " + rupiah((BigDecimal) v[2]) + " berhasil disimpan.");
        } catch (Exception ex) {
            tampilkanError("Gagal menyimpan pembayaran", ex);
        }
    }

    private void ubah() {
        if (idTerpilih <= 0) {
            peringatan("Pilih data pembayaran pada tabel terlebih dahulu.");
            return;
        }
        Object[] v = validasi();
        if (v == null) {
            return;
        }
        try {
            dao.update(idTerpilih, ((Integer) v[0]).intValue(), (java.sql.Date) v[1], (BigDecimal) v[2],
                    (String) cmbMetode.getSelectedItem(),
                    (String) cmbStatus.getSelectedItem());
            muatTabel();
            resetForm();
            JOptionPane.showMessageDialog(this, "Data pembayaran berhasil diubah.");
        } catch (Exception ex) {
            tampilkanError("Gagal mengubah pembayaran", ex);
        }
    }

    private void hapus() {
        if (idTerpilih <= 0) {
            peringatan("Pilih data pembayaran pada tabel terlebih dahulu.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus pembayaran ID " + idTerpilih + "?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.delete(idTerpilih);
            muatTabel();
            resetForm();
        } catch (Exception ex) {
            tampilkanError("Gagal menghapus pembayaran", ex);
        }
    }

    /** Kosongkan input saja (tabel tidak dimuat ulang). */
    private void resetForm() {
        idTerpilih = -1;
        sedangIsi = true;
        try {
            txtIdPendaftaran.setText("");
            cmbMetode.setSelectedIndex(0);
            cmbStatus.setSelectedIndex(0);
            txtTanggalBayar.setText(LocalDate.now().toString());
        } finally {
            sedangIsi = false;
        }
        tblPembayaran.clearSelection();
        perbaruiTagihan(true);
        aturTombol();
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
    // Cetak laporan: Cetak Terpilih (sesuai Awal-Akhir) dan Cetak Semua
    // ------------------------------------------------------------------
    /** Baca & validasi Awal/Akhir; mengembalikan {awal, akhir} atau null jika salah. */
    private LocalDate[] bacaPeriode() {
        String awal = txtTanggalAwal.getText().trim();
        String akhir = txtTanggalAkhir.getText().trim();
        if (awal.isEmpty() || akhir.isEmpty()) {
            peringatan("Tanggal Awal dan Akhir wajib diisi (yyyy-MM-dd).");
            return null;
        }
        LocalDate dAwal;
        LocalDate dAkhir;
        try {
            dAwal = LocalDate.parse(awal);
            dAkhir = LocalDate.parse(akhir);
        } catch (DateTimeParseException ex) {
            peringatan("Format tanggal harus yyyy-MM-dd, contoh 2026-11-01.");
            return null;
        }
        if (dAwal.isAfter(dAkhir)) {
            peringatan("Tanggal awal tidak boleh setelah tanggal akhir.");
            return null;
        }
        return new LocalDate[]{dAwal, dAkhir};
    }

    /** Cetak laporan hanya untuk pembayaran pada rentang Awal s.d. Akhir. */
    private void cetakTerpilih() {
        LocalDate[] p = bacaPeriode();
        if (p == null) {
            return;
        }
        ReportService.cetakPembayaran(java.sql.Date.valueOf(p[0]), java.sql.Date.valueOf(p[1]));
    }

    /** Cetak laporan seluruh pembayaran (semua tanggal). */
    private void cetakSemua() {
        ReportService.cetakPembayaran(
                java.sql.Date.valueOf("1900-01-01"), java.sql.Date.valueOf("9999-12-31"));
    }

    // ------------------------------------------------------------------
    // [BARU - UAS II] Cetak kuitansi SATU pembayaran yang dipilih di JTable
    // ------------------------------------------------------------------
    /**
     * Alur: pilih baris di JTable -> klik Cetak Kuitansi -> ambil id_pembayaran
     * -> kirim ke JasperReports (P_ID_PEMBAYARAN) -> tampil kuitansi pembayaran itu saja.
     */
    private void cetakKuitansi() {
        int barisTabel = tblPembayaran.getSelectedRow();
        if (barisTabel < 0) {
            peringatan("Pilih satu pembayaran pada tabel terlebih dahulu.");
            return;
        }
        // convertRowIndexToModel: tetap benar walau tabel sedang di-sort
        int b = tblPembayaran.convertRowIndexToModel(barisTabel);
        int idPembayaran = Integer.parseInt(model.getValueAt(b, KOL_ID).toString());
        ReportService.cetakKuitansi(idPembayaran);
    }

    /** Taruh komponen di bilah cari (GridBag satu baris). */
    private static void taruh(JPanel p, JComponent c, int x, double bobot, int jarakKiri) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = x;
        g.weightx = bobot;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, jarakKiri, 0, 0);
        p.add(c, g);
    }

    // ------------------------------------------------------------------
    // Util
    // ------------------------------------------------------------------
    private static String rupiah(BigDecimal v) {
        if (v == null) {
            return "Rp 0";
        }
        return String.format(Locale.US, "Rp %,.0f", v.doubleValue()).replace(',', '.');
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
        SwingUtilities.invokeLater(() -> new FormPembayaran().setVisible(true));
    }
}