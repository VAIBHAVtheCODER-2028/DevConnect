package com.devconnect.DevConnect.core;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

interface People extends JpaRepository<Developer, Long> {
    @Query("""
            select d from Developer d
            where exists (select s from d.skills s where s.label = :skill)
            order by d.id
            """)
    List<Developer> withSkill(String skill);

    default Developer get(long id) {
        return findById(id).orElseThrow(() -> missing(id));
    }

    default List<Developer> inOrder(List<Long> requested) {
        if (requested == null || requested.isEmpty()) return List.of();
        var ids = new LinkedHashSet<>(requested);
        if (ids.contains(null)) {
            throw new ResponseStatusException(BAD_REQUEST, "Each member needs a developer ID");
        }

        // A database IN query does not guarantee the order of the submitted IDs.
        Map<Long, Developer> found = new HashMap<>();
        findAllById(ids).forEach(person -> found.put(person.id(), person));
        List<Developer> result = new ArrayList<>();
        for (long id : ids) {
            if (!found.containsKey(id)) throw missing(id);
            result.add(found.get(id));
        }
        return result;
    }

    private static ResponseStatusException missing(long id) {
        return new ResponseStatusException(NOT_FOUND, "No developer with ID " + id);
    }
}
