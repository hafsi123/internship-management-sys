package com.university.sujet3spring.repository;

import com.university.sujet3spring.model.Project;
import com.university.sujet3spring.model.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.time.LocalDateTime;
import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long>, JpaSpecificationExecutor<Project> {
    List<Project> findBySupervisorId(Long supervisorId);
    List<Project> findByStudentId(Long studentId);
    List<Project> findByStatus(ProjectStatus status);
    List<Project> findByDeadlineBetween(LocalDateTime start, LocalDateTime end);
    long countByStatus(ProjectStatus status);
    long countByDeadlineBeforeAndStatusNotIn(LocalDateTime date, List<ProjectStatus> statuses);
    long countBySupervisorEmailAndDeadlineBeforeAndStatusNotIn(String email, LocalDateTime date, List<ProjectStatus> statuses);
}