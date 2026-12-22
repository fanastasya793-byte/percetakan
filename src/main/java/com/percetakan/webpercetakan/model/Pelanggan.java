package com.percetakan.webpercetakan.model;
import jakarta.persistence.*;

@Entity
@Table(name = "pelanggan")
public class Pelanggan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int idPelanggan;
    private String nama;
    private String noHp;

    public Pelanggan() {}
    public Pelanggan(String nama, String noHp) {
        this.nama = nama;
        this.noHp = noHp;
    }
    public int getIdPelanggan() { return idPelanggan; }
    public String getNama() { return nama; }
    public String getNoHp() { return noHp; }
}
