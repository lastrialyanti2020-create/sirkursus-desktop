package model;

/** Data akun yang sedang/pernah login (tabel users). Password hash sengaja tidak disimpan di sini. */
public class User {

    private int idUser;
    private String username;
    private String role;
    private boolean aktif;
    private String namaLengkap;
    private String email;
    private String noHp;
    private String foto;

    public int getIdUser() { return idUser; }
    public void setIdUser(int idUser) { this.idUser = idUser; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }

    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = foto; }

    /** Nama yang ditampilkan: nama lengkap bila sudah diisi, jika belum memakai username. */
    public String getNamaTampil() {
        return namaLengkap == null || namaLengkap.trim().isEmpty() ? username : namaLengkap;
    }

    public String getStatusTeks() {
        return aktif ? "AKTIF" : "NONAKTIF";
    }
}
