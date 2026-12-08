package com.academicerp.controller;

import com.academicerp.dto.GoogleLoginRequest;
import com.academicerp.dto.LoginResponse;
import com.academicerp.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Frontend sends the Google ID token, gets back our JWT + role.
    @PostMapping("/google")
    public LoginResponse googleLogin(@Valid @RequestBody GoogleLoginRequest request) {
        return authService.loginWithGoogle(request.idToken());
    }
}
