# OperKos

**OperKos: Aplikasi Preloved Barang Kos Bekas untuk Mahasiswa**

Aplikasi Android untuk jual beli barang kos bekas (preloved) antar mahasiswa dan pengguna umum.
Project Akhir Pengembangan Aplikasi Mobile (PAM) 2026.

## 1. Identitas

| | |
|---|---|
| Nama | Miftahul Jannah |
| NIM | 20240140191 |
| Kelas | C |
| Universitas | Universitas Muhammadiyah Yogyakarta |

## 2. Repository

- Android: https://github.com/miftahuljannahhh/0191_OperKos
- Backend: https://github.com/miftahuljannahhh/0191_OperKosAPI

## 3. Teknologi

- **Android:** Kotlin, Jetpack Compose, MVVM, Navigation Compose, Retrofit + Gson, DataStore, Coil
- **Backend:** Express.js di atas Node.js, PostgreSQL (Neon), JWT (access dan refresh token)

## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek OperKos berdasarkan riwayat git commit:

### 🗓️ Persiapan (11 November 2026)

- **Inisialisasi Project** (`ec2ccb8`): Initial commit, pembuatan project Android dengan Jetpack Compose.

### 🗓️ Minggu 1 (15 Desember 2026 - 21 Desember 2026)

- **Setup Lingkungan** (`32cbb52`): Penambahan dependency (Retrofit, Gson, DataStore, Coil, Navigation Compose), izin internet, dan konfigurasi jaringan untuk HTTP lokal.
- **Struktur Package MVVM** (`8fcbac6`): Pembuatan package `modeldata`, `apiservice`, `repositori`, `viewmodel`, `uicontroller`, dan `view`.
- **Dokumentasi** (`5b833c3`): Penambahan README beserta progres mingguan.
- **Model Data Autentikasi** (`9c3eaee`): Data class pengguna serta permintaan dan respons register, login, refresh token, dan logout.
- **ApiService Autentikasi** (`a1daaca`): Interface Retrofit untuk endpoint register, login, refresh, logout, dan data pengguna saat ini.
- **Penyimpanan Token JWT** (`f768ec9`): Penyimpanan access token, refresh token, dan peran pengguna dengan DataStore.

