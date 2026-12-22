package com.percetakan.webpercetakan.model;
import jakarta.persistence.*;

@Entity
@Table(name = "desain")
@PrimaryKeyJoinColumn(name = "id_layanan")
public class Desain extends Layanan {
    private double hargaDesain;

    public Desain() {}
    public Desain(String namaLayanan, double hargaDesain) {
        super(namaLayanan);
        this.hargaDesain = hargaDesain;
    }
    @Override
    public double hitungBiaya() { return hargaDesain; }
    public double getHargaDesain() { return hargaDesain; }
}
