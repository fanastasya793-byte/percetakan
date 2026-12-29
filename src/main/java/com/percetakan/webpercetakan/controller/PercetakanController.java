package com.percetakan.webpercetakan.controller;

import com.percetakan.webpercetakan.model.*;
import com.percetakan.webpercetakan.repository.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
public class PercetakanController {

    private static final Set<String> ALLOWED_STATUSES = Set.of("Menunggu", "Diproses", "Selesai");
    private static final Set<String> ALLOWED_PAYMENT_STATUSES = Set.of("Belum Bayar", "Menunggu Verifikasi", "Lunas");
    private static final Map<String, Double> HARGA_RESMI = Map.ofEntries(
            Map.entry("Cetak Brosur", 1500.0),
            Map.entry("Cetak Kartu Nama", 800.0),
            Map.entry("Cetak Flyer", 1200.0),
            Map.entry("Cetak Poster", 8000.0),
            Map.entry("Cetak Banner", 25000.0),
            Map.entry("Cetak Stiker", 12000.0),
            Map.entry("Cetak Undangan", 3500.0),
            Map.entry("Cetak Buku", 35000.0),
            Map.entry("Cetak Katalog", 15000.0),
            Map.entry("Cetak Nota", 18000.0),
            Map.entry("Desain Logo", 150000.0),
            Map.entry("Desain Feed Instagram", 75000.0),
            Map.entry("Desain Banner", 100000.0),
            Map.entry("Desain Brosur", 120000.0),
            Map.entry("Desain Kartu Nama", 60000.0),
            Map.entry("Desain Menu", 130000.0),
            Map.entry("Desain Poster", 110000.0),
            Map.entry("Desain Undangan", 125000.0)
    );
    private final UserRepository userRepo;
    private final PelangganRepository pelangganRepo;
    private final LayananRepository layananRepo;
    private final PesananRepository pesananRepo;
    private final PembayaranRepository pembayaranRepo;
    private final DaftarHargaRepository daftarHargaRepo;

    public PercetakanController(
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

    private double getHargaResmi(String namaProduk, double fallback) {
        if (namaProduk != null && !namaProduk.isBlank()) {
            Optional<DaftarHarga> dh = daftarHargaRepo.findByNamaProduk(namaProduk.trim());
            if (dh.isPresent()) {
                return dh.get().getHarga();
            }
            if (HARGA_RESMI.containsKey(namaProduk.trim())) {
                return HARGA_RESMI.get(namaProduk.trim());
            }
        }
        return Math.max(0.0, fallback);
    }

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
        if (isAdmin(session)) return "redirect:/admin/dashboard";
        if (isPelanggan(session)) return "redirect:/pelanggan/dashboard";
        return "redirect:/login";
    }

    private Pelanggan getPelangganLogin(HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        return (userId == null) ? null : pelangganRepo.findByUser_IdUser(userId).orElse(null);
    }

    private String asString(Object val, String defaultVal) {
        if (val == null) return defaultVal;
        String s = String.valueOf(val).trim();
        return s.isEmpty() ? defaultVal : s;
    }

    private int asInt(Object val, int defaultVal) {
        if (val == null) return defaultVal;
        try { return (int) Math.round(Double.parseDouble(String.valueOf(val).trim())); }
        catch (Exception e) { return defaultVal; }
    }

    private double asDouble(Object val, double defaultVal) {
        if (val == null) return defaultVal;
        try {
            String cleaned = String.valueOf(val).replaceAll("[^0-9.-]", "").trim();
            return cleaned.isEmpty() ? defaultVal : Double.parseDouble(cleaned);
        } catch (Exception e) { return defaultVal; }
    }

    // =========================================================================
    // AUTENTIKASI: ROOT, LOGIN, REGISTER, LOGOUT
    // =========================================================================
    @GetMapping("/")
    public String root(HttpSession session) { return redirectByRole(session); }

    @GetMapping("/login")
    public String halamanLogin(HttpSession session) {
        return isLoggedIn(session) ? redirectByRole(session) : "login";
    }

    @PostMapping("/login")
    public String prosesLogin(@RequestParam String username, @RequestParam String password, HttpServletRequest request, HttpSession session, Model model) {
        Optional<User> userOpt = userRepo.findByUsername(username.trim());
        if (userOpt.isPresent() && userOpt.get().getPassword().equals(password)) {
            User user = userOpt.get();
            request.changeSessionId();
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
        return isLoggedIn(session) ? redirectByRole(session) : "register";
    }

    @PostMapping("/register")
    @Transactional
    public String prosesRegister(
            @RequestParam String username, @RequestParam String password,
            @RequestParam String namaLengkap, @RequestParam String noHp,
            @RequestParam(required = false, defaultValue = "") String alamat,
            Model model, RedirectAttributes redirectAttributes) {
        String cleanUsername = username.trim(), cleanNama = namaLengkap.trim(), cleanNoHp = noHp.trim(), cleanAlamat = alamat.trim();
        if (cleanUsername.isEmpty() || password.isEmpty() || cleanNama.isEmpty() || cleanNoHp.isEmpty()) {
            model.addAttribute("error", "Semua kolom wajib harus diisi!");
            return "register";
        }
        if (userRepo.existsByUsername(cleanUsername)) {
            model.addAttribute("error", "Username '" + cleanUsername + "' sudah digunakan. Pilih username lain.");
            return "register";
        }
        User userBaru = userRepo.save(new User(cleanUsername, password, cleanNama, "PELANGGAN"));
        Optional<Pelanggan> existing = pelangganRepo.findFirstByNoHp(cleanNoHp);
        if (existing.isPresent() && existing.get().getUser() == null) {
            Pelanggan p = existing.get();
            p.setUser(userBaru);
            p.setNama(cleanNama);
            if (!cleanAlamat.isEmpty()) p.setAlamat(cleanAlamat);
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
    // ROLE 1: ADMIN (WAJIB LOGIN ADMIN)
    // =========================================================================
    @GetMapping("/admin/dashboard")
    public String adminDashboard(HttpSession session, Model model) {
        if (!isAdmin(session)) return redirectByRole(session);
        List<Pesanan> semuaPesanan = pesananRepo.findAllByOrderByIdPesananDesc();
        List<Pelanggan> semuaPelanggan = pelangganRepo.findAllByOrderByIdPelangganDesc();
        List<Pembayaran> semuaPembayaran = pembayaranRepo.findAllByOrderByIdPembayaranDesc();

        long belumSelesai = semuaPesanan.stream().filter(p -> !"Selesai".equalsIgnoreCase(p.getStatus())).count();
        double pendapatanLunas = semuaPembayaran.stream().filter(b -> "Lunas".equalsIgnoreCase(b.getStatusBayar())).mapToDouble(Pembayaran::getJumlahBayar).sum();
        double uangMenungguVerif = semuaPembayaran.stream().filter(b -> "Menunggu Verifikasi".equalsIgnoreCase(b.getStatusBayar())).mapToDouble(Pembayaran::getJumlahBayar).sum();
        double uangBelumBayar = semuaPembayaran.stream().filter(b -> "Belum Bayar".equalsIgnoreCase(b.getStatusBayar())).mapToDouble(Pembayaran::getJumlahBayar).sum();
        long countLunas = semuaPembayaran.stream().filter(b -> "Lunas".equalsIgnoreCase(b.getStatusBayar())).count();
        long countMenungguVerif = semuaPembayaran.stream().filter(b -> "Menunggu Verifikasi".equalsIgnoreCase(b.getStatusBayar())).count();
        long countBelumBayar = semuaPembayaran.stream().filter(b -> "Belum Bayar".equalsIgnoreCase(b.getStatusBayar())).count();
        List<Pembayaran> tagihanBelumLunas = semuaPembayaran.stream().filter(b -> !"Lunas".equalsIgnoreCase(b.getStatusBayar())).collect(Collectors.toList());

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
        if (!isAdmin(session)) return redirectByRole(session);
        model.addAttribute("userNama", session.getAttribute("userNama"));
        model.addAttribute("daftarPelanggan", pelangganRepo.findAllByOrderByIdPelangganDesc());
        return "admin/input";
    }

    @PostMapping("/admin/pesanan/simpan")
    @Transactional
    public String adminSimpanPesanan(
            @RequestParam(required = false) Integer pelangganId,
            @RequestParam(required = false, defaultValue = "") String nama,
            @RequestParam(required = false, defaultValue = "") String noHp,
            @RequestParam(required = false, defaultValue = "") String alamat,
            @RequestParam String jenisLayanan, @RequestParam String namaLayanan,
            @RequestParam(required = false, defaultValue = "") String deskripsi, @RequestParam(required = false, defaultValue = "") String warna,
            @RequestParam(defaultValue = "1") int jumlah, @RequestParam(defaultValue = "0") double hargaPerLembar,
            @RequestParam(required = false, defaultValue = "Art Paper 150gr") String jenisKertas,
            @RequestParam(required = false, defaultValue = "A4") String ukuran,
            @RequestParam(defaultValue = "0") double hargaDesain, @RequestParam(defaultValue = "2") int jumlahRevisi,
            @RequestParam(required = false, defaultValue = "PNG, PDF") String formatFile,
            @RequestParam(defaultValue = "0") double diskonPersen,
            @RequestParam(defaultValue = "Tunai") String metodeBayar,
            @RequestParam(required = false, defaultValue = "") String catatan,
            HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) return redirectByRole(session);

        Pelanggan pelanggan;
        if (pelangganId != null && pelangganId > 0) {
            pelanggan = pelangganRepo.findById(pelangganId).orElse(null);
            if (pelanggan == null) {
                redirectAttributes.addFlashAttribute("error", "Pelanggan yang dipilih tidak ditemukan.");
                return "redirect:/admin/input";
            }
        } else {
            String cleanNama = nama.trim(), cleanNoHp = noHp.trim(), cleanAlamat = alamat.trim();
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

        String deskripsiLengkap = (warna != null && !warna.isBlank()) ? (deskripsi.trim().isEmpty() ? "Warna: " + warna.trim() : deskripsi.trim() + " | Warna: " + warna.trim()) : deskripsi.trim();
        Layanan layanan = "Desain".equalsIgnoreCase(jenisLayanan)
                ? new Desain(namaLayanan.trim(), deskripsiLengkap, hargaDesain, jumlahRevisi, formatFile.trim())
                : new Cetak(namaLayanan.trim(), deskripsiLengkap, jumlah, hargaPerLembar, jenisKertas.trim(), ukuran.trim());
        layanan = layananRepo.save(layanan);

        Integer adminId = (Integer) session.getAttribute("userId");
        User admin = (adminId != null) ? userRepo.findById(adminId).orElse(null) : null;

        Pesanan pesanan = pesananRepo.save(new Pesanan(pelanggan, layanan, admin, diskonPersen, catatan.trim()));
        pembayaranRepo.save(new Pembayaran(pesanan, metodeBayar, pesanan.getTotalBiaya()));

        redirectAttributes.addFlashAttribute("sukses", "Pesanan #" + pesanan.getIdPesanan() + " berhasil ditambahkan!");
        return "redirect:/admin/pesanan";
    }
    @GetMapping("/admin/pesanan")
    public String adminPesanan(
            @RequestParam(required = false) String q,
            @RequestParam(required = false, defaultValue = "") String status,
            @RequestParam(required = false, defaultValue = "") String kategori,
            HttpSession session, Model model) {
        if (!isAdmin(session)) return redirectByRole(session);

        List<Pesanan> daftarPesanan = (q != null && !q.isBlank())
                ? pesananRepo.searchPesanan(q.trim())
                : pesananRepo.findAllByOrderByIdPesananDesc();
        if (status != null && !status.isBlank()) {
            daftarPesanan = daftarPesanan.stream().filter(p -> status.equalsIgnoreCase(p.getStatus())).collect(Collectors.toList());
        }
        if (kategori != null && !kategori.isBlank()) {
            daftarPesanan = daftarPesanan.stream().filter(p -> p.getLayanan() != null && kategori.equalsIgnoreCase(p.getLayanan().getKategoriLayanan())).collect(Collectors.toList());
        }

        model.addAttribute("userNama", session.getAttribute("userNama"));
        model.addAttribute("daftarPesanan", daftarPesanan);
        model.addAttribute("keyword", q != null ? q : "");
        model.addAttribute("filterStatus", status != null ? status : "");
        model.addAttribute("filterKategori", kategori != null ? kategori : "");
        return "admin/pesanan";
    }

    @GetMapping("/admin/pesanan/status/{id}")
    public String adminUbahStatus(@PathVariable int id, @RequestParam String status, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) return redirectByRole(session);
        if (!ALLOWED_STATUSES.contains(status)) {
            redirectAttributes.addFlashAttribute("error", "Status tidak valid.");
            return "redirect:/admin/pesanan";
        }
        pesananRepo.findById(id).ifPresent(p -> {
            p.setStatus(status);
            Integer adminId = (Integer) session.getAttribute("userId");
            if (p.getAdmin() == null && adminId != null) userRepo.findById(adminId).ifPresent(p::setAdmin);
            pesananRepo.save(p);
            redirectAttributes.addFlashAttribute("sukses", "Status pesanan #" + id + " diubah menjadi " + status + ".");
        });
        return "redirect:/admin/pesanan";
    }

    @GetMapping("/admin/pesanan/verifikasi/{id}")
    public String adminVerifikasiDariPesanan(@PathVariable int id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) return redirectByRole(session);
        pembayaranRepo.findByPesanan_IdPesanan(id).ifPresent(b -> {
            b.setStatusBayar("Lunas");
            b.setTanggalBayar(LocalDateTime.now());
            pembayaranRepo.save(b);
            redirectAttributes.addFlashAttribute("sukses", "Pembayaran pesanan #" + id + " telah diverifikasi LUNAS.");
        });
        return "redirect:/admin/pesanan";
    }

    @GetMapping("/admin/pesanan/status-bayar/{id}")
    @Transactional
    public String adminUbahStatusBayar(
            @PathVariable int id,
            @RequestParam String statusBayar,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) return redirectByRole(session);
        if (!ALLOWED_PAYMENT_STATUSES.contains(statusBayar)) {
            redirectAttributes.addFlashAttribute("error", "Status pembayaran tidak valid.");
            return "redirect:/admin/pesanan";
        }
        pembayaranRepo.findByPesanan_IdPesanan(id).ifPresent(b -> {
            b.setStatusBayar(statusBayar);
            b.setTanggalBayar("Lunas".equalsIgnoreCase(statusBayar) ? LocalDateTime.now() : null);
            pembayaranRepo.save(b);
            redirectAttributes.addFlashAttribute("sukses", "Status pembayaran pesanan #" + id + " diubah menjadi " + statusBayar + ".");
        });
        return "redirect:/admin/pesanan";
    }

    @GetMapping("/admin/pesanan/hapus/{id}")
    @Transactional
    public String adminHapusPesanan(@PathVariable int id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) return redirectByRole(session);
        pesananRepo.findById(id).ifPresent(pesanan -> {
            Integer idLayanan = (pesanan.getLayanan() != null) ? pesanan.getLayanan().getIdLayanan() : null;
            pesananRepo.delete(pesanan);
            if (idLayanan != null) {
                try { layananRepo.deleteById(idLayanan); } catch (Exception ignored) {}
            }
            redirectAttributes.addFlashAttribute("sukses", "Pesanan #" + id + " berhasil dihapus (data pelanggan tetap tersimpan).");
        });
        return "redirect:/admin/pesanan";
    }

    @GetMapping("/admin/pelanggan")
    public String adminPelanggan(HttpSession session, Model model) {
        if (!isAdmin(session)) return redirectByRole(session);
        List<Pelanggan> daftarPelanggan = pelangganRepo.findAllByOrderByIdPelangganDesc();
        long jumlahTerdaftar = daftarPelanggan.stream().filter(p -> p.getUser() != null).count();
        model.addAttribute("userNama", session.getAttribute("userNama"));
        model.addAttribute("daftarPelanggan", daftarPelanggan);
        model.addAttribute("jumlahTerdaftar", jumlahTerdaftar);
        model.addAttribute("jumlahWalkIn", daftarPelanggan.size() - jumlahTerdaftar);
        return "admin/pelanggan";
    }

    @GetMapping("/admin/pembayaran")
    public String adminPembayaran(HttpSession session, Model model) {
        if (!isAdmin(session)) return redirectByRole(session);
        List<Pembayaran> daftarPembayaran = pembayaranRepo.findAllByOrderByIdPembayaranDesc();
        long jumlahLunas = daftarPembayaran.stream().filter(b -> "Lunas".equalsIgnoreCase(b.getStatusBayar())).count();
        double totalPendapatan = daftarPembayaran.stream().filter(b -> "Lunas".equalsIgnoreCase(b.getStatusBayar())).mapToDouble(Pembayaran::getJumlahBayar).sum();
        model.addAttribute("userNama", session.getAttribute("userNama"));
        model.addAttribute("daftarPembayaran", daftarPembayaran);
        model.addAttribute("jumlahLunas", jumlahLunas);
        model.addAttribute("belumLunas", daftarPembayaran.size() - jumlahLunas);
        model.addAttribute("totalPendapatan", totalPendapatan);
        return "admin/pembayaran";
    }

    @GetMapping("/admin/pembayaran/verifikasi/{id}")
    public String adminVerifikasiPembayaran(
            @PathVariable int id,
            @RequestParam(required = false, defaultValue = "pembayaran") String from,
            HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) return redirectByRole(session);
        pembayaranRepo.findById(id).ifPresent(b -> {
            b.setStatusBayar("Lunas");
            b.setTanggalBayar(LocalDateTime.now());
            pembayaranRepo.save(b);
            redirectAttributes.addFlashAttribute("sukses", "Pembayaran #" + id + " berhasil diverifikasi LUNAS.");
        });
        return "dashboard".equalsIgnoreCase(from) ? "redirect:/admin/dashboard" : "redirect:/admin/pembayaran";
    }

    // =========================================================================
    // API EXPORT & IMPORT EXCEL (KHUSUS ADMIN)
    // =========================================================================
    @GetMapping("/admin/api/export/pesanan")
    @ResponseBody
    public ResponseEntity<?> exportDataPesanan(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String kategori,
            HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Harus login sebagai Admin"));
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        List<Pesanan> list = (q != null && !q.isBlank()) ? pesananRepo.searchPesanan(q.trim()) : pesananRepo.findAllByOrderByIdPesananDesc();
        if (status != null && !status.isBlank()) list = list.stream().filter(p -> status.equalsIgnoreCase(p.getStatus())).collect(Collectors.toList());
        if (kategori != null && !kategori.isBlank()) list = list.stream().filter(p -> p.getLayanan() != null && kategori.equalsIgnoreCase(p.getLayanan().getKategoriLayanan())).collect(Collectors.toList());

        List<Map<String, Object>> result = list.stream().map(p -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", "#" + p.getIdPesanan());
            m.put("tanggal", p.getTanggalPesan() != null ? p.getTanggalPesan().format(fmt) : "-");
            m.put("pelanggan", p.getPelanggan() != null ? p.getPelanggan().getNama() : "-");
            m.put("noHp", p.getPelanggan() != null ? p.getPelanggan().getNoHp() : "-");
            m.put("kategori", p.getLayanan() != null ? p.getLayanan().getKategoriLayanan() : "-");
            m.put("layanan", p.getLayanan() != null ? p.getLayanan().getNamaLayanan() : "-");
            m.put("ringkasan", p.getLayanan() != null ? p.getLayanan().getRingkasanLayanan() : "-");
            m.put("totalBiaya", p.getTotalBiaya());
            m.put("statusPesanan", p.getStatus());
            m.put("metodeBayar", p.getPembayaran() != null ? p.getPembayaran().getMetodeBayar() : "-");
            m.put("statusBayar", p.getPembayaran() != null ? p.getPembayaran().getStatusBayar() : "-");
            m.put("catatan", (p.getCatatan() != null && !p.getCatatan().isBlank()) ? p.getCatatan() : "-");
            return m;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/admin/api/export/pembayaran")
    @ResponseBody
    public ResponseEntity<?> exportDataPembayaran(HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Harus login sebagai Admin"));
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        List<Map<String, Object>> result = pembayaranRepo.findAllByOrderByIdPembayaranDesc().stream().map(b -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("idBayar", "#PAY-" + b.getIdPembayaran());
            m.put("idPesanan", b.getPesanan() != null ? "#" + b.getPesanan().getIdPesanan() : "-");
            m.put("pelanggan", (b.getPesanan() != null && b.getPesanan().getPelanggan() != null) ? b.getPesanan().getPelanggan().getNama() : "-");
            m.put("layanan", (b.getPesanan() != null && b.getPesanan().getLayanan() != null) ? b.getPesanan().getLayanan().getNamaLayanan() : "-");
            m.put("metodeBayar", b.getMetodeBayar());
            m.put("jumlahBayar", b.getJumlahBayar());
            m.put("statusBayar", b.getStatusBayar());
            m.put("tanggalBayar", b.getTanggalBayar() != null ? b.getTanggalBayar().format(fmt) : "-");
            return m;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/admin/api/export/pelanggan")
    @ResponseBody
    public ResponseEntity<?> exportDataPelanggan(HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Harus login sebagai Admin"));
        List<Map<String, Object>> result = pelangganRepo.findAllByOrderByIdPelangganDesc().stream().map(pl -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("nama", pl.getNama());
            m.put("noHp", pl.getNoHp());
            m.put("alamat", (pl.getAlamat() != null && !pl.getAlamat().isBlank()) ? pl.getAlamat() : "-");
            m.put("statusAkun", pl.getUser() != null ? "Terdaftar (@" + pl.getUser().getUsername() + ")" : "Walk-in (Tanpa Akun)");
            return m;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/admin/api/import/pesanan")
    @Transactional
    @ResponseBody
    public ResponseEntity<?> importDataPesanan(@RequestBody List<Map<String, Object>> rows, HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Harus login sebagai Admin"));
        if (rows == null || rows.isEmpty()) return ResponseEntity.badRequest().body(Map.of("error", "File Excel tidak berisi data pesanan."));

        Integer adminId = (Integer) session.getAttribute("userId");
        User admin = (adminId != null) ? userRepo.findById(adminId).orElse(null) : null;
        int importedCount = 0;

        for (Map<String, Object> row : rows) {
            String namaPel = asString(row.get("namaPelanggan"), "");
            String noHp = asString(row.get("noHp"), "");
            String namaLayanan = asString(row.get("namaLayanan"), "");
            if (namaPel.isEmpty() || noHp.isEmpty() || namaLayanan.isEmpty()) continue;

            String alamat = asString(row.get("alamat"), "");
            Pelanggan pelanggan = pelangganRepo.findFirstByNoHp(noHp)
                    .orElseGet(() -> pelangganRepo.save(new Pelanggan(namaPel, noHp, alamat)));

            String kategori = asString(row.get("kategori"), "Cetak");
            String deskripsi = asString(row.get("deskripsi"), "");
            Layanan layanan;
            if ("Desain".equalsIgnoreCase(kategori)) {
                layanan = new Desain(namaLayanan, deskripsi, asDouble(row.get("harga"), 150000), asInt(row.get("jumlah"), 2), asString(row.get("spesifikasi"), "AI, PNG, PDF"));
            } else {
                layanan = new Cetak(namaLayanan, deskripsi, Math.max(1, asInt(row.get("jumlah"), 1)), asDouble(row.get("harga"), 1000), asString(row.get("spesifikasi"), "Art Paper 150gr"), asString(row.get("ukuran"), "A4"));
            }
            layanan = layananRepo.save(layanan);

            Pesanan pesanan = pesananRepo.save(new Pesanan(pelanggan, layanan, admin, asDouble(row.get("diskon"), 0), asString(row.get("catatan"), "Import Excel")));
            String rawStatus = asString(row.get("statusBayar"), "Belum Bayar"); String statusBayar = "Lunas".equalsIgnoreCase(rawStatus) ? "Lunas" : ("Menunggu Verifikasi".equalsIgnoreCase(rawStatus) ? "Menunggu Verifikasi" : "Belum Bayar");
            pembayaranRepo.save(new Pembayaran(pesanan, asString(row.get("metodeBayar"), "Tunai"), pesanan.getTotalBiaya(), statusBayar, "Lunas".equalsIgnoreCase(statusBayar) ? LocalDateTime.now() : null));
            importedCount++;
        }
        return ResponseEntity.ok(Map.of("success", true, "imported", importedCount));
    }

    // =========================================================================
    // ROLE 2: PELANGGAN (PESANAN SAYA DIGABUNG KE BUAT PESANAN, PESAN SEKALIGUS,
    //                    FILTER, TANPA KONFIRMASI BAYAR OLEH USER)
    // =========================================================================
    @GetMapping("/pelanggan/dashboard")
    public String pelangganDashboard(HttpSession session, Model model) {
        if (!isPelanggan(session)) return redirectByRole(session);
        Pelanggan pelanggan = getPelangganLogin(session);
        if (pelanggan == null) { session.invalidate(); return "redirect:/login"; }

        List<Pesanan> pesananSaya = pesananRepo.findByPelanggan_IdPelangganOrderByIdPesananDesc(pelanggan.getIdPelanggan());
        long sedangBerjalan = pesananSaya.stream().filter(p -> !"Selesai".equalsIgnoreCase(p.getStatus())).count();
        long selesai = pesananSaya.stream().filter(p -> "Selesai".equalsIgnoreCase(p.getStatus())).count();
        double totalTagihanBelumBayar = pesananSaya.stream()
                .filter(p -> p.getPembayaran() != null && !"Lunas".equalsIgnoreCase(p.getPembayaran().getStatusBayar()))
                .mapToDouble(Pesanan::getTotalBiaya).sum();

        model.addAttribute("userNama", session.getAttribute("userNama"));
        model.addAttribute("pelanggan", pelanggan);
        model.addAttribute("totalPesanan", pesananSaya.size());
        model.addAttribute("sedangBerjalan", sedangBerjalan);
        model.addAttribute("selesai", selesai);
        model.addAttribute("totalTagihanBelumBayar", totalTagihanBelumBayar);
        Map<String, Double> hargaMap = daftarHargaRepo.findAll().stream().collect(Collectors.toMap(DaftarHarga::getNamaProduk, DaftarHarga::getHarga, (a, b) -> b));
        model.addAttribute("hargaMap", hargaMap);
        model.addAttribute("pesananTerbaru", pesananSaya.stream().limit(5).collect(Collectors.toList()));
        return "pelanggan/dashboard";
    }

    @GetMapping("/pelanggan/pesan")
    public String pelangganFormDanDaftarPesanan(
            @RequestParam(required = false, defaultValue = "") String q,
            @RequestParam(required = false, defaultValue = "") String status,
            @RequestParam(required = false, defaultValue = "") String kategori,
            HttpSession session, Model model) {
        if (!isPelanggan(session)) return redirectByRole(session);
        Pelanggan pelanggan = getPelangganLogin(session);
        if (pelanggan == null) { session.invalidate(); return "redirect:/login"; }

        List<Pesanan> daftarPesanan = pesananRepo.findByPelanggan_IdPelangganOrderByIdPesananDesc(pelanggan.getIdPelanggan());
        if (q != null && !q.isBlank()) {
            String kw = q.trim().toLowerCase();
            daftarPesanan = daftarPesanan.stream()
                    .filter(p -> (p.getLayanan() != null && p.getLayanan().getNamaLayanan().toLowerCase().contains(kw))
                            || (p.getCatatan() != null && p.getCatatan().toLowerCase().contains(kw))
                            || String.valueOf(p.getIdPesanan()).contains(kw))
                    .collect(Collectors.toList());
        }
        if (status != null && !status.isBlank()) {
            daftarPesanan = daftarPesanan.stream().filter(p -> status.equalsIgnoreCase(p.getStatus())).collect(Collectors.toList());
        }
        if (kategori != null && !kategori.isBlank()) {
            daftarPesanan = daftarPesanan.stream().filter(p -> p.getLayanan() != null && kategori.equalsIgnoreCase(p.getLayanan().getKategoriLayanan())).collect(Collectors.toList());
        }

        model.addAttribute("userNama", session.getAttribute("userNama"));
        model.addAttribute("pelanggan", pelanggan);
        model.addAttribute("daftarPesanan", daftarPesanan);
        model.addAttribute("keyword", q != null ? q : "");
        model.addAttribute("filterStatus", status != null ? status : "");
        model.addAttribute("filterKategori", kategori != null ? kategori : "");
        return "pelanggan/pesan";
    }

    @GetMapping("/pelanggan/pesanan")
    public String redirectPelangganPesanan(HttpSession session) {
        return isPelanggan(session) ? "redirect:/pelanggan/pesan#daftar-pesanan" : redirectByRole(session);
    }

    @PostMapping("/pelanggan/pesanan/simpan")
    @Transactional
    public String pelangganSimpanPesanan(
            @RequestParam String jenisLayanan, @RequestParam String namaLayanan,
            @RequestParam(required = false, defaultValue = "") String deskripsi, @RequestParam(required = false, defaultValue = "") String warna,
            @RequestParam(defaultValue = "1") int jumlah, @RequestParam(defaultValue = "0") double hargaPerLembar,
            @RequestParam(required = false, defaultValue = "Art Paper 150gr") String jenisKertas,
            @RequestParam(required = false, defaultValue = "A4") String ukuran,
            @RequestParam(defaultValue = "0") double hargaDesain, @RequestParam(defaultValue = "2") int jumlahRevisi,
            @RequestParam(required = false, defaultValue = "PNG, PDF") String formatFile,
            @RequestParam(defaultValue = "Transfer Bank") String metodeBayar,
            @RequestParam(required = false, defaultValue = "") String catatan,
            HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isPelanggan(session)) return redirectByRole(session);
        Pelanggan pelanggan = getPelangganLogin(session);
        if (pelanggan == null) { session.invalidate(); return "redirect:/login"; }

        String deskripsiLengkap = (warna != null && !warna.isBlank()) ? (deskripsi.trim().isEmpty() ? "Warna: " + warna.trim() : deskripsi.trim() + " | Warna: " + warna.trim()) : deskripsi.trim();
        Layanan layanan = "Desain".equalsIgnoreCase(jenisLayanan)
                ? new Desain(namaLayanan.trim(), deskripsiLengkap, getHargaResmi(namaLayanan.trim(), hargaDesain), jumlahRevisi, formatFile.trim())
                : new Cetak(namaLayanan.trim(), deskripsiLengkap, jumlah, getHargaResmi(namaLayanan.trim(), hargaPerLembar), jenisKertas.trim(), ukuran.trim());
        layanan = layananRepo.save(layanan);

        Pesanan pesanan = pesananRepo.save(new Pesanan(pelanggan, layanan, null, 0, catatan.trim()));
        pembayaranRepo.save(new Pembayaran(pesanan, metodeBayar, pesanan.getTotalBiaya()));

        redirectAttributes.addFlashAttribute("sukses", "Pesanan #" + pesanan.getIdPesanan() + " berhasil dibuat! Silakan lakukan pembayaran dan tunggu verifikasi Admin.");
        return "redirect:/pelanggan/pesan#daftar-pesanan";
    }

    @PostMapping("/pelanggan/api/pesanan/simpan-sekaligus")
    @Transactional
    @ResponseBody
    public ResponseEntity<?> pelangganSimpanSekaligus(@RequestBody List<Map<String, Object>> items, HttpSession session) {
        if (!isPelanggan(session)) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Harus login sebagai Pelanggan"));
        Pelanggan pelanggan = getPelangganLogin(session);
        if (pelanggan == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Profil pelanggan tidak ditemukan"));
        if (items == null || items.isEmpty()) return ResponseEntity.badRequest().body(Map.of("error", "Daftar pesanan masih kosong."));

        int savedCount = 0;
        for (Map<String, Object> item : items) {
            String namaLayanan = asString(item.get("namaLayanan"), "");
            if (namaLayanan.isEmpty()) continue;
            String jenis = asString(item.get("jenisLayanan"), "Cetak");
            String rawDesk = asString(item.get("deskripsi"), ""); String warnaItem = asString(item.get("warna"), ""); String deskripsi = !warnaItem.isEmpty() ? (rawDesk.isEmpty() ? "Warna: " + warnaItem : rawDesk + " | Warna: " + warnaItem) : rawDesk;
            Layanan layanan = "Desain".equalsIgnoreCase(jenis)
                    ? new Desain(namaLayanan, deskripsi, getHargaResmi(namaLayanan, asDouble(item.get("hargaDesain"), 150000)), asInt(item.get("jumlahRevisi"), 2), asString(item.get("formatFile"), "AI, PNG, PDF"))
                    : new Cetak(namaLayanan, deskripsi, Math.max(1, asInt(item.get("jumlah"), 1)), getHargaResmi(namaLayanan, asDouble(item.get("hargaPerLembar"), 1000)), asString(item.get("jenisKertas"), "Art Paper 150gr"), asString(item.get("ukuran"), "A4"));
            layanan = layananRepo.save(layanan);

            Pesanan pesanan = pesananRepo.save(new Pesanan(pelanggan, layanan, null, 0, asString(item.get("catatan"), "")));
            pembayaranRepo.save(new Pembayaran(pesanan, asString(item.get("metodeBayar"), "Transfer Bank"), pesanan.getTotalBiaya()));
            savedCount++;
        }
        return ResponseEntity.ok(Map.of("success", true, "count", savedCount));
    }

    // =========================================================================
    // FITUR PROFIL MASING-MASING (ADMIN & PELANGGAN)
    // =========================================================================
    @GetMapping("/admin/profil")
    public String adminProfil(HttpSession session, Model model) {
        if (!isAdmin(session)) return redirectByRole(session);
        Integer userId = (Integer) session.getAttribute("userId");
        User admin = (userId != null) ? userRepo.findById(userId).orElse(null) : null;
        if (admin == null) { session.invalidate(); return "redirect:/login"; }

        model.addAttribute("userNama", admin.getNamaLengkap());
        model.addAttribute("admin", admin);
        return "admin/profil";
    }

    @PostMapping("/admin/profil/simpan")
    @Transactional
    public String adminSimpanProfil(
            @RequestParam String namaLengkap,
            @RequestParam String username,
            @RequestParam(required = false, defaultValue = "") String passwordLama,
            @RequestParam(required = false, defaultValue = "") String passwordBaru,
            @RequestParam(required = false, defaultValue = "") String konfirmasiPassword,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) return redirectByRole(session);
        Integer userId = (Integer) session.getAttribute("userId");
        User admin = (userId != null) ? userRepo.findById(userId).orElse(null) : null;
        if (admin == null) { session.invalidate(); return "redirect:/login"; }

        String cleanNama = namaLengkap.trim();
        String cleanUser = username.trim();
        if (cleanNama.isEmpty() || cleanUser.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Nama lengkap dan username tidak boleh kosong.");
            return "redirect:/admin/profil";
        }
        if (!cleanUser.equals(admin.getUsername()) && userRepo.existsByUsername(cleanUser)) {
            redirectAttributes.addFlashAttribute("error", "Username '" + cleanUser + "' sudah dipakai akun lain.");
            return "redirect:/admin/profil";
        }

        if (!passwordBaru.isEmpty()) {
            if (!admin.getPassword().equals(passwordLama)) {
                redirectAttributes.addFlashAttribute("error", "Password lama tidak sesuai.");
                return "redirect:/admin/profil";
            }
            if (!passwordBaru.equals(konfirmasiPassword)) {
                redirectAttributes.addFlashAttribute("error", "Konfirmasi password baru tidak cocok.");
                return "redirect:/admin/profil";
            }
            admin.setPassword(passwordBaru);
        }

        admin.setNamaLengkap(cleanNama);
        admin.setUsername(cleanUser);
        userRepo.save(admin);
        session.setAttribute("userNama", admin.getNamaLengkap());

        redirectAttributes.addFlashAttribute("sukses", "Profil Admin berhasil diperbarui!");
        return "redirect:/admin/profil";
    }

    @GetMapping("/pelanggan/profil")
    public String pelangganProfil(HttpSession session, Model model) {
        if (!isPelanggan(session)) return redirectByRole(session);
        Integer userId = (Integer) session.getAttribute("userId");
        User user = (userId != null) ? userRepo.findById(userId).orElse(null) : null;
        Pelanggan pelanggan = getPelangganLogin(session);
        if (user == null || pelanggan == null) { session.invalidate(); return "redirect:/login"; }

        model.addAttribute("userNama", user.getNamaLengkap());
        model.addAttribute("user", user);
        model.addAttribute("pelanggan", pelanggan);
        return "pelanggan/profil";
    }

    @PostMapping("/pelanggan/profil/simpan")
    @Transactional
    public String pelangganSimpanProfil(
            @RequestParam String namaLengkap,
            @RequestParam String username,
            @RequestParam String noHp,
            @RequestParam(required = false, defaultValue = "") String alamat,
            @RequestParam(required = false, defaultValue = "") String passwordLama,
            @RequestParam(required = false, defaultValue = "") String passwordBaru,
            @RequestParam(required = false, defaultValue = "") String konfirmasiPassword,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isPelanggan(session)) return redirectByRole(session);
        Integer userId = (Integer) session.getAttribute("userId");
        User user = (userId != null) ? userRepo.findById(userId).orElse(null) : null;
        Pelanggan pelanggan = getPelangganLogin(session);
        if (user == null || pelanggan == null) { session.invalidate(); return "redirect:/login"; }

        String cleanNama = namaLengkap.trim();
        String cleanUser = username.trim();
        String cleanHp = noHp.trim();
        String cleanAlamat = alamat.trim();
        if (cleanNama.isEmpty() || cleanUser.isEmpty() || cleanHp.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Nama lengkap, username, dan No. HP wajib diisi.");
            return "redirect:/pelanggan/profil";
        }
        if (!cleanUser.equals(user.getUsername()) && userRepo.existsByUsername(cleanUser)) {
            redirectAttributes.addFlashAttribute("error", "Username '" + cleanUser + "' sudah dipakai akun lain.");
            return "redirect:/pelanggan/profil";
        }

        if (!passwordBaru.isEmpty()) {
            if (!user.getPassword().equals(passwordLama)) {
                redirectAttributes.addFlashAttribute("error", "Password lama tidak sesuai.");
                return "redirect:/pelanggan/profil";
            }
            if (!passwordBaru.equals(konfirmasiPassword)) {
                redirectAttributes.addFlashAttribute("error", "Konfirmasi password baru tidak cocok.");
                return "redirect:/pelanggan/profil";
            }
            user.setPassword(passwordBaru);
        }

        user.setNamaLengkap(cleanNama);
        user.setUsername(cleanUser);
        userRepo.save(user);

        pelanggan.setNama(cleanNama);
        pelanggan.setNoHp(cleanHp);
        pelanggan.setAlamat(cleanAlamat);
        pelangganRepo.save(pelanggan);

        session.setAttribute("userNama", user.getNamaLengkap());
        redirectAttributes.addFlashAttribute("sukses", "Profil Anda berhasil diperbarui!");
        return "redirect:/pelanggan/profil";
    }

    // =========================================================================
    // KELOLA DAFTAR HARGA (ADMIN) & API HARGA LIVE (ADMIN & PELANGGAN)
    // =========================================================================
    @GetMapping("/admin/harga")
    public String adminDaftarHarga(HttpSession session, Model model) {
        if (!isAdmin(session)) return redirectByRole(session);
        List<DaftarHarga> hargaCetak = daftarHargaRepo.findByKategoriOrderByIdHargaAsc("Cetak");
        List<DaftarHarga> hargaDesain = daftarHargaRepo.findByKategoriOrderByIdHargaAsc("Desain");

        model.addAttribute("userNama", session.getAttribute("userNama"));
        model.addAttribute("hargaCetak", hargaCetak);
        model.addAttribute("hargaDesain", hargaDesain);
        return "admin/harga";
    }

    @PostMapping("/admin/harga/simpan")
    @Transactional
    public String adminTambahHarga(
            @RequestParam String kategori,
            @RequestParam String namaProduk,
            @RequestParam double harga,
            @RequestParam(required = false, defaultValue = "lembar") String satuan,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) return redirectByRole(session);
        String cleanNama = namaProduk.trim();
        String cleanKat = "Desain".equalsIgnoreCase(kategori) ? "Desain" : "Cetak";
        if (cleanNama.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Nama produk tidak boleh kosong.");
            return "redirect:/admin/harga";
        }
        Optional<DaftarHarga> existing = daftarHargaRepo.findByNamaProduk(cleanNama);
        if (existing.isPresent()) {
            DaftarHarga dh = existing.get();
            dh.setKategori(cleanKat);
            dh.setHarga(Math.max(0.0, harga));
            dh.setSatuan(satuan.trim().isEmpty() ? ("Desain".equals(cleanKat) ? "paket" : "lembar") : satuan.trim());
            daftarHargaRepo.save(dh);
            redirectAttributes.addFlashAttribute("sukses", "Harga produk '" + cleanNama + "' berhasil diperbarui!");
        } else {
            daftarHargaRepo.save(new DaftarHarga(cleanKat, cleanNama, Math.max(0.0, harga), satuan.trim()));
            redirectAttributes.addFlashAttribute("sukses", "Produk baru '" + cleanNama + "' berhasil ditambahkan ke daftar harga!");
        }
        return "redirect:/admin/harga";
    }

    @PostMapping("/admin/harga/update/{id}")
    @Transactional
    public String adminUpdateHarga(
            @PathVariable int id,
            @RequestParam double harga,
            @RequestParam(required = false, defaultValue = "") String satuan,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) return redirectByRole(session);
        daftarHargaRepo.findById(id).ifPresent(dh -> {
            dh.setHarga(Math.max(0.0, harga));
            if (satuan != null && !satuan.isBlank()) dh.setSatuan(satuan.trim());
            daftarHargaRepo.save(dh);
            redirectAttributes.addFlashAttribute("sukses", "Harga '" + dh.getNamaProduk() + "' berhasil diperbarui menjadi Rp " + String.format("%,.0f", dh.getHarga()).replace(',', '.') + ".");
        });
        return "redirect:/admin/harga";
    }

    @GetMapping("/admin/harga/hapus/{id}")
    @Transactional
    public String adminHapusHarga(@PathVariable int id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) return redirectByRole(session);
        daftarHargaRepo.findById(id).ifPresent(dh -> {
            daftarHargaRepo.delete(dh);
            redirectAttributes.addFlashAttribute("sukses", "Produk '" + dh.getNamaProduk() + "' berhasil dihapus dari daftar harga.");
        });
        return "redirect:/admin/harga";
    }

    @GetMapping("/api/harga")
    @ResponseBody
    public ResponseEntity<?> getDaftarHargaJson(HttpSession session) {
        if (!isLoggedIn(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Harus login terlebih dahulu"));
        }
        List<Map<String, Object>> list = daftarHargaRepo.findAllByOrderByKategoriAscIdHargaAsc().stream().map(dh -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", dh.getIdHarga());
            m.put("kategori", dh.getKategori());
            m.put("namaProduk", dh.getNamaProduk());
            m.put("harga", dh.getHarga());
            m.put("satuan", dh.getSatuan());
            return m;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }
}