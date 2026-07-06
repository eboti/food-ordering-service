package com.nocompany.foodordering.controller;

import com.nocompany.foodordering.dto.AuthResponse;
import com.nocompany.foodordering.dto.LoginRequest;
import com.nocompany.foodordering.dto.RegisterRequest;
import com.nocompany.foodordering.model.Customer;
import com.nocompany.foodordering.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        try {
            Customer c = authService.register(req.username, req.password, req.fullName, req.email);
            return ResponseEntity.status(201).body(new AuthResponse(c.id, c.username, c.fullName, c.email));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        try {
            Customer c = authService.login(req.username, req.password);
            return ResponseEntity.ok(new AuthResponse(c.id, c.username, c.fullName, c.email));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(401).body(Map.of("error", ex.getMessage()));
        }
    }
}
