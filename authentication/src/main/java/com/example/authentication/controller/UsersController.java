package com.example.authentication.controller;

import com.example.authentication.model.User;
import com.example.authentication.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UsersController {
    private final UserService userService;

    public UsersController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<User>> all() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> get(@PathVariable String id) {
        User u = null;
        try {
            java.util.UUID uuid = java.util.UUID.fromString(id);
            u = userService.findById(uuid);
        } catch (Exception ex) {
            u = userService.findByEmail(id);
        }
        if (u == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(u);
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> update(@PathVariable String id, @RequestBody Map<String, String> updates) {
        User user = null;
        try {
            java.util.UUID uuid = java.util.UUID.fromString(id);
            user = userService.findById(uuid);
        } catch (Exception ex) {
            user = userService.findByEmail(id);
        }
        if (user == null) return ResponseEntity.notFound().build();
        if (updates.containsKey("firstName")) user.setFirstName(updates.get("firstName"));
        if (updates.containsKey("lastName")) user.setLastName(updates.get("lastName"));
        User saved = userService.saveUser(user);
        return ResponseEntity.ok(saved);
    }

    @PatchMapping("/{id}/role")
    public ResponseEntity<User> updateRole(@PathVariable String id, @RequestBody Map<String, String> body) {
        User user = null;
        try {
            java.util.UUID uuid = java.util.UUID.fromString(id);
            user = userService.findById(uuid);
        } catch (Exception ex) {
            user = userService.findByEmail(id);
        }
        if (user == null) return ResponseEntity.notFound().build();
        if (body.containsKey("role")) {
            user.setRole(com.example.authentication.model.Role.valueOf(body.get("role")));
        }
        User saved = userService.saveUser(user);
        return ResponseEntity.ok(saved);
    }
}
