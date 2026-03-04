package com.example.authentication.dto;

import java.util.UUID;

public class AuthResponse {
    public String token;
    public UUID userId;
    public String email;
    public String firstName;
    public String lastName;
    public String role;

    public AuthResponse(String token) {
        this.token = token;
    }
}
