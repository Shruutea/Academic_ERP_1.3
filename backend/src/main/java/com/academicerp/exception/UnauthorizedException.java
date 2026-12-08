package com.academicerp.exception;

// -> HTTP 401: we could not verify who you are (bad / expired Google token)
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
