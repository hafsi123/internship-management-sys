package com.university.sujet3spring.service;

import com.university.sujet3spring.model.Defense;
import com.university.sujet3spring.model.Project;
import com.university.sujet3spring.model.ProjectStatus;
import com.university.sujet3spring.model.Supervisor;
import com.university.sujet3spring.repository.DefenseRepository;
import com.university.sujet3spring.repository.ProjectRepository;
import com.university.sujet3spring.repository.SupervisorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    private final ProjectRepository projectRepository;
    private final DefenseRepository defenseRepository;
    private final SupervisorRepository supervisorRepository;

    public AdminService(ProjectRepository projectRepository, DefenseRepository defenseRepository, SupervisorRepository supervisorRepository) {
        this.projectRepository = projectRepository;
        this.defenseRepository = defenseRepository;
        this.supervisorRepository = supervisorRepository;
    }

    public Map<String, Long> getProjectStatusStats() {
        Map<String, Long> stats = new HashMap<>();
        for (ProjectStatus status : ProjectStatus.values()) {
            stats.put(status.name(), projectRepository.countByStatus(status));
        }
        return stats;
    }

    @Transactional
    public void scheduleDefense(Long projectId, LocalDateTime date, String location, List<Long> juryIds) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        
        Defense defense = new Defense();
        defense.setDate(date);
        defense.setLocation(location);
        defense.setProject(project);
        
        if (juryIds != null && !juryIds.isEmpty()) {
            List<Supervisor> juryMembers = supervisorRepository.findAllById(juryIds);
            defense.setJuryMembers(juryMembers);
        }
        
        defenseRepository.save(defense);
        
        project.setStatus(ProjectStatus.DEFENSE_SCHEDULED);
        projectRepository.save(project);
    }
}
