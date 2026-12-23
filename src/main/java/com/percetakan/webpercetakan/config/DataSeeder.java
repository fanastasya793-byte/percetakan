package com.percetakan.webpercetakan.config;

import com.percetakan.webpercetakan.model.*;
import com.percetakan.webpercetakan.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Mengisi data awal secara otomatis saat aplikasi dijalankan pertama kali
 * jika tabel users masih kosong.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepo;
    private final PelangganRepository pelangganRepo;
    private final LayananRepository layananRepo;
    private final PesananRepository pesananRepo;
    private final PembayaranRepository pembayaranRepo;

    public DataSeeder(
            UserRepository userRepo,
            PelangganRepository pelangganRepo,
            LayananRepository layananRepo,
            PesananRepository pesananRepo,
            PembayaranRepository pembayaranRepo) {
        this.userRepo = userRepo;
        this.pelangganRepo = pelangganRepo;
        this.layananRepo = layananRepo;
        this.pesananRepo = pesananRepo;
        this.pembayaranRepo = pembayaranRepo;
    }

    @Override
    public void run(String... args) {
        if (userRepo.count() > 0) {
            return;
        }

        // 1. Akun Admin
        User admin = userRepo.save(new User("admin", "admin123", "Admin Percetakan", "ADMIN"));

        // 2. Akun Pelanggan + Profil Pelanggan
        User budiUser = userRepo.save(new User("budi", "budi123", "Budi Santoso", "PELANGGAN"));
        Pelanggan budi = pelangganRepo.save(
                new Pelanggan(budiUser, "Budi Santoso", "081234567890", "Jl. Merdeka No. 10, Bandung")
        );

        // 3. Contoh Pesanan 1: Layanan Cetak (100 pcs x Rp 1.500 = Rp 150.000)
        Layanan layananCetak = layananRepo.save(
                new Cetak(
                        "Cetak Brosur Promosi Full Color",
                        "Cetak brosur dua sisi laminasi glossy",
                        100,
                        1500.0,
                        "Art Paper 150gr",
                        "A5"
                )
        );
        Pesanan pesanan1 = new Pesanan(budi, layananCetak, admin, 0, "Mohon warna sesuai file PDF yang dikirim");
        pesanan1.setStatus("Diproses");
        pesanan1 = pesananRepo.save(pesanan1);

        Pembayaran bayar1 = new Pembayaran(
                pesanan1,
                "Transfer Bank",
                pesanan1.getTotalBiaya(),
                "Lunas",
                LocalDateTime.now()
        );
        pembayaranRepo.save(bayar1);

        // 4. Contoh Pesanan 2: Layanan Desain (Rp 150.000 + 2 revisi tambahan x Rp 15.000 = Rp 180.000)
        Layanan layananDesain = layananRepo.save(
                new Desain(
                        "Desain Logo & Kemasan Produk",
                        "Desain identitas brand modern dan siap cetak",
                        150000.0,
                        4,
                        "AI, PNG, PDF"
                )
        );
        Pesanan pesanan2 = new Pesanan(budi, layananDesain, admin, 0, "Tema warna ungu dan emas, 4x revisi");
        pesanan2.setStatus("Menunggu");
        pesanan2 = pesananRepo.save(pesanan2);

        Pembayaran bayar2 = new Pembayaran(
                pesanan2,
                "QRIS",
                pesanan2.getTotalBiaya(),
                "Belum Bayar",
                null
        );
        pembayaranRepo.save(bayar2);
    }
}