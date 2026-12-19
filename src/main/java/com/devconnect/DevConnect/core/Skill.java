package com.devconnect.DevConnect.core;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "skills")
class Skill {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", unique = true, nullable = false)
    private String label;

    protected Skill() {}

    Skill(String label) {
        this.label = label;
    }

    String label() {
        return label;
    }

    static List<String> names(List<Skill> skills) {
        return skills.stream().map(Skill::label).toList();
    }
}
