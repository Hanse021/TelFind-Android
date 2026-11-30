# TelFind Android Native

Aplikasi Android native untuk proyek TelFind — School Lost & Found. Antarmuka dibuat dengan Kotlin dan Jetpack Compose. Aplikasi ini menggunakan backend Express + SQLite dari proyek web TelFind yang sudah ada; backend tidak disalin atau ditulis ulang di folder Android ini.

## Teknologi dan konfigurasi

| Bagian | Versi / Teknologi |
|---|---|
| IDE | Android Studio Quail 3 (2026.1.3) |
| Bahasa | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Android Gradle Plugin | 9.3.0 |
| Gradle | 9.5.0 |
| Compose Compiler Plugin | Kotlin 2.4.21 |
| Compile / Target SDK | 37 / 36 |
| Minimum SDK | 24 (Android 7.0) |
| API client | Retrofit + OkHttp |

AGP 9.3 didukung Android Studio Quail 3. AGP 9.3 memerlukan Gradle 9.5.0; Gradle 9.5 dapat dijalankan dengan Java 25/26. Proyek memakai built-in Kotlin dari AGP 9 dan Compose Compiler Gradle Plugin.

## Cara membuka proyek

1. Ekstrak folder `TelFind-Android`.
2. Jalankan `Setup-Gradle.cmd` satu kali. Script ini mengunduh distribusi Gradle 9.5.0 dari `services.gradle.org` dan membuat file Gradle Wrapper resmi di dalam proyek. Koneksi internet diperlukan.
3. Buka Android Studio.
4. Pilih **Open**, lalu pilih folder `TelFind-Android` (folder yang berisi `settings.gradle.kts`).
5. Jika diminta memilih Gradle JDK, gunakan **Embedded JDK** milik Android Studio. Tidak perlu menghapus Java 25/26 atau memasang JDK lain.
6. Tunggu Gradle Sync selesai. Android Studio mungkin meminta mengunduh Android SDK Platform 37 atau Build Tools jika belum terpasang.

## Menghubungkan backend TelFind yang sudah ada

Aplikasi Android memanggil endpoint dari backend lama. Biarkan folder proyek web `TelFind 2026` tetap ada.

1. Buka folder proyek web lama di VS Code.
2. Jalankan backend saja dari terminal proyek web:

   ```powershell
   npm run dev:server
   ```

   Backend akan berjalan pada `http://localhost:4000`.

3. Sambungkan HP Android ke laptop melalui USB dan pastikan USB Debugging sudah diizinkan.
4. Jalankan ADB reverse agar aplikasi di HP dapat mengakses port backend laptop:

   ```powershell
   & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:4000 tcp:4000
   ```

5. Jalankan aplikasi TelFind dari Android Studio dengan memilih perangkat OPPO sebagai target.

Alamat API default aplikasi adalah `http://127.0.0.1:4000/`. Alamat ini cocok untuk pengujian melalui USB dengan ADB reverse. Alamat server dapat diubah pada tab **Akun → Koneksi server**.

> Catatan: konfigurasi HTTP di manifest hanya untuk pengembangan lokal. Untuk penggunaan di jaringan sekolah atau internet, backend harus ditempatkan pada server yang dapat dijangkau dan menggunakan HTTPS. Jangan menggunakan alamat loopback untuk APK distribusi.

## Akun demo dari backend lama

| Peran | Username | Password |
|---|---|---|
| Siswa | `student` | `Student123!` |
| Admin | `admin` | `Admin123!` |
| Penemu | `finder` | `Finder123!` |

Akun demo tersedia jika database backend lama dibuat dari seed awal. Jika database sudah pernah dipakai dan akun berubah, gunakan akun yang tersimpan di database tersebut.

## Fitur yang tersedia di aplikasi Android ini

### Siswa
- Login dan pemulihan sesi.
- Dashboard siswa dan ringkasan kecocokan.
- Pencarian laporan dengan filter hilang/temuan.
- Detail laporan barang.
- Membuat laporan kehilangan atau temuan, termasuk foto.
- Pertanyaan dan jawaban verifikasi untuk laporan barang temuan.
- Smart Match dari backend.
- Riwayat laporan milik sendiri.
- Pengajuan klaim dan status klaim.
- Jadwal pengambilan dan notifikasi.
- Profil, pengaturan alamat backend, dan pendaftaran barang pribadi.

### Admin
- Dashboard statistik.
- Moderasi laporan (verifikasi/tolak).
- Pemeriksaan klaim (setujui/tolak).
- Pembuatan jadwal pengambilan dan konfirmasi barang dikembalikan.
- Melihat pengguna serta mengubah peran (siswa/admin) dan status aktif/nonaktif.
- CRUD kategori barang, lokasi sekolah, dan lokasi penyimpanan (tambah, lihat, edit, hapus).

## Build APK

Setelah Gradle Sync berhasil:

- Pilih **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
- APK debug akan tersedia di `app/build/outputs/apk/debug/app-debug.apk`.

Atau gunakan terminal di root proyek:

```powershell
.\gradlew.bat assembleDebug
```

## Batasan dan pekerjaan lanjutan

- Backend saat ini masih berjalan lokal di laptop; untuk dipakai bersama oleh banyak HP, backend dan database harus di-host pada server yang stabil.
- QR barang saat ini didaftarkan melalui endpoint backend, tetapi pemindaian kamera/QR native dan layar handover berbasis deep link belum diintegrasikan.
- Pembuatan dan penghapusan akun pengguna belum disediakan oleh API backend lama; aplikasi saat ini mendukung membaca daftar pengguna serta mengubah peran dan status aktif/nonaktif.
- CRUD master kategori/lokasi/penyimpanan menggunakan endpoint admin yang sudah tersedia pada backend lama.
- Push notification belum terhubung; aplikasi menampilkan notifikasi yang disimpan backend saat halaman Aktivitas dibuka.
- Keamanan deployment, HTTPS, backup database, dan kebijakan privasi perlu ditinjau sebelum penggunaan nyata di sekolah.

## Struktur singkat

- `app/src/main/java/com/hanse021/telfind/MainActivity.kt` — UI dan navigasi aplikasi.
- `app/src/main/java/com/hanse021/telfind/data/Models.kt` — model data API.
- `app/src/main/java/com/hanse021/telfind/data/TelFindApi.kt` — definisi endpoint backend.
- `app/src/main/java/com/hanse021/telfind/data/ApiClient.kt` — konfigurasi Retrofit, token, dan alamat server.
- `Setup-Gradle.cmd` — bootstrap Gradle Wrapper pertama kali untuk Windows.
