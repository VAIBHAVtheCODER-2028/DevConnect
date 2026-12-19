package com.devconnect.DevConnect.core;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;

interface ProjectStore extends JpaRepository<Project, Long>, JpaSpecificationExecutor<Project> {
    default Project get(long id) {
        return findById(id).orElseThrow(() ->
                new ResponseStatusException(NOT_FOUND, "No project with ID " + id));
    }
}
