package com.university.sujet3spring.scheduler;

import com.university.sujet3spring.model.Project;
import com.university.sujet3spring.repository.ProjectRepository;
import com.university.sujet3spring.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Component
public class ProjectReminderScheduler {

    private static final Logger logger = LoggerFactory.getLogger(ProjectReminderScheduler.class);

    private final ProjectRepository projectRepository;
    private final EmailService emailService;

    public ProjectReminderScheduler(ProjectRepository projectRepository, EmailService emailService) {
        this.projectRepository = projectRepository;
        this.emailService = emailService;
    }

    // Run every day at 9:00 AM
    @Scheduled(cron = "0 0 9 * * ?")
    public void sendDeadlineReminders() {
        logger.info("Running scheduled task: sendDeadlineReminders");

        LocalDate today = LocalDate.now();
        LocalDate targetDate = today.plusDays(3); // 3 days from now

        LocalDateTime startOfDay = targetDate.atStartOfDay();
        LocalDateTime endOfDay = targetDate.atTime(LocalTime.MAX);

        List<Project> projectsDueSoon = projectRepository.findByDeadlineBetween(startOfDay, endOfDay);

        for (Project project : projectsDueSoon) {
            if (project.getStudent() != null) {
                String studentEmail = project.getStudent().getEmail();
                String subject = "Rappel : Date limite de projet proche";
                String body = "Bonjour " + project.getStudent().getFirstName() + ",\n\n" +
                        "Ceci est un rappel que la date limite pour votre projet '" + project.getTitle() + "' " +
                        "est fixée au " + project.getDeadline().toLocalDate() + " (dans 3 jours).\n\n" +
                        "Merci de vérifier vos livrables.\n\n" +
                        "Cordialement,\nL'administration.";
                
                emailService.sendSimpleMessage(studentEmail, subject, body);
            }
        }
        
        logger.info("Sent reminders for {} projects due on {}", projectsDueSoon.size(), targetDate);
    }
}
