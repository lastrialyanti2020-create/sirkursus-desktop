package util;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

/** Baca, potong persegi, simpan, dan hapus foto profil (disimpan di folder foto_profil). */
public final class FotoUtil {

    public static final String FOLDER = "foto_profil";
    public static final long MAKS_BYTE = 2L * 1024 * 1024;
    public static final int UKURAN = 300;

    private FotoUtil() {
    }

    /** Baca gambar, potong persegi dari tengah, kecilkan ke 300x300. */
    public static BufferedImage bacaKotak(File berkas) throws IOException {
        if (berkas.length() > MAKS_BYTE) {
            throw new IOException("Ukuran foto maksimal 2 MB.");
        }
        BufferedImage asli = ImageIO.read(berkas);
        if (asli == null) {
            throw new IOException("File bukan gambar yang valid (gunakan JPG, PNG, atau GIF).");
        }
        int sisi = Math.min(asli.getWidth(), asli.getHeight());
        BufferedImage potong = asli.getSubimage(
                (asli.getWidth() - sisi) / 2, (asli.getHeight() - sisi) / 2, sisi, sisi);

        BufferedImage hasil = new BufferedImage(UKURAN, UKURAN, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = hasil.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.drawImage(potong, 0, 0, UKURAN, UKURAN, null);
        g2.dispose();
        return hasil;
    }

    /** Simpan sebagai foto_profil/user_ID.png; mengembalikan path relatif untuk kolom users.foto. */
    public static String simpan(BufferedImage gambar, int idUser) throws IOException {
        File folder = new File(FOLDER);
        if (!folder.isDirectory() && !folder.mkdirs()) {
            throw new IOException("Folder " + FOLDER + " tidak dapat dibuat.");
        }
        String nama = "user_" + idUser + ".png";
        if (!ImageIO.write(gambar, "png", new File(folder, nama))) {
            throw new IOException("Foto gagal ditulis.");
        }
        return FOLDER + "/" + nama;
    }

    /** Muat foto dari path di database; null bila kosong / file hilang / bukan gambar. */
    public static BufferedImage muat(String path) {
        if (path == null || path.trim().isEmpty()) {
            return null;
        }
        try {
            File f = new File(path);
            return f.isFile() ? ImageIO.read(f) : null;
        } catch (IOException e) {
            return null;
        }
    }

    /** Hapus berkas foto, hanya bila berada di folder foto_profil. */
    public static void hapus(String path) {
        if (path != null && path.startsWith(FOLDER + "/")) {
            File f = new File(path);
            if (f.isFile()) {
                f.delete();
            }
        }
    }
}
