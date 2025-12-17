package com.university.sujet3spring.service;

import com.university.sujet3spring.dto.StudentRegistrationDto;
import com.university.sujet3spring.dto.UserRegistrationDto;
import com.university.sujet3spring.dto.UserProfileDto;
import com.university.sujet3spring.model.Admin;
import com.university.sujet3spring.model.Role;
import com.university.sujet3spring.model.Student;
import com.university.sujet3spring.model.Supervisor;
import com.university.sujet3spring.model.User;
import com.university.sujet3spring.repository.AdminRepository;
import com.university.sujet3spring.repository.StudentRepository;
import com.university.sujet3spring.repository.SupervisorRepository;
import com.university.sujet3spring.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final SupervisorRepository supervisorRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       StudentRepository studentRepository,
                       SupervisorRepository supervisorRepository,
                       AdminRepository adminRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.supervisorRepository = supervisorRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void registerStudent(StudentRegistrationDto dto) {
        if (userRepository.findByEmail(dto.getEmail()) != null) {
            throw new RuntimeException("Cet email est déjà utilisé.");
        }

        Student student = new Student();
        student.setFirstName(dto.getFirstName());
        student.setLastName(dto.getLastName());
        student.setEmail(dto.getEmail());
        student.setPassword(passwordEncoder.encode(dto.getPassword()));
        student.setRole(Role.STUDENT);
        student.setStudentId(dto.getStudentId());
        student.setMajor(dto.getMajor());

        studentRepository.save(student);
    }

    @Transactional
    public void createUser(UserRegistrationDto dto) {
        if (userRepository.findByEmail(dto.getEmail()) != null) {
            throw new RuntimeException("Email already exists.");
        }

        User user;
        switch (dto.getRole()) {
            case STUDENT:
                Student student = new Student();
                student.setStudentId(dto.getStudentId());
                student.setMajor(dto.getMajor());
                user = student;
                break;
            case SUPERVISOR:
                Supervisor supervisor = new Supervisor();
                supervisor.setDepartment(dto.getDepartment());
                user = supervisor;
                break;
            case ADMIN:
                user = new Admin();
                break;
            default:
                throw new IllegalArgumentException("Invalid role");
        }

        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(dto.getRole());

        userRepository.save(user);
    }

    @Transactional
    public void updateUserProfile(String currentEmail, UserProfileDto dto) {
        User user = userRepository.findByEmail(currentEmail);
        if (user == null) {
            throw new RuntimeException("User not found");
        }
        
        // Check email uniqueness if changed
        if (!user.getEmail().equals(dto.getEmail()) && userRepository.findByEmail(dto.getEmail()) != null) {
            throw new RuntimeException("Email already taken");
        }

        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setPhoneNumber(dto.getPhoneNumber());
        
        userRepository.save(user);
    }

    public UserProfileDto getUserProfile(String email) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new RuntimeException("User not found");
        }
        UserProfileDto dto = new UserProfileDto();
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setPhoneNumber(user.getPhoneNumber());
        return dto;
    }

    @Transactional
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}
