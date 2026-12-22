package com.percetakan.webpercetakan.repository;

import com.percetakan.webpercetakan.model.Pesanan;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PesananRepository extends JpaRepository<Pesanan, Integer> {}