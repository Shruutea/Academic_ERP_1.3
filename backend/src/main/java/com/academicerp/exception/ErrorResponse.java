package com.academicerp.exception;

import java.time.LocalDateTime;
import java.util.List;

// Every error returned by the API has this same JSON shape.
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        List<String> details,
        String path
) {
}
