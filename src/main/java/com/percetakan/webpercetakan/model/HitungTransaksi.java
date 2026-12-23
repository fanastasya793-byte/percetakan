package com.percetakan.webpercetakan.model;

/**
 * Penerapan OOP - INTERFACE:
 * Mendefinisikan kontrak perhitungan biaya dan informasi ringkasan transaksi
 * yang wajib diimplementasikan oleh kelas Layanan beserta turunannya (Cetak & Desain).
 */
public interface HitungTransaksi {

    /**
     * Menghitung total biaya dasar layanan.
     */
    double hitungBiaya();

    /**
     * Penerapan OOP - METHOD OVERLOADING (kontrak interface):
     * Menghitung total biaya layanan setelah dikurangi diskon (dalam persen).
     */
    double hitungBiaya(double diskonPersen);

    /**
     * Menghasilkan teks ringkasan detail layanan (berbeda untuk Cetak dan Desain).
     */
    String getRingkasanLayanan();

    /**
     * Mengembalikan kategori layanan ("Cetak" atau "Desain").
     */
    String getKategoriLayanan();
}