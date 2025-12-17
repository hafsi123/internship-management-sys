package com.university.sujet3spring.config;

import com.university.sujet3spring.model.*;
import com.university.sujet3spring.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final SupervisorRepository supervisorRepository;
    private final AdminRepository adminRepository;
    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final ProjectRepository projectRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(StudentRepository studentRepository, 
                          SupervisorRepository supervisorRepository, 
                          AdminRepository adminRepository, 
                          UserRepository userRepository,
                          CompanyRepository companyRepository,
                          ProjectRepository projectRepository,
                          PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.supervisorRepository = supervisorRepository;
        this.adminRepository = adminRepository;
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.projectRepository = projectRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            // Create Companies
            Company techCorp = createCompany("TechCorp", "123 Tech Park", "contact@techcorp.com");
            Company softSolutions = createCompany("SoftSolutions", "456 Software Ave", "hr@softsolutions.com");
            Company dataSystems = createCompany("DataSystems", "789 Data Blvd", "info@datasystems.com");

            // Create Students
            Student student1 = createStudent("Test", "Student", "student@test.com", "ST12345", "Computer Science");
            Student alice = createStudent("Alice", "Smith", "alice@test.com", "ST10001", "Software Engineering");
            Student bob = createStudent("Bob", "Jones", "bob@test.com", "ST10002", "Data Science");
            Student charlie = createStudent("Charlie", "Brown", "charlie@test.com", "ST10003", "Cyber Security");

            // Create Supervisors
            Supervisor supervisor1 = createSupervisor("Test", "Supervisor", "supervisor@test.com", "Software Engineering");
            Supervisor turing = createSupervisor("Alan", "Turing", "turing@test.com", "Computer Science");
            Supervisor hopper = createSupervisor("Grace", "Hopper", "hopper@test.com", "Information Systems");

            // Create Admin
            Admin admin = new Admin();
            admin.setFirstName("Test");
            admin.setLastName("Admin");
            admin.setEmail("admin@test.com");
            admin.setPassword(passwordEncoder.encode("password"));
            admin.setRole(Role.ADMIN);
            adminRepository.save(admin);

            // Create Projects
            
            // 1. Submitted Project (Alice)
            createProject("AI Recommendation System", 
                "A system to recommend products based on user history using collaborative filtering.",
                "Python, TensorFlow, React",
                alice, null, techCorp, ProjectStatus.SUBMITTED, null);

            // 2. Validated Project (Bob -> Turing) -> CHANGED TO IN_PROGRESS for testing defense scheduling
            createProject("E-commerce Platform", 
                "A full-stack e-commerce solution with payment gateway integration.",
                "Spring Boot, Angular, PostgreSQL",
                bob, turing, softSolutions, ProjectStatus.IN_PROGRESS, LocalDateTime.now().plusMonths(3));

            // 3. Completed Project (Charlie -> Hopper)
            createProject("Blockchain Voting", 
                "Secure voting system using Ethereum blockchain.",
                "Solidity, Web3.js, Node.js",
                charlie, hopper, dataSystems, ProjectStatus.COMPLETED, LocalDateTime.now().minusDays(10));

            System.out.println("Created default data: Students, Supervisors, Admins, Companies, and Projects.");
        }
        
        System.out.println("--- User Credentials ---");
        userRepository.findAll().forEach(user -> {
            System.out.println("Email: " + user.getEmail() + " | Password: password" + " | Role: " + user.getRole());
        });
        System.out.println("------------------------");
    }

    private Company createCompany(String name, String address, String email) {
        Company company = new Company();
        company.setName(name);
        company.setAddress(address);
        company.setContactEmail(email);
        return companyRepository.save(company);
    }

    private Student createStudent(String firstName, String lastName, String email, String studentId, String major) {
        Student student = new Student();
        student.setFirstName(firstName);
        student.setLastName(lastName);
        student.setEmail(email);
        student.setPassword(passwordEncoder.encode("password"));
        student.setRole(Role.STUDENT);
        student.setStudentId(studentId);
        student.setMajor(major);
        return studentRepository.save(student);
    }

    private Supervisor createSupervisor(String firstName, String lastName, String email, String department) {
        Supervisor supervisor = new Supervisor();
        supervisor.setFirstName(firstName);
        supervisor.setLastName(lastName);
        supervisor.setEmail(email);
        supervisor.setPassword(passwordEncoder.encode("password"));
        supervisor.setRole(Role.SUPERVISOR);
        supervisor.setDepartment(department);
        return supervisorRepository.save(supervisor);
    }

    private Project createProject(String title, String description, String technologies, 
                                 Student student, Supervisor supervisor, Company company, 
                                 ProjectStatus status, LocalDateTime deadline) {
        Project project = new Project();
        project.setTitle(title);
        project.setDescription(description);
        project.setTechnologies(technologies);
        project.setStudent(student);
        project.setSupervisor(supervisor);
        project.setCompany(company);
        project.setStatus(status);
        project.setDeadline(deadline);
        return projectRepository.save(project);
    }
}
