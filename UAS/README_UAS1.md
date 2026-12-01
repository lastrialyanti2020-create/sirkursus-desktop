# UAS I - Fitur Profil Saya (SIKURSUS Desktop)

## File baru
| Lapisan | File |
|---|---|
| model  | `model/User.java` |
| dao    | `dao/UserDAO.java` |
| util   | `util/Sesi.java`, `util/FotoUtil.java` |
| view   | `view/ProfilSaya.java` |
| SQL    | `database/db_sikursus.sql` (skema + data contoh lengkap) |

## File yang diubah
- `view/LoginPage.java`   : login lewat `UserDAO`, user disimpan ke `Sesi`.
- `view/DashboardBase.java`: menu **Profil Saya** (sidebar + klik kanan), logout membersihkan sesi.
- `view/Tema.java`        : ikon `PROFIL` (tampilan lain tidak diubah).
- `util/PasswordUtil.java`: package dibetulkan dari `config` menjadi `util` (sesuai foldernya).
- `config/CreateUsers.java`: import `util.PasswordUtil`.

## Database
Tidak perlu SQL manual: saat pertama dipakai, `UserDAO` menambah kolom
`nama_lengkap`, `email`, `no_hp`, `foto` pada tabel `users` jika belum ada.
`database/db_sikursus.sql` membuat seluruh database dari nol (akun: admin/admin12345, operator/operator123).

## Alur demo
1. Login -> 2. klik **Profil Saya** -> 3. ubah nama/email/HP (+ foto) -> 4. **Simpan Perubahan**
5. isi Password Lama / Baru / Konfirmasi -> **Ganti Password** -> 6. **Logout** -> 7. login dengan password baru.

## Validasi ganti password
Ditolak jika: password lama salah/kosong, password baru kosong, konfirmasi tidak sama,
password baru sama dengan lama, dan kurang dari `ProfilSaya.MIN_PASSWORD` (8, sama dengan CreateUsers).
