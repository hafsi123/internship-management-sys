package com.university.sujet3spring.service;

import com.university.sujet3spring.dto.DefenseDto;
import com.university.sujet3spring.model.Defense;
import com.university.sujet3spring.model.Project;
import com.university.sujet3spring.repository.DefenseRepository;
import com.university.sujet3spring.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DefenseService {

    private final DefenseRepository defenseRepository;
    private final ProjectRepository projectRepository;

    public DefenseService(DefenseRepository defenseRepository, ProjectRepository projectRepository) {
        this.defenseRepository = defenseRepository;
        this.projectRepository = projectRepository;
    }

    @Transactional
    public void scheduleDefense(DefenseDto defenseDto) {
        Project project = projectRepository.findById(defenseDto.getProjectId()).orElseThrow();
        Defense defense = new Defense();
        defense.setProject(project);
        defense.setDefenseDate(defenseDto.getDefenseDate());
        defense.setLocation(defenseDto.getLocation());
        defenseRepository.save(defense);

        project.setStatus(com.university.sujet3spring.model.ProjectStatus.DEFENSE_SCHEDULED);
        projectRepository.save(project);
    }
}
