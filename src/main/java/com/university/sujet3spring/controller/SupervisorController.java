package com.university.sujet3spring.controller;

import com.university.sujet3spring.model.Project;
import com.university.sujet3spring.service.CommunicationService;
import com.university.sujet3spring.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.security.Principal;
import java.util.List;

@Controller
public class SupervisorController {

    private final ProjectService projectService;
    private final CommunicationService communicationService;

    public SupervisorController(ProjectService projectService, CommunicationService communicationService) {
        this.projectService = projectService;
        this.communicationService = communicationService;
    }

    @GetMapping("/supervisor/dashboard")
    public String dashboard(Model model, Principal principal) {
        List<Project> projects = projectService.getProjectsBySupervisor(principal.getName());
        model.addAttribute("projects", projects);
        model.addAttribute("lateCount", projectService.countLateProjectsBySupervisor(principal.getName()));
        return "supervisor/dashboard";
    }

    @GetMapping("/supervisor/projects")
    public String projectsList(Model model, Principal principal) {
        List<Project> projects = projectService.getProjectsBySupervisor(principal.getName());
        model.addAttribute("projects", projects);
        return "supervisor/projects-list";
    }

    @GetMapping("/supervisor/projects/{id}")
    public String projectDetails(@PathVariable Long id, Model model) {
        Project project = projectService.getProjectById(id);
        model.addAttribute("project", project);
        return "supervisor/project-details";
    }

    @GetMapping("/supervisor/students")
    public String studentsList(Model model, Principal principal) {
        List<Project> projects = projectService.getProjectsBySupervisor(principal.getName());
        // In this simple model, we just list students from the projects
        model.addAttribute("projects", projects);
        return "supervisor/students-list";
    }

    @PostMapping("/supervisor/projects/{id}/approve")
    public String approveProject(@PathVariable Long id) {
        projectService.approveProject(id);
        return "redirect:/supervisor/projects/" + id;
    }

    @PostMapping("/supervisor/projects/{id}/reject")
    public String rejectProject(@PathVariable Long id) {
        projectService.rejectProject(id);
        return "redirect:/supervisor/projects/" + id;
    }

    @PostMapping("/supervisor/projects/{id}/grade")
    public String gradeProject(@PathVariable Long id, 
                               @RequestParam("grade") Double grade,
                               @RequestParam(value = "feedback", required = false) String feedback,
                               Principal principal) {
        projectService.gradeProject(id, grade, feedback);
        
        // Send notification message to student
        Project project = projectService.getProjectById(id);
        if (project != null && project.getStudent() != null) {
            String subject = "Project Evaluation Completed";
            String content = String.format("Dear %s,\n\nYour project '%s' has been evaluated.\n\nGrade: %.2f/20\nFeedback: %s\n\nBest regards,\n%s",
                project.getStudent().getFirstName(),
                project.getTitle(),
                grade,
                feedback != null ? feedback : "No specific feedback provided.",
                principal.getName());
                
            try {
                communicationService.sendMessage(principal.getName(), project.getStudent().getEmail(), subject, content, null);
            } catch (Exception e) {
                // Log error but don't fail the grading
                System.err.println("Failed to send notification: " + e.getMessage());
            }
        }
        
        return "redirect:/supervisor/projects/" + id;
    }

    @PostMapping("/supervisor/projects/{id}/deadline")
    public String setDeadline(@PathVariable Long id, @RequestParam("deadline") java.time.LocalDateTime deadline) {
        projectService.updateDeadline(id, deadline);
        return "redirect:/supervisor/projects/" + id;
    }

    @PostMapping("/supervisor/projects/{id}/start")
    public String startProject(@PathVariable Long id) {
        projectService.startProject(id);
        return "redirect:/supervisor/projects/" + id;
    }

    @PostMapping("/supervisor/projects/{id}/defended")
    public String markDefended(@PathVariable Long id) {
        projectService.markAsDefended(id);
        return "redirect:/supervisor/projects/" + id;
    }
}
