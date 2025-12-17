package com.university.sujet3spring.controller;

import com.university.sujet3spring.model.Project;
import com.university.sujet3spring.service.CommunicationService;
import com.university.sujet3spring.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import java.security.Principal;

@Controller
public class CommunicationController {

    private final CommunicationService communicationService;
    private final ProjectService projectService;
    private final com.university.sujet3spring.repository.UserRepository userRepository;

    public CommunicationController(CommunicationService communicationService, ProjectService projectService, com.university.sujet3spring.repository.UserRepository userRepository) {
        this.communicationService = communicationService;
        this.projectService = projectService;
        this.userRepository = userRepository;
    }

    @GetMapping("/messages/inbox")
    public String inbox(Model model, Principal principal) {
        model.addAttribute("messages", communicationService.getInbox(principal.getName()));
        return "communication/inbox";
    }

    @GetMapping("/messages/compose")
    public String composeForm(@RequestParam(required = false) String receiverEmail, Model model, Principal principal) {
        if (receiverEmail == null) {
            // Try to auto-fill receiver based on role and project
            Project project = projectService.getProjectByStudentEmail(principal.getName());
            if (project != null && project.getSupervisor() != null) {
                model.addAttribute("defaultReceiver", project.getSupervisor().getEmail());
            }
        } else {
            model.addAttribute("defaultReceiver", receiverEmail);
        }
        return "communication/compose";
    }

    @GetMapping("/messages/schedule-meeting")
    public String scheduleMeetingForm(Model model, Principal principal) {
        Project project = projectService.getProjectByStudentEmail(principal.getName());
        if (project != null && project.getSupervisor() != null) {
            model.addAttribute("defaultReceiver", project.getSupervisor().getEmail());
            model.addAttribute("defaultSubject", "Meeting Request: " + project.getTitle());
            model.addAttribute("defaultContent", "Dear " + project.getSupervisor().getLastName() + ",\n\nI would like to request a meeting regarding my project.\n\nBest regards,\n" + principal.getName());
        }
        return "communication/compose";
    }

    @PostMapping("/messages/send")
    public String sendMessage(@RequestParam String receiverEmail,
                              @RequestParam String subject,
                              @RequestParam String content,
                              @RequestParam(required = false) MultipartFile file,
                              Principal principal) {
        communicationService.sendMessage(principal.getName(), receiverEmail, subject, content, file);
        return "redirect:/messages/inbox?sent";
    }

    @GetMapping("/admin/messages/compose")
    public String adminComposeForm(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "admin/compose-message";
    }

    @PostMapping("/admin/messages/send")
    public String sendAdminMessage(@RequestParam String recipientType,
                                   @RequestParam(required = false) java.util.List<Long> recipientIds,
                                   @RequestParam String subject,
                                   @RequestParam String content,
                                   @RequestParam(required = false) MultipartFile file,
                                   Principal principal) {
        
        java.util.List<com.university.sujet3spring.model.User> recipients = new java.util.ArrayList<>();
        
        switch (recipientType) {
            case "ALL":
                recipients.addAll(userRepository.findAll());
                break;
            case "STUDENTS":
                recipients.addAll(userRepository.findByRole(com.university.sujet3spring.model.Role.STUDENT));
                break;
            case "SUPERVISORS":
                recipients.addAll(userRepository.findByRole(com.university.sujet3spring.model.Role.SUPERVISOR));
                break;
            case "INDIVIDUAL":
                if (recipientIds != null) {
                    recipients.addAll(userRepository.findAllById(recipientIds));
                }
                break;
        }

        for (com.university.sujet3spring.model.User recipient : recipients) {
            // Avoid sending to self
            if (!recipient.getEmail().equals(principal.getName())) {
                communicationService.sendMessage(principal.getName(), recipient.getEmail(), subject, content, file);
            }
        }

        return "redirect:/admin/dashboard?messageSent";
    }
}
