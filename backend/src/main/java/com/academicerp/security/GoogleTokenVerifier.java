package com.academicerp.security;

import com.academicerp.exception.UnauthorizedException;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Collections;

// Checks that the ID token really came from Google, was issued for OUR client id,
// and has not expired. Google's public keys are downloaded and cached by the library.
@Component
public class GoogleTokenVerifier {

    private final GoogleIdTokenVerifier verifier;

    public GoogleTokenVerifier(@Value("${google.client-id}") String clientId) {
        this.verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
                .setAudience(Collections.singletonList(clientId))
                .build();
    }

    public GoogleIdToken.Payload verify(String idToken) {
        GoogleIdToken token;
        try {
            token = verifier.verify(idToken);   // returns null if invalid
        } catch (Exception e) {
            throw new UnauthorizedException("Could not verify Google token");
        }
        if (token == null) {
            throw new UnauthorizedException("Invalid or expired Google token");
        }
        GoogleIdToken.Payload payload = token.getPayload();
        if (!Boolean.TRUE.equals(payload.getEmailVerified())) {
            throw new UnauthorizedException("Google email is not verified");
        }
        return payload;
    }
}
