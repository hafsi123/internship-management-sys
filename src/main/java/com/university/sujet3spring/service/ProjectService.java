package com.university.sujet3spring.service;

import com.university.sujet3spring.dto.ProjectSubmissionDto;
import com.university.sujet3spring.model.*;
import com.university.sujet3spring.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final CompanyRepository companyRepository;
    private final StudentRepository studentRepository;
    private final SupervisorRepository supervisorRepository;
    private final FileStorageService fileStorageService;

    public ProjectService(ProjectRepository projectRepository, 
                          CompanyRepository companyRepository,
                          StudentRepository studentRepository,
                          SupervisorRepository supervisorRepository,
                          FileStorageService fileStorageService) {
        this.projectRepository = projectRepository;
        this.companyRepository = companyRepository;
        this.studentRepository = studentRepository;
        this.supervisorRepository = supervisorRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public void submitProject(ProjectSubmissionDto dto, String studentEmail) {
        Student student = studentRepository.findByEmail(studentEmail);
        
        // Create Company
        Company company = new Company();
        company.setName(dto.getCompanyName());
        company.setAddress(dto.getCompanyAddress());
        company.setContactEmail(dto.getCompanyEmail());
        companyRepository.save(company);

        // Create Project
        Project project = new Project();
        project.setTitle(dto.getTitle());
        project.setDescription(dto.getDescription());
        project.setTechnologies(dto.getTechnologies());
        project.setStatus(ProjectStatus.SUBMITTED);
        project.setStudent(student);
        project.setCompany(company);

        // Handle File Upload
        if (dto.getFile() != null && !dto.getFile().isEmpty()) {
            String fileName = fileStorageService.storeFile(dto.getFile());
            Deliverable fiche = new Deliverable();
            fiche.setFileName(dto.getFile().getOriginalFilename());
            fiche.setPath(fileName);
            fiche.setUploadDate(LocalDateTime.now());
            fiche.setProject(project);
            project.getDeliverables().add(fiche);
        }

        projectRepository.save(project);
    }

    @Transactional
    public void updateProject(Long projectId, ProjectSubmissionDto dto) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        if (project.getStatus() != ProjectStatus.SUBMITTED) {
            throw new RuntimeException("Cannot modify project after validation");
        }
        
        project.setTitle(dto.getTitle());
        project.setDescription(dto.getDescription());
        project.setTechnologies(dto.getTechnologies());
        
        // Update company
        Company company = project.getCompany();
        company.setName(dto.getCompanyName());
        company.setAddress(dto.getCompanyAddress());
        company.setContactEmail(dto.getCompanyEmail());
        companyRepository.save(company);
        
        // Handle new file if provided
        if (dto.getFile() != null && !dto.getFile().isEmpty()) {
            String fileName = fileStorageService.storeFile(dto.getFile());
            Deliverable fiche = new Deliverable();
            fiche.setFileName(dto.getFile().getOriginalFilename());
            fiche.setPath(fileName);
            fiche.setUploadDate(LocalDateTime.now());
            fiche.setProject(project);
            project.getDeliverables().add(fiche);
        }
        
        projectRepository.save(project);
    }

    public Page<Project> searchProjects(String keyword, ProjectStatus status, Long companyId, Long supervisorId, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        return projectRepository.findAll((Specification<Project>) (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            if (keyword != null && !keyword.isEmpty()) {
                String likePattern = "%" + keyword.toLowerCase() + "%";
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("title")), likePattern),
                    cb.like(cb.lower(root.get("technologies")), likePattern)
                ));
            }

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            
            if (companyId != null) {
                predicates.add(cb.equal(root.get("company").get("id"), companyId));
            }
            
            if (supervisorId != null) {
                predicates.add(cb.equal(root.get("supervisor").get("id"), supervisorId));
            }
            
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("deadline"), startDate));
            }
            
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("deadline"), endDate));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        }, pageable);
    }
    
    public List<Project> getProjectsReadyForDefense() {
        return projectRepository.findByStatus(ProjectStatus.IN_PROGRESS);
    }
    
    public Project getProjectById(Long id) {
        return projectRepository.findById(id).orElse(null);
    }
    
    public Project getProjectByStudentEmail(String email) {
        Student student = studentRepository.findByEmail(email);
        if (student == null) {
            return null;
        }
        // Assuming 1 active project per student for simplicity
        List<Project> projects = projectRepository.findByStudentId(student.getId());
        return projects.isEmpty() ? null : projects.get(0);
    }
    
    public List<Project> getProjectsBySupervisor(String email) {
        Supervisor supervisor = supervisorRepository.findByEmail(email);
        if (supervisor == null) {
            return new ArrayList<>();
        }
        return supervisor.getAssignedProjects();
    }
    
    @Transactional
    public void assignProjectById(Long projectId, Long supervisorId) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        Supervisor supervisor = supervisorRepository.findById(supervisorId).orElseThrow();
        
        project.setSupervisor(supervisor);
        projectRepository.save(project);
    }

    @Transactional
    public void assignProject(Long projectId, String supervisorEmail) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        Supervisor supervisor = supervisorRepository.findByEmail(supervisorEmail);
        
        if (supervisor != null) {
            project.setSupervisor(supervisor);
            projectRepository.save(project);
        }
    }

    @Transactional
    public void validateProject(Long projectId) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        project.setStatus(ProjectStatus.VALIDATED);
        projectRepository.save(project);
    }

    @Transactional
    public void approveProject(Long projectId) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        project.setStatus(ProjectStatus.VALIDATED);
        projectRepository.save(project);
    }

    @Transactional
    public void rejectProject(Long projectId) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        project.setStatus(ProjectStatus.REJECTED);
        projectRepository.save(project);
    }

    @Transactional
    public void uploadDeliverable(Long projectId, MultipartFile file, DeliverableType type, String description) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        
        String fileName = fileStorageService.storeFile(file);
        
        Deliverable deliverable = new Deliverable();
        deliverable.setFileName(file.getOriginalFilename());
        deliverable.setPath(fileName);
        deliverable.setType(type);
        deliverable.setDescription(description);
        deliverable.setUploadDate(LocalDateTime.now());
        deliverable.setProject(project);
        
        project.getDeliverables().add(deliverable);
        projectRepository.save(project);
    }

    @Transactional
    public void startProject(Long projectId) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        if (project.getStatus() == ProjectStatus.VALIDATED) {
            project.setStatus(ProjectStatus.IN_PROGRESS);
            projectRepository.save(project);
        }
    }

    @Transactional
    public void markAsDefended(Long projectId) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        if (project.getStatus() == ProjectStatus.DEFENSE_SCHEDULED) {
            project.setStatus(ProjectStatus.DEFENDED);
            projectRepository.save(project);
        }
    }

    @Transactional
    public void completeProject(Long projectId, Double grade, String feedback) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        project.setGrade(grade);
        project.setFeedback(feedback);
        project.setStatus(ProjectStatus.COMPLETED);
        projectRepository.save(project);
    }

    @Transactional
    public void gradeProject(Long projectId, Double grade, String feedback) {
        // Kept for backward compatibility, but delegates to completeProject if status allows
        completeProject(projectId, grade, feedback);
    }

    @Transactional
    public void updateDeadline(Long projectId, LocalDateTime deadline) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        project.setDeadline(deadline);
        projectRepository.save(project);
    }

    public long countByStatus(ProjectStatus status) {
        return projectRepository.countByStatus(status);
    }

    public long countLateProjects() {
        return projectRepository.countByDeadlineBeforeAndStatusNotIn(
            LocalDateTime.now(), 
            List.of(ProjectStatus.DEFENDED, ProjectStatus.COMPLETED, ProjectStatus.REJECTED)
        );
    }

    public long countLateProjectsBySupervisor(String email) {
        return projectRepository.countBySupervisorEmailAndDeadlineBeforeAndStatusNotIn(
            email,
            LocalDateTime.now(), 
            List.of(ProjectStatus.DEFENDED, ProjectStatus.COMPLETED, ProjectStatus.REJECTED)
        );
    }
}