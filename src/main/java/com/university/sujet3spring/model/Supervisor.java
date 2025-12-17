package com.university.sujet3spring.model;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "supervisors")
public class Supervisor extends User {

    private String department;

    @OneToMany(mappedBy = "supervisor")
    private List<Project> assignedProjects = new ArrayList<>();

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public List<Project> getAssignedProjects() { return assignedProjects; }
    public void setAssignedProjects(List<Project> assignedProjects) { this.assignedProjects = assignedProjects; }
}