package com.devconnect.DevConnect.core;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;

interface SkillCatalog extends JpaRepository<Skill, Long> {
    List<Skill> findAllByLabelIn(Collection<String> labels);

    default void assign(List<Skill> target, List<String> input) {
        if (input == null || input.isEmpty()) {
            target.clear();
            return;
        }

        var labels = input.stream()
                .map(s -> SubmittedFields.required("a skill name", s))
                .distinct()
                .toList();

        var known = new HashMap<String, Skill>();
        findAllByLabelIn(labels).forEach(skill -> known.put(skill.label(), skill));
        target.clear();
        for (String label : labels) {
            target.add(known.computeIfAbsent(label, key -> save(new Skill(key))));
        }
    }
}
