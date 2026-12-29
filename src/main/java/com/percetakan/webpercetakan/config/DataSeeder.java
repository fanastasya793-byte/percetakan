package com.percetakan.webpercetakan.config;

import com.percetakan.webpercetakan.model.*;
import com.percetakan.webpercetakan.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Mengisi data awal secara otomatis saat aplikasi dijalankan pertama kali.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepo;
    private final PelangganRepository pelangganRepo;
    private final LayananRepository layananRepo;
    private final PesananRepository pesananRepo;
    private final PembayaranRepository pembayaranRepo;
    private final DaftarHargaRepository daftarHargaRepo;

    public DataSeeder(
            UserRepository userRepo,
            PelangganRepository pelangganRepo,
            LayananRepository layananRepo,
            PesananRepository pesananRepo,
            PembayaranRepository pembayaranRepo,
            DaftarHargaRepository daftarHargaRepo) {
        this.userRepo = userRepo;
        this.pelangganRepo = pelangganRepo;
        this.layananRepo = layananRepo;
        this.pesananRepo = pesananRepo;
        this.pembayaranRepo = pembayaranRepo;
        this.daftarHargaRepo = daftarHargaRepo;
    }

    @Override
    public void run(String... args) {
        // 1. Seed Master Daftar Harga jika masih kosong (independen dari users)
        if (daftarHargaRepo.count() == 0) {
            daftarHargaRepo.saveAll(List.of(
                    new DaftarHarga("Cetak", "Cetak Brosur", 1500, "lembar"),
                    new DaftarHarga("Cetak", "Cetak Kartu Nama", 800, "pcs"),
                    new DaftarHarga("Cetak", "Cetak Flyer", 1200, "lembar"),
                    new DaftarHarga("Cetak", "Cetak Poster", 8000, "lembar"),
                    new DaftarHarga("Cetak", "Cetak Banner", 25000, "pcs"),
                    new DaftarHarga("Cetak", "Cetak Stiker", 12000, "lembar"),
                    new DaftarHarga("Cetak", "Cetak Undangan", 3500, "pcs"),
                    new DaftarHarga("Cetak", "Cetak Buku", 35000, "pcs"),
                    new DaftarHarga("Cetak", "Cetak Katalog", 15000, "pcs"),
                    new DaftarHarga("Cetak", "Cetak Nota", 18000, "buku"),
                    new DaftarHarga("Desain", "Desain Logo", 150000, "paket"),
                    new DaftarHarga("Desain", "Desain Feed Instagram", 75000, "paket"),
                    new DaftarHarga("Desain", "Desain Banner", 100000, "paket"),
                    new DaftarHarga("Desain", "Desain Brosur", 120000, "paket"),
                    new DaftarHarga("Desain", "Desain Kartu Nama", 60000, "paket"),
                    new DaftarHarga("Desain", "Desain Menu", 130000, "paket"),
                    new DaftarHarga("Desain", "Desain Poster", 110000, "paket"),
                    new DaftarHarga("Desain", "Desain Undangan", 125000, "paket")
            ));
        }

        // 2. Seed Users, Pelanggan, dan 2 Contoh Pesanan jika tabel users kosong
        if (userRepo.count() > 0) {
            return;
        }

        User admin = userRepo.save(new User("admin", "admin123", "Admin Percetakan", "ADMIN"));
        User budiUser = userRepo.save(new User("budi", "budi123", "Budi Santoso", "PELANGGAN"));
        Pelanggan budi = pelangganRepo.save(
                new Pelanggan(budiUser, "Budi Santoso", "081234567890", "Jl. Merdeka No. 10, Bandung")
        );

        Layanan layananCetak = layananRepo.save(
                new Cetak("Cetak Brosur", "Cetak brosur dua sisi laminasi glossy", 100, 1500.0, "Art Paper 150gr", "A5")
        );
        Pesanan pesanan1 = new Pesanan(budi, layananCetak, admin, 0, "Mohon warna sesuai file PDF yang dikirim");
        pesanan1.setStatus("Diproses");
        pesanan1 = pesananRepo.save(pesanan1);
        pembayaranRepo.save(new Pembayaran(pesanan1, "Transfer Bank", pesanan1.getTotalBiaya(), "Lunas", LocalDateTime.now()));

        Layanan layananDesain = layananRepo.save(
                new Desain("Desain Logo", "Desain identitas brand modern dan siap cetak", 150000.0, 4, "AI, PNG, PDF")
        );
        Pesanan pesanan2 = new Pesanan(budi, layananDesain, admin, 0, "Tema warna ungu dan emas, 4x revisi");
        pesanan2.setStatus("Menunggu");
        pesanan2 = pesananRepo.save(pesanan2);
        pembayaranRepo.save(new Pembayaran(pesanan2, "QRIS", pesanan2.getTotalBiaya(), "Belum Bayar", null));
    }
}