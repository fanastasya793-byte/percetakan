package com.percetakan.webpercetakan.model;

import jakarta.persistence.*;

/**
 * Entity Tabel 4: cetak (Child Class dari Layanan)
 * Penerapan OOP - INHERITANCE (Cetak extends Layanan) & POLIMORFISME (Method Overriding).
 */
@Entity
@Table(name = "cetak")
@PrimaryKeyJoinColumn(name = "id_layanan")
public class Cetak extends Layanan {

    @Column(name = "jumlah", nullable = false)
    private int jumlah;

    @Column(name = "harga_per_lembar", nullable = false)
    private double hargaPerLembar;

    @Column(name = "jenis_kertas", nullable = false, length = 100)
    private String jenisKertas;

    @Column(name = "ukuran", nullable = false, length = 50)
    private String ukuran;

    // Penerapan OOP - KONSTRUKTOR DEFAULT
    public Cetak() {
        super();
        setKategori("Cetak");
    }

    // Penerapan OOP - KONSTRUKTOR BERPARAMETER (Constructor Overloading dengan super(...))
    public Cetak(String namaLayanan, int jumlah, double hargaPerLembar) {
        super(namaLayanan, "Cetak");
        this.jumlah = Math.max(1, jumlah);
        this.hargaPerLembar = Math.max(0.0, hargaPerLembar);
        this.jenisKertas = "Art Paper 150gr";
        this.ukuran = "A4";
    }

    // Constructor Overloading lengkap
    public Cetak(String namaLayanan, String deskripsi, int jumlah, double hargaPerLembar, String jenisKertas, String ukuran) {
        super(namaLayanan, "Cetak", deskripsi);
        this.jumlah = Math.max(1, jumlah);
        this.hargaPerLembar = Math.max(0.0, hargaPerLembar);
        this.jenisKertas = (jenisKertas != null && !jenisKertas.isBlank()) ? jenisKertas : "Art Paper 150gr";
        this.ukuran = (ukuran != null && !ukuran.isBlank()) ? ukuran : "A4";
    }

    /**
     * Penerapan OOP - POLIMORFISME (Method Overriding):
     * Biaya Cetak = jumlah lembar/pcs * harga per lembar.
     */
    @Override
    public double hitungBiaya() {
        return jumlah * hargaPerLembar;
    }

    /**
     * Penerapan OOP - POLIMORFISME (Method Overriding):
     * Format ringkasan khusus untuk layanan Cetak (pcs, jenis kertas, ukuran).
     */
    @Override
    public String getRingkasanLayanan() {
        return jumlah + " pcs | Kertas: " + jenisKertas + " | Ukuran: " + ukuran;
    }

    @Override
    public String getKategoriLayanan() {
        return "Cetak";
    }

    // Penerapan OOP - ENKAPSULASI (Getter & Setter lengkap)
    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = Math.max(1, jumlah);
    }

    public double getHargaPerLembar() {
        return hargaPerLembar;
    }

    public void setHargaPerLembar(double hargaPerLembar) {
        this.hargaPerLembar = Math.max(0.0, hargaPerLembar);
    }

    public String getJenisKertas() {
        return jenisKertas;
    }

    public void setJenisKertas(String jenisKertas) {
        this.jenisKertas = jenisKertas;
    }

    public String getUkuran() {
        return ukuran;
    }

    public void setUkuran(String ukuran) {
        this.ukuran = ukuran;
    }
}