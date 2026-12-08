package report;

import java.io.File;
import net.sf.jasperreports.engine.JasperCompileManager;

public class ReportCompiler {

    // [DIUBAH - UAS II] nama disamakan dengan file yang ada di folder report
    // (sebelumnya tanpa "_semua" sehingga semua file dilewati) + kuitansi baru
    private static final String[] REPORTS = {
        "laporan_peserta_semua",
        "laporan_pendaftaran_semua",
        "laporan_pembayaran_semua",
        "laporan_kuitansi"            // [BARU - UAS II]
    };

    public static void main(String[] args) throws Exception {
        File dir = new File("src/main/resources/report");

        if (!dir.isDirectory()) {
            throw new IllegalStateException(
                    "Folder report tidak ditemukan: " + dir.getAbsolutePath());
        }

        for (String name : REPORTS) {
            File src = new File(dir, name + ".jrxml");
            File dst = new File(dir, name + ".jasper");

            if (!src.isFile()) {
                System.out.println("File tidak ditemukan: " + src.getName());
                continue;
            }

            JasperCompileManager.compileReportToFile(
                    src.getAbsolutePath(), dst.getAbsolutePath());
            System.out.println("OK: " + dst.getPath());
        }
        System.out.println("Proses kompilasi report selesai.");
    }
}