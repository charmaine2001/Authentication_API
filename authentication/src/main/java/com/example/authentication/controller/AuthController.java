package com.example.authentication.controller;

import com.example.authentication.dto.AuthResponse;
import com.example.authentication.dto.LoginRequest;
import com.example.authentication.dto.RegisterRequest;
import com.example.authentication.model.User;
import com.example.authentication.service.UserService;
import com.example.authentication.service.VerificationTokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    private final VerificationTokenService tokenService;

    @Value("${app.mail.verification-url-base}")
    private String verificationBase;

    public AuthController(UserService userService, VerificationTokenService tokenService) {
        this.userService = userService;
        this.tokenService = tokenService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        User u = userService.register(req, verificationBase);
        return ResponseEntity.ok("Registered: " + u.getEmail());
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest req) {
        AuthResponse r = userService.login(req);
        return ResponseEntity.ok(r);
    }

    @GetMapping("/verify")
    public ResponseEntity<?> verify(@RequestParam String token) {
        java.util.Optional<com.example.authentication.model.VerificationToken> t = tokenService.findByToken(token);
        if (t.isEmpty()) return ResponseEntity.badRequest().body("Invalid token");
        com.example.authentication.model.User user = t.get().getUser();
        userService.enableUser(user);
        return ResponseEntity.ok("Verified: " + user.getEmail());
    }
}
