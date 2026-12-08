package com.academicerp.service;

import com.academicerp.dto.LoginResponse;
import com.academicerp.entity.Student;
import com.academicerp.exception.ForbiddenException;
import com.academicerp.repository.StudentRepository;
import com.academicerp.security.GoogleTokenVerifier;
import com.academicerp.security.JwtService;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AuthService {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_STUDENT = "STUDENT";

    private final GoogleTokenVerifier googleTokenVerifier;
    private final JwtService jwtService;
    private final StudentRepository studentRepository;
    private final List<String> adminEmails;

    public AuthService(GoogleTokenVerifier googleTokenVerifier,
                       JwtService jwtService,
                       StudentRepository studentRepository,
                       @Value("${app.admin-emails}") List<String> adminEmails) {
        this.googleTokenVerifier = googleTokenVerifier;
        this.jwtService = jwtService;
        this.studentRepository = studentRepository;
        this.adminEmails = adminEmails.stream().map(e -> e.trim().toLowerCase()).toList();
    }

    /*
     * 1. Verify the Google ID token  -> we now trust the email.
     * 2. Decide the role:
     *      email in app.admin-emails       -> ADMIN
     *      email found in student table    -> STUDENT
     *      otherwise                       -> 403 (not registered)
     * 3. Issue our own JWT containing email + role.
     */
    public LoginResponse loginWithGoogle(String idToken) {
        GoogleIdToken.Payload payload = googleTokenVerifier.verify(idToken);
        String email = payload.getEmail().toLowerCase();
        String googleName = (String) payload.get("name");

        if (adminEmails.contains(email)) {
            String token = jwtService.generateToken(email, ROLE_ADMIN);
            return new LoginResponse(token, ROLE_ADMIN, email, googleName);
        }

        Optional<Student> student = studentRepository.findByEmail(email);
        if (student.isEmpty()) {
            throw new ForbiddenException("The Google account " + email + " is not registered in Academic ERP");
        }

        String token = jwtService.generateToken(email, ROLE_STUDENT);
        return new LoginResponse(token, ROLE_STUDENT, email, student.get().getFullName());
    }
}
