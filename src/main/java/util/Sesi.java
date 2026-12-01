package util;

import model.User;

/** Penyimpan sesi: siapa user yang sedang login. Diisi saat login, dikosongkan saat logout. */
public final class Sesi {

    private static User pengguna;

    private Sesi() {
    }

    public static synchronized void mulai(User user) {
        pengguna = user;
    }

    public static synchronized User getPengguna() {
        return pengguna;
    }

    public static synchronized boolean sudahLogin() {
        return pengguna != null;
    }

    public static synchronized void akhiri() {
        pengguna = null;
    }
}
