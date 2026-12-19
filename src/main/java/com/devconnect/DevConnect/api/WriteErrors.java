package com.devconnect.DevConnect.api;

import java.sql.SQLException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;

abstract class WriteErrors {
    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail constraintFailure(DataIntegrityViolationException failure) {
        if (failure.getMostSpecificCause() instanceof SQLException sql) {
            return switch (sql.getSQLState()) {
                case "23505" -> ProblemDetail.forStatusAndDetail(CONFLICT, duplicateMessage());
                case "22001" -> ProblemDetail.forStatusAndDetail(BAD_REQUEST, "A field exceeds its maximum length");
                default -> throw failure;
            };
        }
        throw failure;
    }

    abstract String duplicateMessage();
}
