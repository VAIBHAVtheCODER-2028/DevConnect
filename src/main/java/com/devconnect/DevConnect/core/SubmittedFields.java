package com.devconnect.DevConnect.core;

import java.util.HashSet;
import java.util.Set;

import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

abstract class SubmittedFields {
    private final Set<String> providedFields = new HashSet<>();

    // Jackson calls a setter for an explicit null and skips it for an omitted key.
    final <T> T supplied(String key, T value) {
        providedFields.add(key);
        return value;
    }

    final boolean has(String key) {
        return providedFields.contains(key);
    }

    static String required(String field, String value) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "Please provide " + field);
        }
        return value.strip();
    }
}
