package com.university.sujet3spring.repository;

import com.university.sujet3spring.model.Supervisor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupervisorRepository extends JpaRepository<Supervisor, Long> {
    Supervisor findByEmail(String email);
}