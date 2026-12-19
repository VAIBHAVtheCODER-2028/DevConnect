package com.devconnect.DevConnect.core;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "developers", uniqueConstraints = {
        @UniqueConstraint(columnNames = "phone_number"),
        @UniqueConstraint(columnNames = "email")
})
class Developer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    String name;

    @Column(name = "phone_number", nullable = false)
    String phone;

    @Column(nullable = false)
    String email;

    String city;
    @Column(columnDefinition = "text")
    String bio;

    @Column(name = "linked_inurl", columnDefinition = "text")
    String linkedIn;
    @Column(name = "github_inurl", columnDefinition = "text")
    String github;
    @Column(name = "years_of_experience")
    Double experience;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime joined = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);

    @ManyToMany
    @OrderColumn(name = "position")
    @JoinTable(name = "developer_skills", joinColumns = @JoinColumn(name = "developer_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id"))
    List<Skill> skills = new ArrayList<>();

    protected Developer() {}

    Long id() {
        return id;
    }

    DeveloperView view() {
        return new DeveloperView(id, name, phone, email, bio, city, Skill.names(skills),
                linkedIn, github, experience, joined);
    }

    ProjectView.Owner asOwner() {
        return new ProjectView.Owner(id, name, email);
    }

    ProjectView.Member asMember(String role) {
        return new ProjectView.Member(id, name, role);
    }
}
