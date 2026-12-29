package com.percetakan.webpercetakan.model;

import jakarta.persistence.*;

/**
 * Entity Tabel 5: desain (Child Class dari Layanan)
 * Penerapan OOP - INHERITANCE (Desain extends Layanan) & POLIMORFISME (Method Overriding).
 */
@Entity
@Table(name = "desain")
@PrimaryKeyJoinColumn(name = "id_layanan")
public class Desain extends Layanan {

    @Column(name = "harga_desain", nullable = false)
    private double hargaDesain;

    @Column(name = "jumlah_revisi", nullable = false)
    private int jumlahRevisi;

    @Column(name = "format_file", nullable = false, length = 100)
    private String formatFile;

    // Penerapan OOP - KONSTRUKTOR DEFAULT
    public Desain() {
        super();
        setKategori("Desain");
    }

    // Penerapan OOP - KONSTRUKTOR BERPARAMETER (Constructor Overloading dengan super(...))
    public Desain(String namaLayanan, double hargaDesain) {
        super(namaLayanan, "Desain");
        this.hargaDesain = Math.max(0.0, hargaDesain);
        this.jumlahRevisi = 2;
        this.formatFile = "PNG, PDF";
    }

    // Constructor Overloading lengkap
    public Desain(String namaLayanan, String deskripsi, double hargaDesain, int jumlahRevisi, String formatFile) {
        super(namaLayanan, "Desain", deskripsi);
        this.hargaDesain = Math.max(0.0, hargaDesain);
        this.jumlahRevisi = Math.max(0, jumlahRevisi);
        this.formatFile = (formatFile != null && !formatFile.isBlank()) ? formatFile : "PNG, PDF";
    }

    /**
     * Penerapan OOP - POLIMORFISME (Method Overriding):
     * Biaya Desain = hargaDesain + (Math.max(0, jumlahRevisi - 2) * 15000).
     * Gratis 2x revisi, revisi tambahan dikenakan biaya Rp 15.000 per revisi.
     */
    @Override
    public double hitungBiaya() {
        return hargaDesain + (Math.max(0, jumlahRevisi - 2) * 15000.0);
    }

    /**
     * Penerapan OOP - POLIMORFISME (Method Overriding):
     * Format ringkasan khusus untuk layanan Desain (jumlah revisi & format file).
     */
    @Override
    public String getRingkasanLayanan() {
        int revisiBerbayar = Math.max(0, jumlahRevisi - 2);
        String infoRevisi = revisiBerbayar > 0
                ? jumlahRevisi + "x revisi (+" + revisiBerbayar + " berbayar)"
                : jumlahRevisi + "x revisi (gratis)";
        return infoRevisi + " | Format: " + formatFile;
    }

    @Override
    public String getKategoriLayanan() {
        return "Desain";
    }

    // Penerapan OOP - ENKAPSULASI (Getter & Setter lengkap)
    public double getHargaDesain() {
        return hargaDesain;
    }

    public void setHargaDesain(double hargaDesain) {
        this.hargaDesain = Math.max(0.0, hargaDesain);
    }

    public int getJumlahRevisi() {
        return jumlahRevisi;
    }

    public void setJumlahRevisi(int jumlahRevisi) {
        this.jumlahRevisi = Math.max(0, jumlahRevisi);
    }

    public String getFormatFile() {
        return formatFile;
    }

    public void setFormatFile(String formatFile) {
        this.formatFile = formatFile;
    }
}