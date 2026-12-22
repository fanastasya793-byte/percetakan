package com.percetakan.webpercetakan.model;
import jakarta.persistence.*;

@Entity
@Table(name = "layanan")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Layanan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int idLayanan;
    private String namaLayanan;

    public Layanan() {}
    public Layanan(String namaLayanan) { this.namaLayanan = namaLayanan; }
    public abstract double hitungBiaya();
    public int getIdLayanan() { return idLayanan; }
    public String getNamaLayanan() { return namaLayanan; }
}
