package com.percetakan.webpercetakan.controller;

import com.percetakan.webpercetakan.model.*;
import com.percetakan.webpercetakan.repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
public class PercetakanController {

    private final UserRepository userRepo;
    private final PelangganRepository pelangganRepo;
    private final LayananRepository layananRepo;
    private final PesananRepository pesananRepo;
    private final PembayaranRepository pembayaranRepo;

    public PercetakanController(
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

    // =========================================================================
    // HELPER PROTEKSI SESSION & ROLE
    // =========================================================================
    private boolean isLoggedIn(HttpSession session) {
        return session.getAttribute("userId") != null && session.getAttribute("userRole") != null;
    }

    private boolean isAdmin(HttpSession session) {
        return isLoggedIn(session) && "ADMIN".equals(session.getAttribute("userRole"));
    }

    private boolean isPelanggan(HttpSession session) {
        return isLoggedIn(session) && "PELANGGAN".equals(session.getAttribute("userRole"));
    }

    private String redirectByRole(HttpSession session) {
        if (isAdmin(session)) {
            return "redirect:/admin/dashboard";
        }
        if (isPelanggan(session)) {
            return "redirect:/pelanggan/dashboard";
        }
        return "redirect:/login";
    }

    private Pelanggan getPelangganLogin(HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return null;
        }
        return pelangganRepo.findByUser_IdUser(userId).orElse(null);
    }

    // =========================================================================
    // AUTENTIKASI: ROOT, LOGIN, REGISTER, LOGOUT
    // =========================================================================
    @GetMapping("/")
    public String root(HttpSession session) {
        return redirectByRole(session);
    }

    @GetMapping("/login")
    public String halamanLogin(HttpSession session) {
        if (isLoggedIn(session)) {
            return redirectByRole(session);
        }
        return "login";
    }

    @PostMapping("/login")
    public String prosesLogin(
            @RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            Model model) {

        Optional<User> userOpt = userRepo.findByUsername(username.trim());
        if (userOpt.isPresent() && userOpt.get().getPassword().equals(password)) {
            User user = userOpt.get();
            session.setAttribute("userId", user.getIdUser());
            session.setAttribute("userNama", user.getNamaLengkap());
            session.setAttribute("userRole", user.getRole());
            return redirectByRole(session);
        }

        model.addAttribute("error", "Username atau password salah! Silakan coba lagi.");
        return "login";
    }

    @GetMapping("/register")
    public String halamanRegister(HttpSession session) {
        if (isLoggedIn(session)) {
            return redirectByRole(session);
        }
        return "register";
    }

    @PostMapping("/register")
    public String prosesRegister(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String namaLengkap,
            @RequestParam String noHp,
            @RequestParam(required = false, defaultValue = "") String alamat,
            Model model,
            RedirectAttributes redirectAttributes) {

        String cleanUsername = username.trim();
        String cleanNama = namaLengkap.trim();
        String cleanNoHp = noHp.trim();
        String cleanAlamat = alamat.trim();

        if (cleanUsername.isEmpty() || password.isEmpty() || cleanNama.isEmpty() || cleanNoHp.isEmpty()) {
            model.addAttribute("error", "Semua kolom wajib harus diisi!");
            return "register";
        }

        if (userRepo.existsByUsername(cleanUsername)) {
            model.addAttribute("error", "Username '" + cleanUsername + "' sudah digunakan. Pilih username lain.");
            return "register";
        }

        User userBaru = userRepo.save(new User(cleanUsername, password, cleanNama, "PELANGGAN"));

        Optional<Pelanggan> existingPelanggan = pelangganRepo.findFirstByNoHp(cleanNoHp);
        if (existingPelanggan.isPresent() && existingPelanggan.get().getUser() == null) {
            Pelanggan p = existingPelanggan.get();
            p.setUser(userBaru);
            p.setNama(cleanNama);
            if (!cleanAlamat.isEmpty()) {
                p.setAlamat(cleanAlamat);
            }
            pelangganRepo.save(p);
        } else {
            pelangganRepo.save(new Pelanggan(userBaru, cleanNama, cleanNoHp, cleanAlamat));
        }

        redirectAttributes.addFlashAttribute("sukses", "Registrasi berhasil! Silakan login dengan akun baru Anda.");
        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    // =========================================================================
    // ROLE 1: ADMIN (DASHBOARD ANALITIK & HALAMAN INPUT TERPISAH)
    // =========================================================================
    @GetMapping("/admin/dashboard")
    public String adminDashboard(HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return redirectByRole(session);
        }

        List<Pesanan> semuaPesanan = pesananRepo.findAllByOrderByIdPesananDesc();
        List<Pelanggan> semuaPelanggan = pelangganRepo.findAllByOrderByIdPelangganDesc();
        List<Pembayaran> semuaPembayaran = pembayaranRepo.findAllByOrderByIdPembayaranDesc();

        long belumSelesai = semuaPesanan.stream()
                .filter(p -> !"Selesai".equalsIgnoreCase(p.getStatus()))
                .count();

        double pendapatanLunas = semuaPembayaran.stream()
                .filter(b -> "Lunas".equalsIgnoreCase(b.getStatusBayar()))
                .mapToDouble(Pembayaran::getJumlahBayar)
                .sum();

        double uangMenungguVerif = semuaPembayaran.stream()
                .filter(b -> "Menunggu Verifikasi".equalsIgnoreCase(b.getStatusBayar()))
                .mapToDouble(Pembayaran::getJumlahBayar)
                .sum();

        double uangBelumBayar = semuaPembayaran.stream()
                .filter(b -> "Belum Bayar".equalsIgnoreCase(b.getStatusBayar()))
                .mapToDouble(Pembayaran::getJumlahBayar)
                .sum();

        long countLunas = semuaPembayaran.stream()
                .filter(b -> "Lunas".equalsIgnoreCase(b.getStatusBayar()))
                .count();

        long countMenungguVerif = semuaPembayaran.stream()
                .filter(b -> "Menunggu Verifikasi".equalsIgnoreCase(b.getStatusBayar()))
                .count();

        long countBelumBayar = semuaPembayaran.stream()
                .filter(b -> "Belum Bayar".equalsIgnoreCase(b.getStatusBayar()))
                .count();

        List<Pembayaran> tagihanBelumLunas = semuaPembayaran.stream()
                .filter(b -> !"Lunas".equalsIgnoreCase(b.getStatusBayar()))
                .collect(Collectors.toList());

        model.addAttribute("userNama", session.getAttribute("userNama"));
        model.addAttribute("totalPesanan", semuaPesanan.size());
        model.addAttribute("belumSelesai", belumSelesai);
        model.addAttribute("totalPelanggan", semuaPelanggan.size());
        model.addAttribute("pendapatanLunas", pendapatanLunas);
        model.addAttribute("uangMenungguVerif", uangMenungguVerif);
        model.addAttribute("uangBelumBayar", uangBelumBayar);
        model.addAttribute("totalPiutang", uangBelumBayar + uangMenungguVerif);
        model.addAttribute("countLunas", countLunas);
        model.addAttribute("countMenungguVerif", countMenungguVerif);
        model.addAttribute("countBelumBayar", countBelumBayar);
        model.addAttribute("tagihanBelumLunas", tagihanBelumLunas);
        return "admin/dashboard";
    }

    @GetMapping("/admin/input")
    public String adminInputPesanan(HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return redirectByRole(session);
        }

        model.addAttribute("userNama", session.getAttribute("userNama"));
        model.addAttribute("daftarPelanggan", pelangganRepo.findAllByOrderByIdPelangganDesc());
        return "admin/input";
    }

    @PostMapping("/admin/pesanan/simpan")
    public String adminSimpanPesanan(
            @RequestParam(required = false) Integer pelangganId,
            @RequestParam(required = false, defaultValue = "") String nama,
            @RequestParam(required = false, defaultValue = "") String noHp,
            @RequestParam(required = false, defaultValue = "") String alamat,
            @RequestParam String jenisLayanan,
            @RequestParam String namaLayanan,
            @RequestParam(required = false, defaultValue = "") String deskripsi,
            @RequestParam(defaultValue = "1") int jumlah,
            @RequestParam(defaultValue = "0") double hargaPerLembar,
            @RequestParam(required = false, defaultValue = "Art Paper 150gr") String jenisKertas,
            @RequestParam(required = false, defaultValue = "A4") String ukuran,
            @RequestParam(defaultValue = "0") double hargaDesain,
            @RequestParam(defaultValue = "2") int jumlahRevisi,
            @RequestParam(required = false, defaultValue = "PNG, PDF") String formatFile,
            @RequestParam(defaultValue = "0") double diskonPersen,
            @RequestParam(defaultValue = "Tunai") String metodeBayar,
            @RequestParam(required = false, defaultValue = "") String catatan,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return redirectByRole(session);
        }

        Pelanggan pelanggan;
        if (pelangganId != null && pelangganId > 0) {
            pelanggan = pelangganRepo.findById(pelangganId).orElse(null);
            if (pelanggan == null) {
                redirectAttributes.addFlashAttribute("error", "Pelanggan yang dipilih tidak ditemukan.");
                return "redirect:/admin/input";
            }
        } else {
            String cleanNama = nama.trim();
            String cleanNoHp = noHp.trim();
            String cleanAlamat = alamat.trim();
            if (cleanNama.isEmpty() || cleanNoHp.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Pilih pelanggan terdaftar atau isi Nama dan No. HP pelanggan baru.");
                return "redirect:/admin/input";
            }
            Optional<Pelanggan> existing = pelangganRepo.findFirstByNoHp(cleanNoHp);
            if (existing.isPresent()) {
                pelanggan = existing.get();
                if ((pelanggan.getAlamat() == null || pelanggan.getAlamat().isBlank()) && !cleanAlamat.isEmpty()) {
                    pelanggan.setAlamat(cleanAlamat);
                    pelanggan = pelangganRepo.save(pelanggan);
                }
            } else {
                pelanggan = pelangganRepo.save(new Pelanggan(cleanNama, cleanNoHp, cleanAlamat));
            }
        }

        Layanan layanan;
        if ("Desain".equalsIgnoreCase(jenisLayanan)) {
            layanan = new Desain(namaLayanan.trim(), deskripsi.trim(), hargaDesain, jumlahRevisi, formatFile.trim());
        } else {
            layanan = new Cetak(namaLayanan.trim(), deskripsi.trim(), jumlah, hargaPerLembar, jenisKertas.trim(), ukuran.trim());
        }
        layanan = layananRepo.save(layanan);

        Integer adminId = (Integer) session.getAttribute("userId");
        User admin = (adminId != null) ? userRepo.findById(adminId).orElse(null) : null;

        Pesanan pesanan = new Pesanan(pelanggan, layanan, admin, diskonPersen, catatan.trim());
        pesanan = pesananRepo.save(pesanan);

        Pembayaran pembayaran = new Pembayaran(pesanan, metodeBayar, pesanan.getTotalBiaya());
        pembayaranRepo.save(pembayaran);

        redirectAttributes.addFlashAttribute("sukses", "Pesanan #" + pesanan.getIdPesanan() + " berhasil ditambahkan!");
        return "redirect:/admin/pesanan";
    }

    @GetMapping("/admin/pesanan")
    public String adminPesanan(
            @RequestParam(required = false) String q,
            HttpSession session,
            Model model) {
        if (!isAdmin(session)) {
            return redirectByRole(session);
        }

        List<Pesanan> daftarPesanan = (q != null && !q.isBlank())
                ? pesananRepo.searchPesanan(q.trim())
                : pesananRepo.findAllByOrderByIdPesananDesc();

        model.addAttribute("userNama", session.getAttribute("userNama"));
        model.addAttribute("daftarPesanan", daftarPesanan);
        model.addAttribute("keyword", q != null ? q : "");
        return "admin/pesanan";
    }

    @GetMapping("/admin/pesanan/status/{id}")
    public String adminUbahStatus(
            @PathVariable int id,
            @RequestParam String status,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            return redirectByRole(session);
        }

        pesananRepo.findById(id).ifPresent(p -> {
            p.setStatus(status);
            Integer adminId = (Integer) session.getAttribute("userId");
            if (p.getAdmin() == null && adminId != null) {
                userRepo.findById(adminId).ifPresent(p::setAdmin);
            }
            pesananRepo.save(p);
            redirectAttributes.addFlashAttribute("sukses", "Status pesanan #" + id + " diubah menjadi " + status + ".");
        });

        return "redirect:/admin/pesanan";
    }

    @GetMapping("/admin/pesanan/verifikasi/{id}")
    public String adminVerifikasiDariPesanan(
            @PathVariable int id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            return redirectByRole(session);
        }

        pembayaranRepo.findByPesanan_IdPesanan(id).ifPresent(b -> {
            b.setStatusBayar("Lunas");
            b.setTanggalBayar(LocalDateTime.now());
            pembayaranRepo.save(b);
            redirectAttributes.addFlashAttribute("sukses", "Pembayaran pesanan #" + id + " telah diverifikasi LUNAS.");
        });

        return "redirect:/admin/pesanan";
    }

    @GetMapping("/admin/pesanan/hapus/{id}")
    public String adminHapusPesanan(
            @PathVariable int id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            return redirectByRole(session);
        }

        Optional<Pesanan> pesananOpt = pesananRepo.findById(id);
        if (pesananOpt.isPresent()) {
            Pesanan pesanan = pesananOpt.get();
            Integer idLayanan = (pesanan.getLayanan() != null) ? pesanan.getLayanan().getIdLayanan() : null;
            pesananRepo.delete(pesanan);
            if (idLayanan != null) {
                try {
                    layananRepo.deleteById(idLayanan);
                } catch (Exception ignored) {
                }
            }
            redirectAttributes.addFlashAttribute("sukses", "Pesanan #" + id + " berhasil dihapus (data pelanggan tetap tersimpan).");
        }

        return "redirect:/admin/pesanan";
    }

    @GetMapping("/admin/pelanggan")
    public String adminPelanggan(HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return redirectByRole(session);
        }

        List<Pelanggan> daftarPelanggan = pelangganRepo.findAllByOrderByIdPelangganDesc();
        long jumlahTerdaftar = daftarPelanggan.stream().filter(p -> p.getUser() != null).count();
        long jumlahWalkIn = daftarPelanggan.size() - jumlahTerdaftar;

        model.addAttribute("userNama", session.getAttribute("userNama"));
        model.addAttribute("daftarPelanggan", daftarPelanggan);
        model.addAttribute("jumlahTerdaftar", jumlahTerdaftar);
        model.addAttribute("jumlahWalkIn", jumlahWalkIn);
        return "admin/pelanggan";
    }

    @GetMapping("/admin/pembayaran")
    public String adminPembayaran(HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return redirectByRole(session);
        }

        List<Pembayaran> daftarPembayaran = pembayaranRepo.findAllByOrderByIdPembayaranDesc();
        long jumlahLunas = daftarPembayaran.stream()
                .filter(b -> "Lunas".equalsIgnoreCase(b.getStatusBayar()))
                .count();
        long belumLunas = daftarPembayaran.size() - jumlahLunas;
        double totalPendapatan = daftarPembayaran.stream()
                .filter(b -> "Lunas".equalsIgnoreCase(b.getStatusBayar()))
                .mapToDouble(Pembayaran::getJumlahBayar)
                .sum();

        model.addAttribute("userNama", session.getAttribute("userNama"));
        model.addAttribute("daftarPembayaran", daftarPembayaran);
        model.addAttribute("jumlahLunas", jumlahLunas);
        model.addAttribute("belumLunas", belumLunas);
        model.addAttribute("totalPendapatan", totalPendapatan);
        return "admin/pembayaran";
    }

    @GetMapping("/admin/pembayaran/verifikasi/{id}")
    public String adminVerifikasiPembayaran(
            @PathVariable int id,
            @RequestParam(required = false, defaultValue = "pembayaran") String from,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            return redirectByRole(session);
        }

        pembayaranRepo.findById(id).ifPresent(b -> {
            b.setStatusBayar("Lunas");
            b.setTanggalBayar(LocalDateTime.now());
            pembayaranRepo.save(b);
            redirectAttributes.addFlashAttribute("sukses", "Pembayaran #" + id + " berhasil diverifikasi LUNAS.");
        });

        return "dashboard".equalsIgnoreCase(from) ? "redirect:/admin/dashboard" : "redirect:/admin/pembayaran";
    }

    // =========================================================================
    // ROLE 2: PELANGGAN (DASHBOARD ANALITIK & HALAMAN PESAN TERPISAH)
    // =========================================================================
    @GetMapping("/pelanggan/dashboard")
    public String pelangganDashboard(HttpSession session, Model model) {
        if (!isPelanggan(session)) {
            return redirectByRole(session);
        }

        Pelanggan pelanggan = getPelangganLogin(session);
        if (pelanggan == null) {
            session.invalidate();
            return "redirect:/login";
        }

        List<Pesanan> pesananSaya = pesananRepo.findByPelanggan_IdPelangganOrderByIdPesananDesc(pelanggan.getIdPelanggan());
        long sedangBerjalan = pesananSaya.stream()
                .filter(p -> !"Selesai".equalsIgnoreCase(p.getStatus()))
                .count();
        long selesai = pesananSaya.stream()
                .filter(p -> "Selesai".equalsIgnoreCase(p.getStatus()))
                .count();

        double uangLunas = pesananSaya.stream()
                .filter(p -> p.getPembayaran() != null && "Lunas".equalsIgnoreCase(p.getPembayaran().getStatusBayar()))
                .mapToDouble(Pesanan::getTotalBiaya)
                .sum();
        double uangMenungguVerif = pesananSaya.stream()
                .filter(p -> p.getPembayaran() != null && "Menunggu Verifikasi".equalsIgnoreCase(p.getPembayaran().getStatusBayar()))
                .mapToDouble(Pesanan::getTotalBiaya)
                .sum();
        double uangBelumBayar = pesananSaya.stream()
                .filter(p -> p.getPembayaran() != null && "Belum Bayar".equalsIgnoreCase(p.getPembayaran().getStatusBayar()))
                .mapToDouble(Pesanan::getTotalBiaya)
                .sum();

        long countLunas = pesananSaya.stream()
                .filter(p -> p.getPembayaran() != null && "Lunas".equalsIgnoreCase(p.getPembayaran().getStatusBayar()))
                .count();
        long countMenungguVerif = pesananSaya.stream()
                .filter(p -> p.getPembayaran() != null && "Menunggu Verifikasi".equalsIgnoreCase(p.getPembayaran().getStatusBayar()))
                .count();
        long countBelumBayar = pesananSaya.stream()
                .filter(p -> p.getPembayaran() != null && "Belum Bayar".equalsIgnoreCase(p.getPembayaran().getStatusBayar()))
                .count();

        model.addAttribute("userNama", session.getAttribute("userNama"));
        model.addAttribute("pelanggan", pelanggan);
        model.addAttribute("totalPesanan", pesananSaya.size());
        model.addAttribute("sedangBerjalan", sedangBerjalan);
        model.addAttribute("selesai", selesai);
        model.addAttribute("uangLunas", uangLunas);
        model.addAttribute("uangMenungguVerif", uangMenungguVerif);
        model.addAttribute("uangBelumBayar", uangBelumBayar);
        model.addAttribute("totalTagihanBelumBayar", uangBelumBayar + uangMenungguVerif);
        model.addAttribute("countLunas", countLunas);
        model.addAttribute("countMenungguVerif", countMenungguVerif);
        model.addAttribute("countBelumBayar", countBelumBayar);
        model.addAttribute("pesananTerbaru", pesananSaya.stream().limit(5).collect(Collectors.toList()));
        return "pelanggan/dashboard";
    }

    @GetMapping("/pelanggan/pesan")
    public String pelangganFormPesan(HttpSession session, Model model) {
        if (!isPelanggan(session)) {
            return redirectByRole(session);
        }

        Pelanggan pelanggan = getPelangganLogin(session);
        if (pelanggan == null) {
            session.invalidate();
            return "redirect:/login";
        }

        model.addAttribute("userNama", session.getAttribute("userNama"));
        model.addAttribute("pelanggan", pelanggan);
        return "pelanggan/pesan";
    }

    @PostMapping("/pelanggan/pesanan/simpan")
    public String pelangganSimpanPesanan(
            @RequestParam String jenisLayanan,
            @RequestParam String namaLayanan,
            @RequestParam(required = false, defaultValue = "") String deskripsi,
            @RequestParam(defaultValue = "1") int jumlah,
            @RequestParam(defaultValue = "0") double hargaPerLembar,
            @RequestParam(required = false, defaultValue = "Art Paper 150gr") String jenisKertas,
            @RequestParam(required = false, defaultValue = "A4") String ukuran,
            @RequestParam(defaultValue = "0") double hargaDesain,
            @RequestParam(defaultValue = "2") int jumlahRevisi,
            @RequestParam(required = false, defaultValue = "PNG, PDF") String formatFile,
            @RequestParam(defaultValue = "Transfer Bank") String metodeBayar,
            @RequestParam(required = false, defaultValue = "") String catatan,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isPelanggan(session)) {
            return redirectByRole(session);
        }

        Pelanggan pelanggan = getPelangganLogin(session);
        if (pelanggan == null) {
            session.invalidate();
            return "redirect:/login";
        }

        Layanan layanan;
        if ("Desain".equalsIgnoreCase(jenisLayanan)) {
            layanan = new Desain(namaLayanan.trim(), deskripsi.trim(), hargaDesain, jumlahRevisi, formatFile.trim());
        } else {
            layanan = new Cetak(namaLayanan.trim(), deskripsi.trim(), jumlah, hargaPerLembar, jenisKertas.trim(), ukuran.trim());
        }
        layanan = layananRepo.save(layanan);

        Pesanan pesanan = new Pesanan(pelanggan, layanan, null, 0, catatan.trim());
        pesanan = pesananRepo.save(pesanan);

        Pembayaran pembayaran = new Pembayaran(pesanan, metodeBayar, pesanan.getTotalBiaya());
        pembayaranRepo.save(pembayaran);

        redirectAttributes.addFlashAttribute("sukses", "Pesanan #" + pesanan.getIdPesanan() + " berhasil dibuat! Silakan lakukan konfirmasi pembayaran.");
        return "redirect:/pelanggan/pesanan";
    }

    @GetMapping("/pelanggan/pesanan")
    public String pelangganPesanan(HttpSession session, Model model) {
        if (!isPelanggan(session)) {
            return redirectByRole(session);
        }

        Pelanggan pelanggan = getPelangganLogin(session);
        if (pelanggan == null) {
            session.invalidate();
            return "redirect:/login";
        }

        List<Pesanan> daftarPesanan = pesananRepo.findByPelanggan_IdPelangganOrderByIdPesananDesc(pelanggan.getIdPelanggan());
        model.addAttribute("userNama", session.getAttribute("userNama"));
        model.addAttribute("pelanggan", pelanggan);
        model.addAttribute("daftarPesanan", daftarPesanan);
        return "pelanggan/pesanan";
    }

    @GetMapping("/pelanggan/pesanan/bayar/{id}")
    public String pelangganKonfirmasiBayar(
            @PathVariable int id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isPelanggan(session)) {
            return redirectByRole(session);
        }

        Pelanggan pelanggan = getPelangganLogin(session);
        if (pelanggan == null) {
            return "redirect:/login";
        }

        Optional<Pesanan> pesananOpt = pesananRepo.findById(id);
        if (pesananOpt.isPresent() && pesananOpt.get().getPelanggan().getIdPelanggan() == pelanggan.getIdPelanggan()) {
            pembayaranRepo.findByPesanan_IdPesanan(id).ifPresent(b -> {
                if (!"Lunas".equalsIgnoreCase(b.getStatusBayar())) {
                    b.setStatusBayar("Menunggu Verifikasi");
                    b.setTanggalBayar(LocalDateTime.now());
                    pembayaranRepo.save(b);
                    redirectAttributes.addFlashAttribute("sukses", "Konfirmasi pembayaran untuk pesanan #" + id + " terkirim! Menunggu verifikasi Admin.");
                }
            });
        }

        return "redirect:/pelanggan/pesanan";
    }
}