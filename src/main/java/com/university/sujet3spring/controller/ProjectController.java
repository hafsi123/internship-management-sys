package com.university.sujet3spring.controller;

import com.university.sujet3spring.dto.ProjectSubmissionDto;
import com.university.sujet3spring.model.Project;
import com.university.sujet3spring.model.ProjectStatus;
import com.university.sujet3spring.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

@Controller
@RequestMapping("/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping("/submit")
    public String submitForm(Model model) {
        model.addAttribute("submissionDto", new ProjectSubmissionDto());
        return "projects/submit";
    }

    @PostMapping("/submit")
    public String submitProject(@Valid @ModelAttribute("submissionDto") ProjectSubmissionDto dto,
                                BindingResult result,
                                Principal principal) {
        if (result.hasErrors()) {
            return "projects/submit";
        }
        
        projectService.submitProject(dto, principal.getName());
        return "redirect:/student/dashboard";
    }

    @GetMapping("/search")
    public String search(@RequestParam(required = false) String keyword,
                         @RequestParam(required = false) ProjectStatus status,
                         @RequestParam(required = false) Long companyId,
                         @RequestParam(required = false) Long supervisorId,
                         @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) java.time.LocalDateTime startDate,
                         @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) java.time.LocalDateTime endDate,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "deadline") String sortBy,
                         @RequestParam(defaultValue = "desc") String direction,
                         Model model) {
        
        org.springframework.data.domain.Sort sort = direction.equalsIgnoreCase("asc") ? 
            org.springframework.data.domain.Sort.by(sortBy).ascending() : 
            org.springframework.data.domain.Sort.by(sortBy).descending();
            
        Page<Project> projects = projectService.searchProjects(keyword, status, companyId, supervisorId, startDate, endDate, PageRequest.of(page, 10, sort));
        
        model.addAttribute("projects", projects);
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        model.addAttribute("statuses", ProjectStatus.values());
        model.addAttribute("companyId", companyId);
        model.addAttribute("supervisorId", supervisorId);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("currentPage", page);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);
        
        return "projects/search";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        model.addAttribute("project", projectService.getProjectById(id));
        return "projects/details";
    }

    @PostMapping("/{id}/approve")
    public String approveProject(@PathVariable Long id) {
        projectService.approveProject(id);
        return "redirect:/projects/" + id;
    }

    @PostMapping("/{id}/reject")
    public String rejectProject(@PathVariable Long id) {
        projectService.rejectProject(id);
        return "redirect:/projects/" + id;
    }

    @GetMapping("/assign/{id}")
    public String assignProject(@PathVariable Long id, Principal principal) {
        projectService.assignProject(id, principal.getName());
        return "redirect:/supervisor/dashboard";
    }
}
