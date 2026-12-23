package com.percetakan.webpercetakan.repository;

import com.percetakan.webpercetakan.model.Pelanggan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PelangganRepository extends JpaRepository<Pelanggan, Integer> {
    Optional<Pelanggan> findByUser_IdUser(int idUser);
    Optional<Pelanggan> findFirstByNoHp(String noHp);
    List<Pelanggan> findAllByOrderByIdPelangganDesc();
}