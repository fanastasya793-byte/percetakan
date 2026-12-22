package com.percetakan.webpercetakan.model;
import jakarta.persistence.*;

@Entity
@Table(name = "memesan")
public class Pesanan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int idPesanan;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "id_pelanggan")
    private Pelanggan pelanggan;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "id_layanan")
    private Layanan layanan;

    private double totalBiaya;
    private String status = "Diproses";

    public Pesanan() {}
    public Pesanan(Pelanggan pelanggan, Layanan layanan) {
        this.pelanggan = pelanggan;
        this.layanan = layanan;
        this.totalBiaya = layanan.hitungBiaya();
    }
    public int getIdPesanan() { return idPesanan; }
    public Pelanggan getPelanggan() { return pelanggan; }
    public Layanan getLayanan() { return layanan; }
    public double getTotalBiaya() { return totalBiaya; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
