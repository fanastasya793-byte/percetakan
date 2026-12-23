package com.percetakan.webpercetakan.model;

import jakarta.persistence.*;

/**
 * Entity Tabel 3: layanan (Parent Class)
 * Penerapan OOP - INHERITANCE (Parent Abstract Class) & INTERFACE (implements HitungTransaksi):
 * Menggunakan strategi JPA InheritanceType.JOINED sehingga tabel anak (cetak & desain)
 * memiliki FK id_layanan yang merujuk langsung ke layanan.id_layanan.
 */
@Entity
@Table(name = "layanan")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Layanan implements HitungTransaksi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_layanan")
    private int idLayanan;

    @Column(name = "nama_layanan", nullable = false, length = 150)
    private String namaLayanan;

    @Column(name = "kategori", nullable = false, length = 50)
    private String kategori;

    @Column(name = "deskripsi")
    private String deskripsi;

    // Penerapan OOP - KONSTRUKTOR DEFAULT
    public Layanan() {
    }

    // Penerapan OOP - KONSTRUKTOR BERPARAMETER (Constructor Overloading)
    public Layanan(String namaLayanan, String kategori) {
        this.namaLayanan = namaLayanan;
        this.kategori = kategori;
    }

    // Constructor Overloading lengkap dengan deskripsi
    public Layanan(String namaLayanan, String kategori, String deskripsi) {
        this.namaLayanan = namaLayanan;
        this.kategori = kategori;
        this.deskripsi = deskripsi;
    }

    // Penerapan OOP - POLIMORFISME (Method Overriding di subclass Cetak & Desain)
    @Override
    public abstract double hitungBiaya();

    /**
     * Penerapan OOP - POLIMORFISME (Method Overloading):
     * Memiliki nama sama dengan hitungBiaya(), namun menerima parameter diskonPersen
     * untuk menghitung total biaya setelah diskon (0% - 100%).
     */
    @Override
    public double hitungBiaya(double diskonPersen) {
        double biayaDasar = hitungBiaya();
        double persenValid = Math.max(0.0, Math.min(diskonPersen, 100.0));
        return biayaDasar - (biayaDasar * persenValid / 100.0);
    }

    @Override
    public String getKategoriLayanan() {
        return this.kategori;
    }

    // Penerapan OOP - ENKAPSULASI (Getter & Setter lengkap)
    public int getIdLayanan() {
        return idLayanan;
    }

    public void setIdLayanan(int idLayanan) {
        this.idLayanan = idLayanan;
    }

    public String getNamaLayanan() {
        return namaLayanan;
    }

    public void setNamaLayanan(String namaLayanan) {
        this.namaLayanan = namaLayanan;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }
}