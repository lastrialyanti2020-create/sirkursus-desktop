package app;

import javax.swing.SwingUtilities;
import view.LoginPage;
import view.Tema;

public class Main {
    public static void main(String[] args) {
        Tema.pasang();
        // [BARU - UAS III] pastikan tabel kehadiran tersedia (dibuat otomatis bila belum ada)
        try {
            dao.KehadiranDAO.pastikanTabel();
        } catch (Exception ex) {
            System.err.println("Peringatan: pembuatan tabel kehadiran gagal - " + ex.getMessage());
        }
        SwingUtilities.invokeLater(() -> new LoginPage().setVisible(true));
    }
}