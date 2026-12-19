package com.devconnect.DevConnect.core;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class Profiles {
    private final People people;
    private final SkillCatalog catalog;

    Profiles(People people, SkillCatalog catalog) {
        this.people = people;
        this.catalog = catalog;
    }

    public DeveloperView one(long id) {
        return people.get(id).view();
    }

    public List<DeveloperView> list(String skill) {
        List<Developer> matches = skill == null
                ? people.findAll(Sort.by("id"))
                : people.withSkill(skill.strip());
        return matches.stream().map(Developer::view).toList();
    }

    @Transactional
    public DeveloperView register(DeveloperInput input) {
        var person = new Developer();
        input.apply(person, true, catalog);
        return people.saveAndFlush(person).view();
    }

    @Transactional
    public DeveloperView edit(long id, DeveloperInput input, boolean replace) {
        var person = people.get(id);
        input.apply(person, replace, catalog);
        people.flush();
        return person.view();
    }
}
