package com.devconnect.DevConnect.core;

import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.Locale;

public record ProjectFilter(String tech, String skill, String status, Long ownerId, String name) {
    Specification<Project> matches() {
        String technology = present(tech) ? tech : skill;
        return (project, query, cb) -> {
            var conditions = new ArrayList<Predicate>();
            if (ownerId != null) {
                conditions.add(cb.equal(project.get("owner").get("id"), ownerId));
            }
            if (present(technology)) {
                var tag = project.join("stack").<String>get("label");
                conditions.add(cb.equal(cb.lower(tag), lower(technology)));
                query.distinct(true);
            }
            if (present(status)) {
                conditions.add(cb.equal(cb.lower(project.get("status")), lower(status)));
            }
            if (present(name)) {
                // locate treats % and _ in project titles as ordinary characters.
                var index = cb.locate(cb.lower(project.get("name")), lower(name));
                conditions.add(cb.gt(index, 0));
            }
            return cb.and(conditions.toArray(Predicate[]::new));
        };
    }

    static Specification<Project> involving(Developer person) {
        return (project, query, cb) -> {
            var member = project.join("team", JoinType.LEFT).get("person");
            query.distinct(true);
            return cb.or(cb.equal(project.get("owner"), person), cb.equal(member, person));
        };
    }

    private static boolean present(String value) {
        return value != null && !value.isBlank();
    }

    private static String lower(String value) {
        return value.strip().toLowerCase(Locale.ROOT);
    }
}
