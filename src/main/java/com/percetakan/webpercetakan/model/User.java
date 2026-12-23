package com.percetakan.webpercetakan.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity Tabel 1: users
 * Menyimpan akun autentikasi untuk 2 role: ADMIN dan PELANGGAN.
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_user")
    private int idUser;

    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "nama_lengkap", nullable = false, length = 100)
    private String namaLengkap;

    @Column(name = "role", nullable = false, length = 20)
    private String role; // "ADMIN" atau "PELANGGAN"

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Penerapan OOP - KONSTRUKTOR DEFAULT (dibutuhkan JPA)
    public User() {
        this.createdAt = LocalDateTime.now();
    }

    // Penerapan OOP - KONSTRUKTOR BERPARAMETER (Constructor Overloading)
    public User(String username, String password, String namaLengkap, String role) {
        this.username = username;
        this.password = password;
        this.namaLengkap = namaLengkap;
        this.role = role;
        this.createdAt = LocalDateTime.now();
    }

    // Constructor Overloading tambahan dengan tanggal spesifik
    public User(String username, String password, String namaLengkap, String role, LocalDateTime createdAt) {
        this.username = username;
        this.password = password;
        this.namaLengkap = namaLengkap;
        this.role = role;
        this.createdAt = (createdAt != null) ? createdAt : LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    // Penerapan OOP - ENKAPSULASI (Getter & Setter lengkap untuk semua field private)
    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}