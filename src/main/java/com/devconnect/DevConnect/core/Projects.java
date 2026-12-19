package com.devconnect.DevConnect.core;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class Projects {
    private final ProjectStore store;
    private final People people;
    private final SkillCatalog catalog;

    Projects(ProjectStore store, People people, SkillCatalog catalog) {
        this.store = store;
        this.people = people;
        this.catalog = catalog;
    }

    public ProjectView one(long id) {
        return store.get(id).view();
    }

    public List<ProjectView> all() {
        return select(Specification.unrestricted());
    }

    public List<ProjectView> browse(ProjectFilter filter) {
        return select(filter.matches());
    }

    public List<ProjectView> forPerson(long id) {
        return select(ProjectFilter.involving(people.get(id)));
    }

    private List<ProjectView> select(Specification<Project> specification) {
        return store.findAll(specification, Sort.by("id")).stream().map(Project::view).toList();
    }

    @Transactional
    public ProjectView start(ProjectInput input) {
        Project project = new Project();
        input.apply(project, true, people, catalog);
        return store.saveAndFlush(project).view();
    }

    @Transactional
    public ProjectView edit(long id, ProjectInput input, boolean replace) {
        Project project = store.get(id);
        input.apply(project, replace, people, catalog);
        store.flush();
        return project.view();
    }

    @Transactional
    public void remove(long id) {
        store.delete(store.get(id));
    }
}
