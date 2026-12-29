package com.percetakan.webpercetakan.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity Tabel: daftar_harga
 * Menyimpan master tarif resmi produk Cetak & Jasa Desain yang dikelola oleh Admin.
 */
@Entity
@Table(name = "daftar_harga")
public class DaftarHarga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_harga")
    private int idHarga;

    @Column(name = "kategori", nullable = false, length = 30)
    private String kategori; // "Cetak" atau "Desain"

    @Column(name = "nama_produk", nullable = false, unique = true, length = 120)
    private String namaProduk;

    @Column(name = "harga", nullable = false)
    private double harga;

    @Column(name = "satuan", nullable = false, length = 30)
    private String satuan; // "lembar", "pcs", "paket"

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Penerapan OOP - KONSTRUKTOR DEFAULT
    public DaftarHarga() {
        this.updatedAt = LocalDateTime.now();
    }

    // Penerapan OOP - KONSTRUKTOR BERPARAMETER (Constructor Overloading)
    public DaftarHarga(String kategori, String namaProduk, double harga, String satuan) {
        this.kategori = kategori;
        this.namaProduk = namaProduk;
        this.harga = Math.max(0.0, harga);
        this.satuan = (satuan != null && !satuan.isBlank()) ? satuan : ("Desain".equalsIgnoreCase(kategori) ? "paket" : "lembar");
        this.updatedAt = LocalDateTime.now();
    }

    @PrePersist
    @PreUpdate
    protected void onSave() {
        this.updatedAt = LocalDateTime.now();
    }

    // Getter & Setter lengkap
    public int getIdHarga() { return idHarga; }
    public void setIdHarga(int idHarga) { this.idHarga = idHarga; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public String getNamaProduk() { return namaProduk; }
    public void setNamaProduk(String namaProduk) { this.namaProduk = namaProduk; }

    public double getHarga() { return harga; }
    public void setHarga(double harga) { this.harga = Math.max(0.0, harga); }

    public String getSatuan() { return satuan; }
    public void setSatuan(String satuan) { this.satuan = satuan; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}