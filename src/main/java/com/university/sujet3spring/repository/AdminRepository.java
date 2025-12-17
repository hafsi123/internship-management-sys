package com.university.sujet3spring.repository;

import com.university.sujet3spring.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepository extends JpaRepository<Admin, Long> {
}
