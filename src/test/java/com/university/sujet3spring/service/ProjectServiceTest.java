package com.university.sujet3spring.service;

import com.university.sujet3spring.dto.ProjectSubmissionDto;
import com.university.sujet3spring.model.Project;
import com.university.sujet3spring.model.ProjectStatus;
import com.university.sujet3spring.model.Student;
import com.university.sujet3spring.repository.CompanyRepository;
import com.university.sujet3spring.repository.ProjectRepository;
import com.university.sujet3spring.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private ProjectService projectService;

    @Test
    void submitProject_ShouldCreateProjectWithStatusSubmitted() {
        // Arrange
        String email = "student@test.com";
        Student student = new Student();
        student.setEmail(email);

        ProjectSubmissionDto dto = new ProjectSubmissionDto();
        dto.setTitle("Test Project");
        dto.setCompanyName("Test Corp");
        dto.setCompanyEmail("contact@test.com");
        dto.setDescription("Desc");
        MultipartFile file = mock(MultipartFile.class);
        dto.setFile(file);

        when(studentRepository.findByEmail(email)).thenReturn(student);
        when(companyRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);
        when(projectRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);
        when(fileStorageService.storeFile(any())).thenReturn("test-file.txt");

        // Act
        projectService.submitProject(dto, email);

        // Assert
        verify(projectRepository).save(argThat(project -> 
            project.getStatus() == ProjectStatus.SUBMITTED &&
            project.getTitle().equals("Test Project")
        ));
    }
}