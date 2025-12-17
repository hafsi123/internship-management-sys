package com.university.sujet3spring.controller;

import com.university.sujet3spring.model.Project;
import com.university.sujet3spring.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import java.security.Principal;

@Controller
public class StudentController {

    private final ProjectService projectService;

    private final com.university.sujet3spring.service.UserService userService;

    public StudentController(ProjectService projectService, com.university.sujet3spring.service.UserService userService) {
        this.projectService = projectService;
        this.userService = userService;
    }

    @GetMapping("/student/profile")
    public String profile(Model model, Principal principal) {
        model.addAttribute("profile", userService.getUserProfile(principal.getName()));
        return "student/profile";
    }

    @PostMapping("/student/profile")
    public String updateProfile(@org.springframework.web.bind.annotation.ModelAttribute com.university.sujet3spring.dto.UserProfileDto profile, Principal principal) {
        userService.updateUserProfile(principal.getName(), profile);
        return "redirect:/student/profile?success";
    }

    @GetMapping("/student/dashboard")
    public String dashboard(Model model, Principal principal) {
        Project project = projectService.getProjectByStudentEmail(principal.getName());
        model.addAttribute("project", project);
        return "student/dashboard";
    }
    
    @GetMapping("/student/notifications")
    public String notifications() {
        return "student/notifications";
    }

    @GetMapping("/student/project-view")
    public String viewProject(Model model, Principal principal) {
        Project project = projectService.getProjectByStudentEmail(principal.getName());
        model.addAttribute("project", project);
        return "student/project-view";
    }

    @GetMapping("/student/upload-deliverable")
    public String uploadDeliverableForm(Model model, Principal principal) {
        Project project = projectService.getProjectByStudentEmail(principal.getName());
        if (project == null) {
            return "redirect:/student/dashboard";
        }
        model.addAttribute("project", project);
        model.addAttribute("types", com.university.sujet3spring.model.DeliverableType.values());
        return "student/upload-deliverable";
    }

    @PostMapping("/student/deliverable/upload")
    public String uploadDeliverable(@RequestParam("file") MultipartFile file,
                                    @RequestParam("type") com.university.sujet3spring.model.DeliverableType type,
                                    @RequestParam(value = "description", required = false) String description,
                                    Principal principal) {
        Project project = projectService.getProjectByStudentEmail(principal.getName());
        if (project != null && !file.isEmpty()) {
            projectService.uploadDeliverable(project.getId(), file, type, description);
        }
        return "redirect:/student/dashboard";
    }

    @GetMapping("/student/projects/submit")
    public String submitProjectForm(Model model, Principal principal) {
        Project project = projectService.getProjectByStudentEmail(principal.getName());
        
        // If project exists and is submitted, allow edit
        if (project != null && project.getStatus() == com.university.sujet3spring.model.ProjectStatus.SUBMITTED) {
            com.university.sujet3spring.dto.ProjectSubmissionDto dto = new com.university.sujet3spring.dto.ProjectSubmissionDto();
            dto.setTitle(project.getTitle());
            dto.setDescription(project.getDescription());
            dto.setTechnologies(project.getTechnologies());
            dto.setCompanyName(project.getCompany().getName());
            dto.setCompanyAddress(project.getCompany().getAddress());
            dto.setCompanyEmail(project.getCompany().getContactEmail());
            
            model.addAttribute("projectDto", dto);
            model.addAttribute("isEdit", true);
            model.addAttribute("projectId", project.getId());
            return "student/submit-project";
        }
        
        // If project exists and validated/other, show view only (redirect to view)
        if (project != null) {
            return "redirect:/student/project-view";
        }

        model.addAttribute("projectDto", new com.university.sujet3spring.dto.ProjectSubmissionDto());
        model.addAttribute("isEdit", false);
        return "student/submit-project";
    }

    @PostMapping("/student/projects/submit")
    public String submitProject(@org.springframework.web.bind.annotation.ModelAttribute com.university.sujet3spring.dto.ProjectSubmissionDto dto, 
                                @RequestParam(required = false) Long projectId,
                                Principal principal) {
        if (projectId != null) {
            projectService.updateProject(projectId, dto);
        } else {
            projectService.submitProject(dto, principal.getName());
        }
        return "redirect:/student/dashboard";
    }
}
