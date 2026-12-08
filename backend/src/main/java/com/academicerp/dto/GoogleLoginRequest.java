package com.academicerp.dto;

import jakarta.validation.constraints.NotBlank;

// Body of POST /api/auth/google  ->  { "idToken": "<credential from Google>" }
public record GoogleLoginRequest(
        @NotBlank(message = "Google ID token is required")
        String idToken
) {
}
