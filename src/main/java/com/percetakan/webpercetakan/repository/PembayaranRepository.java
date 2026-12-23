package com.percetakan.webpercetakan.repository;

import com.percetakan.webpercetakan.model.Pembayaran;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PembayaranRepository extends JpaRepository<Pembayaran, Integer> {
    List<Pembayaran> findAllByOrderByIdPembayaranDesc();
    Optional<Pembayaran> findByPesanan_IdPesanan(int idPesanan);
}