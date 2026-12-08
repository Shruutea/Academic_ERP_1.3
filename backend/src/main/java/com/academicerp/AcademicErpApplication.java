package com.academicerp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

// We log in with Google + our own JWT, so we don't want Spring's default in-memory user.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class AcademicErpApplication {

    public static void main(String[] args) {
        SpringApplication.run(AcademicErpApplication.class, args);
    }
}
