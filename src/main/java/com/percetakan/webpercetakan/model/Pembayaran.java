package com.percetakan.webpercetakan.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity Tabel 7: pembayaran
 * Berelasi 1-to-1 ke tabel pesanan melalui id_pesanan UNIQUE FK.
 */
@Entity
@Table(name = "pembayaran")
public class Pembayaran {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pembayaran")
    private int idPembayaran;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_pesanan", nullable = false, unique = true)
    private Pesanan pesanan;

    @Column(name = "metode_bayar", nullable = false, length = 50)
    private String metodeBayar; // Tunai, Transfer Bank, QRIS, E-Wallet

    @Column(name = "jumlah_bayar", nullable = false)
    private double jumlahBayar;

    @Column(name = "status_bayar", nullable = false, length = 30)
    private String statusBayar = "Belum Bayar"; // Belum Bayar, Menunggu Verifikasi, Lunas

    @Column(name = "tanggal_bayar")
    private LocalDateTime tanggalBayar;

    // Penerapan OOP - KONSTRUKTOR DEFAULT
    public Pembayaran() {
        this.statusBayar = "Belum Bayar";
    }

    // Penerapan OOP - KONSTRUKTOR BERPARAMETER (Constructor Overloading)
    public Pembayaran(Pesanan pesanan, String metodeBayar, double jumlahBayar) {
        this.pesanan = pesanan;
        this.metodeBayar = (metodeBayar != null && !metodeBayar.isBlank()) ? metodeBayar : "Tunai";
        this.jumlahBayar = jumlahBayar;
        this.statusBayar = "Belum Bayar";
    }

    // Constructor Overloading lengkap dengan status dan tanggal bayar
    public Pembayaran(Pesanan pesanan, String metodeBayar, double jumlahBayar, String statusBayar, LocalDateTime tanggalBayar) {
        this.pesanan = pesanan;
        this.metodeBayar = (metodeBayar != null && !metodeBayar.isBlank()) ? metodeBayar : "Tunai";
        this.jumlahBayar = jumlahBayar;
        this.statusBayar = (statusBayar != null && !statusBayar.isBlank()) ? statusBayar : "Belum Bayar";
        this.tanggalBayar = tanggalBayar;
    }

    // Penerapan OOP - ENKAPSULASI (Getter & Setter lengkap)
    public int getIdPembayaran() {
        return idPembayaran;
    }

    public void setIdPembayaran(int idPembayaran) {
        this.idPembayaran = idPembayaran;
    }

    public Pesanan getPesanan() {
        return pesanan;
    }

    public void setPesanan(Pesanan pesanan) {
        this.pesanan = pesanan;
    }

    public String getMetodeBayar() {
        return metodeBayar;
    }

    public void setMetodeBayar(String metodeBayar) {
        this.metodeBayar = metodeBayar;
    }

    public double getJumlahBayar() {
        return jumlahBayar;
    }

    public void setJumlahBayar(double jumlahBayar) {
        this.jumlahBayar = jumlahBayar;
    }

    public String getStatusBayar() {
        return statusBayar;
    }

    public void setStatusBayar(String statusBayar) {
        this.statusBayar = statusBayar;
    }

    public LocalDateTime getTanggalBayar() {
        return tanggalBayar;
    }

    public void setTanggalBayar(LocalDateTime tanggalBayar) {
        this.tanggalBayar = tanggalBayar;
    }
}