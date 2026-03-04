package com.example.authentication.service;

import com.example.authentication.model.User;
import com.example.authentication.model.VerificationToken;
import com.example.authentication.repository.VerificationTokenRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

@Service
public class VerificationTokenService {
    private final VerificationTokenRepository repo;

    public VerificationTokenService(VerificationTokenRepository repo) {
        this.repo = repo;
    }

    public VerificationToken createTokenForUser(User user) {
        VerificationToken t = new VerificationToken();
        t.setToken(UUID.randomUUID().toString());
        t.setUser(user);
        t.setExpiresAt(Instant.now().plus(1, ChronoUnit.DAYS));
        return repo.save(t);
    }

    public Optional<VerificationToken> findByToken(String token) {
        return repo.findByToken(token);
    }
}
