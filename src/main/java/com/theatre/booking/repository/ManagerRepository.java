package com.theatre.booking.repository;

import com.theatre.booking.entity.Manager;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ManagerRepository extends JpaRepository<Manager, Integer> {
    Optional<Manager> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
}
