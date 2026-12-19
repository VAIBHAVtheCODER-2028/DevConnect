package com.devconnect.DevConnect.api;

import com.devconnect.DevConnect.core.ProjectFilter;
import com.devconnect.DevConnect.core.ProjectInput;
import com.devconnect.DevConnect.core.ProjectView;
import com.devconnect.DevConnect.core.Projects;

import java.util.List;

import org.springframework.http.HttpMethod;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.NO_CONTENT;
import static org.springframework.web.bind.annotation.RequestMethod.PATCH;
import static org.springframework.web.bind.annotation.RequestMethod.PUT;

@RestController
@RequestMapping("/api/v1")
class ProjectApi extends WriteErrors {
    private final Projects projects;

    ProjectApi(Projects projects) {
        this.projects = projects;
    }

    @GetMapping("/projects")
    List<ProjectView> all() {
        return projects.all();
    }

    @GetMapping("/projects/search")
    List<ProjectView> browse(@ModelAttribute ProjectFilter filter) {
        return projects.browse(filter);
    }

    @GetMapping({"/developers/{id}/projects", "/projects/developer/{id}"})
    List<ProjectView> byDeveloper(@PathVariable long id) {
        return projects.forPerson(id);
    }

    @GetMapping("/projects/{id}")
    ProjectView detail(@PathVariable long id) {
        return projects.one(id);
    }

    @PostMapping("/projects")
    @ResponseStatus(CREATED)
    ProjectView create(@RequestBody ProjectInput form) {
        return projects.start(form);
    }

    @RequestMapping(path = "/projects/{id}", method = {PUT, PATCH})
    ProjectView update(@PathVariable long id, @RequestBody ProjectInput form, HttpMethod method) {
        return projects.edit(id, form, HttpMethod.PUT.equals(method));
    }

    @DeleteMapping("/projects/{id}")
    @ResponseStatus(NO_CONTENT)
    void delete(@PathVariable long id) {
        projects.remove(id);
    }

    @Override
    String duplicateMessage() {
        return "This owner already has a project with that name";
    }
}
