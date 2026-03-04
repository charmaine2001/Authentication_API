package com.example.authentication.service;

import com.example.authentication.dto.AuthResponse;
import com.example.authentication.dto.LoginRequest;
import com.example.authentication.dto.RegisterRequest;
import com.example.authentication.model.User;
import com.example.authentication.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.authentication.security.JwtUtils;

import java.util.List;

@Service
public class UserService implements UserDetailsService {
    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final JwtUtils jwtUtils;
    private final VerificationTokenService tokenService;
    private final EmailService emailService;

    public UserService(UserRepository userRepo, PasswordEncoder passwordEncoder,
                       @org.springframework.context.annotation.Lazy AuthenticationManager authManager, JwtUtils jwtUtils,
                       VerificationTokenService tokenService, EmailService emailService) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.authManager = authManager;
        this.jwtUtils = jwtUtils;
        this.tokenService = tokenService;
        this.emailService = emailService;
    }

    public User register(RegisterRequest req, String verificationUrlBase) {
        if (userRepo.findByEmail(req.email).isPresent()) {
            throw new IllegalArgumentException("User with email already exists");
        }
        User u = new User();
        u.setEmail(req.email);
        u.setPassword(passwordEncoder.encode(req.password));
        u.setFirstName(req.firstName);
        u.setLastName(req.lastName);
        u.setEnabled(false);
        User saved = userRepo.save(u);

        com.example.authentication.model.VerificationToken token = tokenService.createTokenForUser(saved);
        String link = verificationUrlBase + token.getToken();
        emailService.sendVerificationEmail(saved.getEmail(), "Verify your account", "Click: " + link);

        return saved;
    }

    public AuthResponse login(LoginRequest req) {
        Authentication a = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email, req.password)
        );
        UserDetails ud = (UserDetails) a.getPrincipal();
        String token = jwtUtils.generateToken(ud.getUsername());
        User u = userRepo.findByEmail(ud.getUsername()).orElseThrow();
        AuthResponse r = new AuthResponse(token);
        r.userId = u.getId();
        r.email = u.getEmail();
        r.firstName = u.getFirstName();
        r.lastName = u.getLastName();
        r.role = u.getRole().name();
        return r;
    }

    public List<User> getAllUsers() { return userRepo.findAll(); }

    public User findByEmail(String email) { return userRepo.findByEmail(email).orElse(null); }

    public User findById(java.util.UUID id) { return userRepo.findById(id).orElse(null); }

    public User saveUser(User user) { return userRepo.save(user); }

    public User enableUser(User user) {
        user.setEnabled(true);
        return userRepo.save(user);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User u = userRepo.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return org.springframework.security.core.userdetails.User.builder()
                .username(u.getEmail())
                .password(u.getPassword())
                .disabled(!u.isEnabled())
                .roles(u.getRole().name())
                .build();
    }
}
