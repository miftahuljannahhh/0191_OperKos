# OperKos

**OperKos: Aplikasi Preloved Barang Kos Bekas**

Aplikasi Android untuk jual beli barang kos bekas (preloved) bagi pengguna umum.
Project Akhir Pengembangan Aplikasi Mobile (PAM) 2026.

## 1. Identitas

| | |
|---|---|
| Nama | Miftahul Jannah |
| NIM | 20240140191 |
| Kelas | C |

## 2. Repository

- Android: https://github.com/miftahuljannahhh/0191_OperKos
- Backend: https://github.com/miftahuljannahhh/0191_API_OperKos

## 3. Teknologi

- **Android:** Kotlin, Jetpack Compose, MVVM, Navigation Compose, Retrofit + Gson, DataStore, Coil
- **Backend:** Express.js di atas Node.js, PostgreSQL (Neon), JWT (access dan refresh token)

## 4. Status Fitur

| Kode | Fitur (SRS) | Status |
|---|---|---|
| F1 | Autentikasi: register, login, JWT access dan refresh token, masuk otomatis, logout | ✅ Selesai |
| F2 | Otorisasi: menu berbeda untuk Admin dan Client, dicek juga di server | ✅ Selesai |
| F3 | Barang: CRUDS, foto dari galeri, katalog, Barang Saya, pencarian dan filter kategori | ✅ Selesai |
| F4 | Kategori: CRUDS oleh Admin, dibaca Client untuk form dan filter | ✅ Selesai |
| F5 | Pesanan: CRUDS, ubah status, Pesanan Saya dan Pesanan Masuk | ✅ Selesai |
| F6 | Favorit: CRUDS dengan catatan pribadi | ✅ Selesai |
| F7 | Kelola Pengguna: CRUDS akun oleh Admin dan ubah profil oleh Client | ✅ Selesai |
| F8 | Berkas Lokal: salinan foto dan ekspor riwayat pesanan ke CSV | ✅ Selesai |

## 5. Cara Menjalankan

Jalankan backend lebih dulu, baru aplikasi Android.

### Backend

Kebutuhan: Node.js (versi LTS) dan database PostgreSQL (Neon).

1. Unduh dan pasang dependency:

   ~~~
   git clone https://github.com/miftahuljannahhh/0191_API_OperKos.git
   cd 0191_API_OperKos
   npm install
   ~~~

2. Jalankan isi file `database/schema.sql` pada database (misalnya lewat SQL Editor Neon).
3. Buat file `.env` di folder backend:

   ~~~
   PORT=3000
   DATABASE_URL=<connection string PostgreSQL>
   JWT_ACCESS_SECRET=<teks acak yang panjang>
   JWT_REFRESH_SECRET=<teks acak lain yang panjang>
   ADMIN_EMAIL=<email Admin pertama>
   ADMIN_PASSWORD=<password Admin pertama>
   ~~~

4. Buat akun Admin: `node scripts/seedAdmin.js`
5. Jalankan server: `npm run dev` (alamat `http://localhost:3000`)

### Android

1. Clone repository ini, lalu buka di Android Studio dan tunggu Gradle Sync selesai.
2. Pastikan backend sedang berjalan.
3. Jalankan aplikasi di emulator (minimal Android 7.0 / API 24). Aplikasi mengakses backend di `http://10.0.2.2:3000/`, yaitu alamat laptop dilihat dari emulator.

## 6. Akun Demo

| Peran | Email | Password |
|---|---|---|
| Admin | admin@operkos.com | Admin123! |
| Client (penjual) | client1@gmail.com | rahasia123 |
| Client (pembeli) | pembeli@gmail.com | rahasia123 |

Akun Admin dibuat oleh `seedAdmin.js`. Pada database baru, akun Client didaftarkan lewat halaman Register.

## 7. Tangkapan Layar

### Client

| Login | Register | Beranda | Detail Barang |
|---|---|---|---|
| <img src="docs/screenshot/login.png" width="200"> | <img src="docs/screenshot/register.png" width="200"> | <img src="docs/screenshot/beranda.png" width="200"> | <img src="docs/screenshot/detail-barang.png" width="200"> |
| **Favorit** | **Pesanan** | **Detail Pesanan** | **Ekspor Riwayat** |
| <img src="docs/screenshot/favorit.png" width="200"> | <img src="docs/screenshot/pesanan.png" width="200"> | <img src="docs/screenshot/detail-pesanan.png" width="200"> | <img src="docs/screenshot/ekspor.png" width="200"> |
| **Barang Saya** | **Tambah Barang** | **Profil** | |
| <img src="docs/screenshot/barang-saya.png" width="200"> | <img src="docs/screenshot/form-barang.png" width="200"> | <img src="docs/screenshot/profil.png" width="200"> | |

### Admin

| Kategori | Client |
|---|---|
| <img src="docs/screenshot/kategori.png" width="200"> | <img src="docs/screenshot/client.png" width="200"> |

## 8. Progress Mingguan (Weekly Progress)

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
- **Interceptor & Refresh Token Otomatis** (`31f7f99`): Penempelan access token pada setiap permintaan dan permintaan token baru secara otomatis saat access token kedaluwarsa.
- **Repositori Autentikasi** (`9c91988`): Repositori register, login, dan logout beserta penanganan galat jaringan dan galat per kolom dari server.
- **ContainerApp & Kelas Application** (`1b1b3db`): Konfigurasi Retrofit dan OkHttp, serta kelas Application sebagai penyedia dependensi.
- **Navigasi Dasar** (`ed27bda`): Rute Login, Register, dan Beranda dengan Navigation Compose, serta judul layar di `strings.xml`.
- **ViewModel Login & PenyediaViewModel** (`16640e0`): Pengelolaan state dan validasi form login, serta factory penyedia ViewModel.
- **ViewModel Register** (`53ef8be`): Validasi register sesuai SRS (semua kolom wajib, email valid, nomor HP 10-15 digit, password minimal 8 karakter, konfirmasi password sama).
- **Layar Login** (`35745a7`): Halaman login dengan Jetpack Compose, komponen kolom isian yang dapat dipakai ulang, dan tampilan pesan galat dari server.
- **Penyesuaian Target SDK** (`0e2e89f`): Penyesuaian targetSdk agar aplikasi dapat mengakses backend lokal dari emulator.
- **Layar Register** (`c954139`): Halaman register dengan galat per kolom dari server dan kembali ke Login setelah berhasil.
- **Masuk Otomatis & Sesi Habis** (`b1557a7`): Pengguna langsung masuk bila token masih tersimpan dan otomatis kembali ke Login bila refresh token gagal atau setelah keluar.
- **Navigasi Bawah Sesuai Peran** (`d1f1ac0`): Bottom Navigation Client (Beranda, Barang Saya, Pesanan, Favorit, Profil) dan Admin (Kategori, Pengguna).
- **Lapisan Data Profil** (`8ab1ca7`): Model, ApiService, dan repositori untuk melihat dan mengubah profil.
- **Layar Profil & Keluar** (`e6764fa`): Halaman profil untuk mengubah nama dan nomor HP dengan validasi, serta tombol keluar dengan dialog konfirmasi.
- **Lapisan Data Kategori** (`57ff71a`): Model, ApiService, dan repositori untuk lihat, cari, tambah, ubah, dan hapus kategori.
- **ViewModel Kategori** (`c4d736d`): Pengelolaan daftar, pencarian, form tambah/ubah dengan validasi nama 3-50 karakter, dan konfirmasi hapus.
- **Layar Kategori (CRUDS Admin)** (`db8c69f`): Halaman kategori dengan pencarian, dialog form, dialog konfirmasi hapus, serta tampilan memuat, gagal, dan data kosong.
- **Lapisan Data Barang** (`0eae3b4`): Model, ApiService, dan repositori untuk katalog, barang saya, dan detail barang.
- **ViewModel Katalog** (`4af7b4b`): Pengelolaan katalog barang dengan pencarian kata kunci dan filter kategori.
- **Layar Katalog Barang** (`65ddaf0`): Halaman Beranda berisi barang tersedia milik pengguna lain dengan foto (AsyncImage), harga, kategori, dan kondisi.
- **Penyesuaian Model Barang dengan SRS** (`c0f8575`): Harga bertipe desimal sesuai RAT dan Barang Saya memakai `GET /api/barang?tipe=saya` sesuai tabel endpoint SRS.
- **Lapisan Data Tambah, Ubah, Hapus Barang** (`9ef884f`, `1aa8c57`): Pengiriman data dan foto barang secara multipart serta penyalinan foto ke penyimpanan internal sebelum diunggah.
- **Layar Barang Saya** (`e91ddf8`): Daftar seluruh barang milik sendiri beserta status, pencarian, tombol ubah, dan hapus dengan dialog konfirmasi.
- **ViewModel Form Barang** (`8cba765`): Validasi judul, harga, kategori, kondisi, deskripsi, dan foto, serta konfirmasi sebelum menyimpan perubahan.
- **Halaman Form Tambah & Ubah Barang** (`c4ab27e`): Pemilihan foto dari galeri tanpa kamera, pratinjau dari salinan foto, pilihan kategori dan kondisi, serta penyembunyian menu bawah di halaman form.


### 🗓️ Minggu 2 (22 Desember 2026 - 28 Desember 2026)

- **Lapisan Data Pesanan** (`debd88c`): Model, ApiService, dan repositori untuk membuat, melihat, mengubah status, dan menghapus pesanan.
- **Detail Barang & Ajukan Pesanan** (`a3d55c8`): Halaman detail barang (foto, harga, kategori, kondisi, penjual, status), tombol Pesan yang disembunyikan untuk barang sendiri, dan dialog catatan pesanan maksimal 300 karakter.
- **Halaman Pesanan** (`fc46443`): Tab Pesanan Saya dan Pesanan Masuk, pencarian nama barang, saring status, serta keterangan pembayaran di luar aplikasi.
- **ViewModel Detail Pesanan** (`cd60c03`): Pengelolaan detail pesanan, pilihan ubah status sesuai peran (penjual dan pembeli), dan hapus pesanan Selesai atau Dibatalkan.
- **Halaman Detail Pesanan** (`e22f5c4`): Detail pesanan dengan nomor HP pihak lawan yang hanya tampil saat Disetujui atau Selesai, tombol Setujui, Tolak, Tandai Selesai, dan Batalkan dengan dialog konfirmasi, serta hapus pesanan.
- **Ekspor Riwayat CSV** (`b4a1c91`): Ekspor seluruh pesanan pengguna ke file `riwayat_pesanan_<tanggal>_<jam>.csv` di penyimpanan internal tanpa nomor HP, lalu isi file dibaca kembali dan ditampilkan.
- **Lapisan Data Favorit** (`c49da72`): Model, ApiService, dan repositori untuk menyimpan, melihat, mencari, mengubah catatan, dan menghapus favorit.
- **Ikon Favorit di Detail Barang** (`3e9f32b`): Ikon hati untuk menyimpan barang milik pengguna lain ke Favorit, satu kali untuk setiap barang, dan tidak tampil pada barang sendiri.
- **Halaman Favorit** (`9107524`): Daftar favorit berisi foto, judul, harga, status dengan label Terjual, dan catatan, disertai pencarian judul atau catatan, ubah catatan maksimal 200 karakter, serta hapus dengan dialog konfirmasi.
- **Lapisan Data Kelola Pengguna** (`1073ebd`): Model akun tanpa password, ApiService, dan repositori untuk melihat, mencari, menambah, mengubah, dan menghapus akun oleh Admin.
- **ViewModel Kelola Pengguna** (`2840232`): Pencarian nama atau email, validasi tambah akun sesuai aturan register, ubah nama, peran, dan status aktif, serta hapus akun dengan konfirmasi.
- **Halaman Kelola Pengguna** (`791d67b`): Menu Client milik Admin berisi daftar akun dengan peran dan status, form tambah dan ubah, perlindungan akun Admin sendiri dari penurunan peran, penonaktifan, dan penghapusan, serta tombol Keluar dengan dialog konfirmasi.
- **Perbaikan Kelola Pengguna** (`a92c965`): Aplikasi tidak lagi tertutup saat menampilkan akun tanpa nomor HP, misalnya akun Admin hasil seed. Nomor HP kosong ditampilkan sebagai tanda strip.
- **Mode Edit Profil** (`8d6ed7a`): Profil tampil dalam mode lihat, lalu nama dan nomor HP baru dapat diubah setelah menekan Edit Profil, dengan pilihan Simpan atau Batal.
- **Bulatan Inisial Profil** (`1e6a8e1`): Bagian atas Profil menampilkan bulatan berisi inisial nama, nama, dan peran pengguna tanpa menambah data baru.
- **Konfirmasi Ubah Kategori** (`9b8d384`): Perubahan nama kategori oleh Admin didahului dialog konfirmasi sesuai REQ-KAT-04.
- **Peringatan Serah Terima** (`b1829e8`, `11d3b26`): Detail pesanan berstatus Disetujui menampilkan peringatan agar serah terima dilakukan di tempat yang aman sesuai SRS 5.2.
- **Penanganan Galat Data Server** (`0fde73d`): Data dari server yang formatnya tidak sesuai ditampilkan sebagai pesan kesalahan dengan tombol Coba Lagi, sehingga aplikasi tidak tertutup.
- **Konfirmasi Ubah Status Akun** (`db1db2d`): Admin mendapat dialog konfirmasi sebelum mengaktifkan atau menonaktifkan akun sesuai SRS 5.2.
- **Penguatan Validasi Backend** (repo backend `dab577a` sampai `16b33e8`): Nama kategori kembar ditolak tanpa membedakan huruf besar kecil, login gagal dibatasi 5 kali dalam 15 menit, pesanan aktif lain dibatalkan saat barang terjual, token dicabut saat akun dinonaktifkan, dan id wajib berupa angka.
- **Palet Warna Hijau Tosca** (`d8d2403`): Warna ungu bawaan template diganti palet hijau tosca untuk tema terang dan gelap, dan warna dinamis dimatikan supaya tampilan sama di semua perangkat.
- **Tampilan Gaya Modern** (`fdd1814`, `5c7a6af`): Judul halaman besar dan tebal, kolom cari berbentuk pil, kartu putih bersudut bulat, serta ikon pada tampilan data kosong.
- **Keterangan Pembayaran** (`09bc409`): Keterangan pembayaran di luar aplikasi ditampilkan di detail barang, dialog pesan, dan detail pesanan, sehingga daftar Pesanan lebih ringkas.
- **Label Status Berwarna** (`3803854`): Status barang dan pesanan tampil sebagai label pil berwarna, dengan Terjual berwarna merah.
- **Logo OperKos** (`01fc53e`): Halaman Login dan Register menampilkan logo bulat OperKos di atas judul.
- **Katalog Grid** (`4dc0ebb`): Beranda menampilkan katalog dua kolom dan memuat ulang data setiap dibuka, serta salinan foto disimpan di folder `operkos_photos`.
- **Kategori di Form Barang** (`cab4d9f`): Bila kategori gagal dimuat, form menampilkan pesan dan tombol Coba Lagi.
- **Perbaikan Jam Pesanan** (repo backend `3c96876`): Waktu dari database dibaca sebagai UTC sehingga jam pesanan tampil benar.
- **Validasi Input Backend** (repo backend `24104ef`): JSON rusak, id terlalu panjang, status akun yang tidak sesuai, dan kategori yang tidak ada dibalas dengan pesan yang jelas.
- **Tangkapan Layar** (`85fbc45`): Penambahan gambar halaman aplikasi untuk README.

### 🗓️ Minggu 3 (29 Desember 2026 - 4 Januari 2027)

- **Pengujian Aplikasi** (30 Desember 2026): Pengujian di emulator untuk login, barang, pesanan, favorit, profil, ekspor riwayat, menu Admin, dan kondisi server mati.
- **Perbaikan Hapus Kategori** (repo backend `89334fe`): Kategori yang masih dipakai barang ditolak dengan pesan yang jelas di PostgreSQL 18.
- **Data Admin di Environment Variable** (repo backend `95165ff`): Email dan password Admin pertama dibaca dari `.env` oleh `seedAdmin.js`.
- **Ikon Tombol Keluar** (`dc3680f`): Tombol Keluar di Profil memakai ikon yang sama dengan halaman Admin.
