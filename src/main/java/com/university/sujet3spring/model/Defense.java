package com.university.sujet3spring.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Defense {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime defenseDate;
    private String location;

    @OneToOne
    @JoinColumn(name = "project_id")
    private Project project;

    @ManyToMany
    @JoinTable(
        name = "defense_jury",
        joinColumns = @JoinColumn(name = "defense_id"),
        inverseJoinColumns = @JoinColumn(name = "supervisor_id")
    )
    private java.util.List<Supervisor> juryMembers;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getDefenseDate() { return defenseDate; }
    public void setDate(LocalDateTime defenseDate) { this.defenseDate = defenseDate; }
    public void setDefenseDate(LocalDateTime defenseDate) { this.defenseDate = defenseDate; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }
    public java.util.List<Supervisor> getJuryMembers() { return juryMembers; }
    public void setJuryMembers(java.util.List<Supervisor> juryMembers) { this.juryMembers = juryMembers; }
}