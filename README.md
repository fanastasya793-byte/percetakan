# Sistem Informasi Manajemen Percetakan Digital (Web Percetakan)

Aplikasi berbasis web untuk mengelola data pelanggan dan pemesanan layanan percetakan digital (cetak dan desain) yang dibangun menggunakan **Java Spring Boot** dan **MySQL**.

## Anggota Kelompok (Kelompok 10)
* **Iqlima** (NIM: 250170236)
* **Syifa Nasyirah** (NIM: 250170192)
* **muhammad ramadhana aryandi** (NIM: 240170119)

## Teknologi yang Digunakan
* **Backend:** Java, Spring Boot, Spring Data JPA
* **Frontend:** HTML, CSS, Thymeleaf
* **Database:** MySQL (XAMPP)
* **Build Tool:** Maven

## Fitur Utama
* **Autentikasi Pengguna:** Halaman login untuk akses sistem (`login.html`).
* **Dashboard Utama:** Ringkasan dan navigasi utama manajemen percetakan (`index.html`).
* **Manajemen Data Pelanggan:** Tambah, lihat, ubah, dan hapus data pelanggan (`pelanggan.html`).
* **Manajemen Pemesanan Layanan (Cetak & Desain):** Pengelolaan transaksi pesanan yang terintegrasi dengan data pelanggan dan kategori layanan cetak maupun desain (`pesanan.html`).

## Struktur Entitas / Model (OOP & Database)
1. **Pelanggan:** Menyimpan informasi identitas dan kontak pelanggan.
2. **Pesanan:** Menyimpan transaksi pemesanan yang berelasi dengan pelanggan dan layanan.
3. **Layanan (Superclass):** Entitas induk untuk jenis layanan percetakan.
4. **Cetak (Subclass):** Entitas turunan layanan khusus kebutuhan cetak.
5. **Desain (Subclass):** Entitas turunan layanan khusus jasa desain.

## Cara Menjalankan Proyek Secara Lokal (Localhost)
### 1. Persiapan Database
1. Buka aplikasi **XAMPP**, lalu klik **Start** pada modul **Apache** dan **MySQL**.
2. Buka browser dan akses `http://localhost/phpmyadmin`.
3. Buat database baru dengan nama `db_percetakan1` *(sesuaikan dengan pengaturan di file `src/main/resources/application.properties`)*.

### 2. Menjalankan Aplikasi
1. Unduh atau *clone* repository ini ke laptop Anda:
   ```bash
   git clone https://github.com
