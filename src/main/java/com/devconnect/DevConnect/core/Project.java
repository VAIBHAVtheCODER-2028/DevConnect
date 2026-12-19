package com.devconnect.DevConnect.core;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projects", uniqueConstraints = @UniqueConstraint(
        columnNames = {"owner_id", "name"}))
class Project {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    String name;
    @Column(nullable = false)
    String status;
    @Column(columnDefinition = "text")
    String description;
    @Column(name = "repository_url", columnDefinition = "text")
    String repository;
    @Column(name = "live_url", columnDefinition = "text")
    String website;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    Developer owner;

    @ManyToMany
    @OrderColumn(name = "position")
    @JoinTable(name = "project_skills", joinColumns = @JoinColumn(name = "project_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id"))
    List<Skill> stack = new ArrayList<>();

    @ElementCollection
    @OrderColumn(name = "position")
    @CollectionTable(name = "project_members", joinColumns = @JoinColumn(name = "project_id"))
    private List<Membership> team = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime created;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updated;

    protected Project() {}

    void markUpdated() {
        updated = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        if (created == null) created = updated;
    }

    void setTeam(List<Developer> developers) {
        team.clear();
        developers.stream().map(Membership::new).forEach(team::add);
    }

    ProjectView view() {
        var summary = owner == null ? null : owner.asOwner();
        var members = team.stream().map(Membership::summary).toList();
        var ids = members.stream().map(ProjectView.Member::developerId).toList();
        return new ProjectView(id, name, description, Skill.names(stack), status,
                repository, website, summary == null ? null : summary.id(), summary,
                ids, members, created, updated);
    }

    @Embeddable
    static class Membership {
        @ManyToOne(fetch = FetchType.LAZY, optional = false)
        @JoinColumn(name = "developer_id")
        private Developer person;

        @Column(nullable = false)
        private String role;

        protected Membership() {}

        Membership(Developer person) {
            this.person = person;
            role = "MEMBER";
        }

        ProjectView.Member summary() {
            return person.asMember(role);
        }
    }
}
