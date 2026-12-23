package com.percetakan.webpercetakan.repository;

import com.percetakan.webpercetakan.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    long countByRole(String role);
}