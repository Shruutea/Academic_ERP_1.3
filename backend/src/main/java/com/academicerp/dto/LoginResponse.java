package com.academicerp.dto;

// What the frontend gets back after a successful login.
public record LoginResponse(
        String token,   // our JWT, sent back as "Authorization: Bearer <token>"
        String role,    // ADMIN or STUDENT
        String email,
        String name
) {
}
