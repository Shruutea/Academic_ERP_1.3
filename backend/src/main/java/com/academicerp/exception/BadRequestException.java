package com.academicerp.exception;

import java.util.List;

// -> HTTP 400. "details" holds every rule that failed, so the user sees all problems at once.
public class BadRequestException extends RuntimeException {

    private final List<String> details;

    public BadRequestException(String message) {
        this(message, List.of());
    }

    public BadRequestException(String message, List<String> details) {
        super(message);
        this.details = details;
    }

    public List<String> getDetails() {
        return details;
    }
}
