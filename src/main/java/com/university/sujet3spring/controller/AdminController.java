package com.university.sujet3spring.controller;

import com.university.sujet3spring.dto.UserRegistrationDto;
import com.university.sujet3spring.model.Defense;
import com.university.sujet3spring.model.ProjectStatus;
import com.university.sujet3spring.model.Role;
import com.university.sujet3spring.repository.DefenseRepository;
import com.university.sujet3spring.repository.UserRepository;
import com.university.sujet3spring.service.ProjectService;
import com.university.sujet3spring.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.PageRequest;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final UserService userService;
    private final ProjectService projectService;
    private final DefenseRepository defenseRepository;
    private final com.university.sujet3spring.service.AdminService adminService;

    private final com.university.sujet3spring.repository.SupervisorRepository supervisorRepository;

    public AdminController(UserRepository userRepository, UserService userService, ProjectService projectService, DefenseRepository defenseRepository, com.university.sujet3spring.service.AdminService adminService, com.university.sujet3spring.repository.SupervisorRepository supervisorRepository) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.projectService = projectService;
        this.defenseRepository = defenseRepository;
        this.adminService = adminService;
        this.supervisorRepository = supervisorRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("activeProjects", projectService.countByStatus(ProjectStatus.VALIDATED));
        model.addAttribute("pendingValidations", projectService.countByStatus(ProjectStatus.SUBMITTED));
        model.addAttribute("scheduledDefenses", defenseRepository.count());
        
        model.addAttribute("projectStats", adminService.getProjectStatusStats());
        
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String listUsers(@RequestParam(required = false) String keyword,
                            @RequestParam(required = false) Role role,
                            Model model) {
        model.addAttribute("users", userRepository.searchUsers(keyword, role));
        model.addAttribute("roles", Role.values());
        model.addAttribute("keyword", keyword);
        model.addAttribute("role", role);
        return "admin/users-management";
    }

    @GetMapping("/users/create")
    public String createUserForm(Model model) {
        model.addAttribute("userDto", new UserRegistrationDto());
        model.addAttribute("roles", Role.values());
        return "admin/create-user";
    }

    @PostMapping("/users/create")
    public String createUser(@Valid @ModelAttribute("userDto") UserRegistrationDto dto, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("roles", Role.values());
            return "admin/create-user";
        }
        try {
            userService.createUser(dto);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("roles", Role.values());
            return "admin/create-user";
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/projects")
    public String listProjects(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) ProjectStatus status,
                               Model model) {
        model.addAttribute("projects", projectService.searchProjects(keyword, status, null, null, null, null, PageRequest.of(0, 100)).getContent());
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        model.addAttribute("statuses", ProjectStatus.values());
        return "admin/projects-management";
    }

    @GetMapping("/projects/{id}/assign")
    public String assignProjectForm(@PathVariable Long id, Model model) {
        model.addAttribute("project", projectService.getProjectById(id));
        model.addAttribute("supervisors", supervisorRepository.findAll());
        return "admin/assign-project";
    }

    @PostMapping("/projects/{id}/assign")
    public String assignProject(@PathVariable Long id, @RequestParam Long supervisorId) {
        projectService.assignProjectById(id, supervisorId);
        return "redirect:/admin/projects";
    }

    @GetMapping("/calendar")
    public String calendar(Model model) {
        model.addAttribute("defenses", defenseRepository.findAll());
        return "admin/calendar";
    }
    
    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "redirect:/admin/users";
    }
    
    @GetMapping("/schedule-defense")
    public String scheduleDefense(Model model) {
        model.addAttribute("projects", projectService.getProjectsReadyForDefense());
        model.addAttribute("supervisors", supervisorRepository.findAll());
        model.addAttribute("defenses", defenseRepository.findAll());
        return "admin/schedule-defense";
    }

    @PostMapping("/defenses/create")
    public String createDefense(@RequestParam Long projectId,
                                @RequestParam @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) java.time.LocalDateTime date,
                                @RequestParam String location,
                                @RequestParam(required = false) java.util.List<Long> juryIds) {
        adminService.scheduleDefense(projectId, date, location, juryIds);
        return "redirect:/admin/calendar";
    }

    @GetMapping("/defense-details")
    public String defenseDetails(@RequestParam Long id, Model model) {
        Defense defense = defenseRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Invalid defense Id:" + id));
        model.addAttribute("defense", defense);
        return "admin/defense-details";
    }

    @GetMapping("/reports")
    public String reports() {
        return "admin/reports";
    }

    @GetMapping("/companies")
    public String companies() {
        return "admin/companies";
    }

    @GetMapping("/statistics")
    public String statistics() {
        return "admin/statistics";
    }
}
