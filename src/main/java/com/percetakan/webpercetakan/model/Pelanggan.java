package com.percetakan.webpercetakan.model;

import jakarta.persistence.*;

/**
 * Entity Tabel 2: pelanggan
 * Menyimpan data profil pelanggan (baik yang terdaftar punya akun User maupun walk-in).
 */
@Entity
@Table(name = "pelanggan")
public class Pelanggan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pelanggan")
    private int idPelanggan;

    // Relasi One-to-One opsional ke tabel users (id_user UNIQUE FK)
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_user", unique = true)
    private User user;

    @Column(name = "nama", nullable = false, length = 100)
    private String nama;

    @Column(name = "no_hp", nullable = false, length = 25)
    private String noHp;

    @Column(name = "alamat")
    private String alamat;

    // Penerapan OOP - KONSTRUKTOR DEFAULT
    public Pelanggan() {
    }

    // Penerapan OOP - KONSTRUKTOR BERPARAMETER (Constructor Overloading - pelanggan walk-in)
    public Pelanggan(String nama, String noHp) {
        this.nama = nama;
        this.noHp = noHp;
    }

    // Constructor Overloading dengan alamat
    public Pelanggan(String nama, String noHp, String alamat) {
        this.nama = nama;
        this.noHp = noHp;
        this.alamat = alamat;
    }

    // Constructor Overloading lengkap dengan relasi akun User
    public Pelanggan(User user, String nama, String noHp, String alamat) {
        this.user = user;
        this.nama = nama;
        this.noHp = noHp;
        this.alamat = alamat;
    }

    // Penerapan OOP - ENKAPSULASI (Getter & Setter lengkap)
    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }
}