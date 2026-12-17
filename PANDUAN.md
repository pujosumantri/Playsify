# Playsify — cara membuat APK lewat GitHub (tanpa Android Studio)

APK dibangun otomatis oleh server GitHub (GitHub Actions). Anda cukup upload folder ini ke repo GitHub.

## 1. Buat repo
1. Login ke github.com, klik **+** (kanan atas) → **New repository**.
2. Nama bebas, misalnya `pemutar-musik`. Pilih **Private**, karena folder ini berisi kunci tanda tangan APK.
3. Klik **Create repository**.

## 2. Upload file
1. Di halaman repo baru, klik **uploading an existing file**.
2. Ekstrak zip di komputer, buka folder `pemutar-musik-apk`, lalu **seret semua isinya** (bukan foldernya) ke halaman upload.
3. Klik **Commit changes**.

> Folder `.github` kadang tersembunyi dan tidak ikut terseret (terutama di Mac).
> Cek di repo apakah ada folder `.github/workflows/build.yml`. Kalau tidak ada:
> **Add file → Create new file**, isi nama `.github/workflows/build.yml`,
> tempel isi file `build.yml` dari zip, lalu **Commit changes**.

## 3. Tunggu build (±5–8 menit)
- Buka tab **Actions** di repo dan tunggu sampai tanda centang hijau ✅.
- Kalau gagal (❌): klik build-nya, buka langkah yang merah, salin pesan error-nya, dan kirim ke Claude.

## 4. Pasang di HP
1. Di HP, buka repo di browser → bagian **Releases** (kolom kanan) → unduh `PemutarMusik.apk`.
2. Buka file-nya. Kalau diminta, izinkan **"Instal aplikasi tidak dikenal"** untuk browser/File Manager.
3. Saat aplikasi pertama kali dibuka, izinkan **Musik dan audio** serta **Notifikasi**.

## Cara pakai
- Lagu **tidak disalin**: aplikasi membaca file MP3 langsung dari folder aslinya di HP (Music, Download, dll.).
- Lagu baru yang Anda simpan di HP: ketuk **+** → **Pindai ulang musik di HP**. Pemindaian juga berjalan otomatis setiap aplikasi dibuka.
- **Sembunyikan dari pustaka** tidak menghapus file asli.
- Lirik dicari otomatis di lrclib.net saat lagu diputar, dan butuh internet hanya untuk pencarian pertama. Setelah itu lirik tersimpan di aplikasi.
- Kontrol putar/jeda/lanjut ada di notifikasi dan layar kunci, dan lagu tetap berbunyi saat layar mati.

## Update aplikasi
Ubah file di repo (misalnya `www/index.html`), lalu commit. GitHub akan membangun APK baru.
Pasang APK baru **menimpa** yang lama: playlist dan lirik tetap aman karena kuncinya sama
(`android/app/musik.keystore`, jangan dihapus).

## Jika lagu berhenti saat layar mati
Beberapa merek HP (Xiaomi, Oppo, Vivo, Realme, Samsung) membatasi aplikasi di latar belakang.
Buka Setelan → Aplikasi → Playsify → **Baterai** → pilih **Tidak dibatasi** / **No restrictions**.
