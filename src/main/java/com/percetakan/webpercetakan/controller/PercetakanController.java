package com.percetakan.webpercetakan.controller;

import com.percetakan.webpercetakan.model.*;
import com.percetakan.webpercetakan.repository.PelangganRepository;
import com.percetakan.webpercetakan.repository.PesananRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class PercetakanController {

    private final PesananRepository pesananRepo;
    private final PelangganRepository pelangganRepo;

    public PercetakanController(PesananRepository pesananRepo, PelangganRepository pelangganRepo) {
        this.pesananRepo = pesananRepo;
        this.pelangganRepo = pelangganRepo;
    }

    // --- HALAMAN LOGIN ---
    @GetMapping("/login")
    public String halamanLogin(HttpSession session) {
        if (session.getAttribute("adminLogin") != null) {
            return "redirect:/";
        }
        return "login";
    }

    @PostMapping("/login")
    public String prosesLogin(@RequestParam String username, @RequestParam String password, HttpSession session, Model model) {
        if (username.equals("admin") && password.equals("admin123")) {
            session.setAttribute("adminLogin", "Admin Percetakan");
            return "redirect:/";
        }
        model.addAttribute("error", "Username atau Password salah!");
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    // --- HALAMAN 1: DASHBOARD & INPUT PESANAN ---
    @GetMapping("/")
    public String dashboard(HttpSession session, Model model) {
        if (session.getAttribute("adminLogin") == null) return "redirect:/login";
        model.addAttribute("daftarPesanan", pesananRepo.findAll());
        model.addAttribute("totalPelanggan", pelangganRepo.count());
        return "index";
    }

    // --- HALAMAN 2: DAFTAR ANTREAN PESANAN ---
    @GetMapping("/pesanan")
    public String halamanPesanan(HttpSession session, Model model) {
        if (session.getAttribute("adminLogin") == null) return "redirect:/login";
        model.addAttribute("daftarPesanan", pesananRepo.findAll());
        return "pesanan";
    }

    // --- HALAMAN 3: DATA PELANGGAN ---
    @GetMapping("/pelanggan")
    public String halamanPelanggan(HttpSession session, Model model) {
        if (session.getAttribute("adminLogin") == null) return "redirect:/login";
        model.addAttribute("daftarPelanggan", pelangganRepo.findAll());
        return "pelanggan";
    }

    // --- AKSI SIMPAN, SELESAI, HAPUS ---
    @PostMapping("/simpan")
    public String simpanPesanan(
            @RequestParam String nama,
            @RequestParam String noHp,
            @RequestParam String jenisLayanan,
            @RequestParam String namaLayanan,
            @RequestParam(defaultValue = "1") int jumlah,
            @RequestParam(defaultValue = "0") double harga) {

        Pelanggan p = new Pelanggan(nama, noHp);
        Layanan l = jenisLayanan.equals("Cetak")
                ? new Cetak(namaLayanan, jumlah, harga)
                : new Desain(namaLayanan, harga);

        pesananRepo.save(new Pesanan(p, l));
        return "redirect:/pesanan";
    }

    @GetMapping("/selesai/{id}")
    public String ubahStatus(@PathVariable int id) {
        Pesanan p = pesananRepo.findById(id).orElse(null);
        if (p != null) {
            p.setStatus("Selesai");
            pesananRepo.save(p);
        }
        return "redirect:/pesanan";
    }

    @GetMapping("/hapus/{id}")
    public String hapusPesanan(@PathVariable int id) {
        pesananRepo.deleteById(id);
        return "redirect:/pesanan";
    }
}
