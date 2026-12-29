package com.percetakan.webpercetakan.repository;

import com.percetakan.webpercetakan.model.DaftarHarga;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DaftarHargaRepository extends JpaRepository<DaftarHarga, Integer> {
    List<DaftarHarga> findAllByOrderByKategoriAscIdHargaAsc();
    List<DaftarHarga> findByKategoriOrderByIdHargaAsc(String kategori);
    Optional<DaftarHarga> findByNamaProduk(String namaProduk);
    boolean existsByNamaProduk(String namaProduk);
}