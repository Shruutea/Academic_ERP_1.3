package com.academicerp.exception;

// -> HTTP 403: we know who you are, but you are not allowed (email not registered)
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
