package report;

import config.Database;
import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import model.User;                       // [BARU - UAS II]
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;
import util.Sesi;                        // [BARU - UAS II]

public final class ReportService {

    private ReportService() {
    }

    // Laporan Peserta (Pertemuan 12)
    public static void tampilkanLaporanPeserta() {
        tampilkan("laporan_peserta", new HashMap<String, Object>(),
                "Laporan Peserta", "Data peserta tidak ditemukan.");
    }

    // Laporan Pendaftaran per ID (Pertemuan 13, tahap 7)
    public static void cetakPendaftaran(int idPendaftaran) {
        Map<String, Object> params = new HashMap<String, Object>();
        // Nama key harus sama persis dengan parameter di Jasper (case-sensitive)
        params.put("P_ID_PENDAFTARAN", Integer.valueOf(idPendaftaran));

        tampilkan("laporan_pendaftaran", params, "Laporan Pendaftaran",
                "Data pendaftaran dengan ID " + idPendaftaran + " tidak ditemukan.");
    }

    // Laporan Pembayaran per rentang tanggal (Pertemuan 13, tahap 8)
    public static void cetakPembayaran(java.sql.Date tanggalAwal,
                                       java.sql.Date tanggalAkhir) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("P_TANGGAL_AWAL", tanggalAwal);
        params.put("P_TANGGAL_AKHIR", tanggalAkhir);

        tampilkan("laporan_pembayaran", params, "Laporan Pembayaran",
                "Tidak ada transaksi pembayaran pada rentang "
                + tanggalAwal + " s.d. " + tanggalAkhir + ".");
    }

    // [BARU - UAS II] Kuitansi SATU pembayaran berdasarkan id_pembayaran
    public static void cetakKuitansi(int idPembayaran) {
        Map<String, Object> params = new HashMap<String, Object>();
        // Nama key harus sama persis dengan parameter di laporan_kuitansi.jrxml
        params.put("P_ID_PEMBAYARAN", Integer.valueOf(idPembayaran));

        // nama petugas diambil dari user yang sedang login (Sesi)
        User petugas = Sesi.getPengguna();
        params.put("P_PETUGAS", petugas == null ? "-" : petugas.getNamaTampil());

        tampilkan("laporan_kuitansi", params, "Kuitansi Pembayaran",
                "Data pembayaran dengan ID " + idPembayaran + " tidak ditemukan.");
    }

    // Inti: isi report lalu tampilkan di JasperViewer
    private static void tampilkan(String namaReport, Map<String, Object> params,
                                  String judul, String pesanKosong) {
        try (Connection conn = Database.getConnection()) {

            JasperPrint print = isiLaporan(namaReport, params, conn);

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null, pesanKosong, judul,
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // false = menutup viewer TIDAK menutup seluruh aplikasi
            JasperViewer.viewReport(print, false);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Gagal mencetak laporan: " + ex.getMessage(),
                    judul, JOptionPane.ERROR_MESSAGE);
        }
    }

    private static JasperPrint isiLaporan(String namaReport,
            Map<String, Object> params, Connection conn) throws Exception {

        // File boleh bernama "laporan_x" atau "laporan_x_semua" (tidak perlu di-rename)
        String[] kandidat = {namaReport, namaReport + "_semua"};

        // 1) Utama: file .jasper hasil compile
        for (String nama : kandidat) {
            try (InputStream in = ReportService.class.getResourceAsStream("/report/" + nama + ".jasper")) {
                if (in != null) {
                    try {
                        return JasperFillManager.fillReport(in, params, conn);
                    } catch (JRException ex) {
                        System.err.println("Gagal pakai " + nama + ".jasper, coba .jrxml: "
                                + ex.getMessage());
                    }
                }
            }
        }

        // 2) Cadangan: compile langsung dari .jrxml
        for (String nama : kandidat) {
            try (InputStream in = ReportService.class.getResourceAsStream("/report/" + nama + ".jrxml")) {
                if (in != null) {
                    JasperReport report = JasperCompileManager.compileReport(in);
                    return JasperFillManager.fillReport(report, params, conn);
                }
            }
        }

        throw new IllegalStateException(namaReport
                + ".jasper / .jrxml tidak ditemukan di src/main/resources/report/ "
                + "(lakukan Clean and Build agar file ikut tercopy)");
    }
}