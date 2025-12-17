package com.university.sujet3spring.repository;

import com.university.sujet3spring.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository extends JpaRepository<Company, Long> {
}