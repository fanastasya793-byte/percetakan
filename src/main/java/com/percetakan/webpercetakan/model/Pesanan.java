package com.percetakan.webpercetakan.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity Tabel 6: pesanan
 * Berelasi ke pelanggan (FK id_pelanggan), layanan (FK id_layanan),
 * users/admin (FK id_admin), dan pembayaran (1-to-1).
 */
@Entity
@Table(name = "pesanan")
public class Pesanan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pesanan")
    private int idPesanan;

    // PERBAIKAN BUG: Tidak menggunakan CascadeType.ALL agar saat pesanan dihapus,
    // data pelanggan TIDAK ikut terhapus.
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_pelanggan", nullable = false)
    private Pelanggan pelanggan;

    // Relasi ke parent Layanan (mendukung objek polimorfik Cetak maupun Desain)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_layanan", nullable = false)
    private Layanan layanan;

    // Relasi opsional ke User ber-role ADMIN yang menangani/menginput pesanan
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_admin")
    private User admin;

    @Column(name = "tanggal_pesan", nullable = false)
    private LocalDateTime tanggalPesan;

    @Column(name = "total_biaya", nullable = false)
    private double totalBiaya;

    @Column(name = "status", nullable = false, length = 30)
    private String status = "Menunggu"; // Menunggu -> Diproses -> Selesai

    @Column(name = "catatan")
    private String catatan;

    // Relasi 1-to-1 dengan Pembayaran (dihapus otomatis jika Pesanan dihapus)
    @OneToOne(mappedBy = "pesanan", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private Pembayaran pembayaran;

    // Penerapan OOP - KONSTRUKTOR DEFAULT
    public Pesanan() {
        this.tanggalPesan = LocalDateTime.now();
        this.status = "Menunggu";
    }

    // Penerapan OOP - KONSTRUKTOR BERPARAMETER (Constructor Overloading tanpa diskon)
    public Pesanan(Pelanggan pelanggan, Layanan layanan) {
        this.pelanggan = pelanggan;
        this.layanan = layanan;
        this.tanggalPesan = LocalDateTime.now();
        this.totalBiaya = (layanan != null) ? layanan.hitungBiaya() : 0.0;
        this.status = "Menunggu";
    }

    // Constructor Overloading lengkap dengan admin, diskon (memanggil Method Overloading), dan catatan
    public Pesanan(Pelanggan pelanggan, Layanan layanan, User admin, double diskonPersen, String catatan) {
        this.pelanggan = pelanggan;
        this.layanan = layanan;
        this.admin = admin;
        this.tanggalPesan = LocalDateTime.now();
        this.totalBiaya = (layanan != null)
                ? (diskonPersen > 0 ? layanan.hitungBiaya(diskonPersen) : layanan.hitungBiaya())
                : 0.0;
        this.status = "Menunggu";
        this.catatan = catatan;
    }

    @PrePersist
    protected void onCreate() {
        if (this.tanggalPesan == null) {
            this.tanggalPesan = LocalDateTime.now();
        }
        if (this.status == null || this.status.isBlank()) {
            this.status = "Menunggu";
        }
    }

    // Penerapan OOP - ENKAPSULASI (Getter & Setter lengkap)
    public int getIdPesanan() {
        return idPesanan;
    }

    public void setIdPesanan(int idPesanan) {
        this.idPesanan = idPesanan;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        this.pelanggan = pelanggan;
    }

    public Layanan getLayanan() {
        return layanan;
    }

    public void setLayanan(Layanan layanan) {
        this.layanan = layanan;
    }

    public User getAdmin() {
        return admin;
    }

    public void setAdmin(User admin) {
        this.admin = admin;
    }

    public LocalDateTime getTanggalPesan() {
        return tanggalPesan;
    }

    public void setTanggalPesan(LocalDateTime tanggalPesan) {
        this.tanggalPesan = tanggalPesan;
    }

    public double getTotalBiaya() {
        return totalBiaya;
    }

    public void setTotalBiaya(double totalBiaya) {
        this.totalBiaya = totalBiaya;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    public void setPembayaran(Pembayaran pembayaran) {
        this.pembayaran = pembayaran;
    }
}