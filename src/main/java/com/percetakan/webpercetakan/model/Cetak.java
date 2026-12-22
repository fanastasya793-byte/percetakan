package com.percetakan.webpercetakan.model;
import jakarta.persistence.*;

@Entity
@Table(name = "cetak")
@PrimaryKeyJoinColumn(name = "id_layanan")
public class Cetak extends Layanan {
    private int jumlah;
    private double hargaPerLembar;

    public Cetak() {}
    public Cetak(String namaLayanan, int jumlah, double hargaPerLembar) {
        super(namaLayanan);
        this.jumlah = jumlah;
        this.hargaPerLembar = hargaPerLembar;
    }
    @Override
    public double hitungBiaya() { return jumlah * hargaPerLembar; }
    public int getJumlah() { return jumlah; }
    public double getHargaPerLembar() { return hargaPerLembar; }
}
