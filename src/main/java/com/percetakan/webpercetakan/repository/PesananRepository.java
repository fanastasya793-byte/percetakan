package com.percetakan.webpercetakan.repository;

import com.percetakan.webpercetakan.model.Pesanan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PesananRepository extends JpaRepository<Pesanan, Integer> {

    List<Pesanan> findAllByOrderByIdPesananDesc();

    List<Pesanan> findByPelanggan_IdPelangganOrderByIdPesananDesc(int idPelanggan);

    @Query("SELECT p FROM Pesanan p " +
           "WHERE LOWER(p.pelanggan.nama) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(p.layanan.namaLayanan) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(p.layanan.kategori) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(p.status) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "ORDER BY p.idPesanan DESC")
    List<Pesanan> searchPesanan(@Param("keyword") String keyword);
}