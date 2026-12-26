package com.mediqueue.mediqueue_backend.controller;

import com.mediqueue.mediqueue_backend.dto.AuthResponse;
import com.mediqueue.mediqueue_backend.dto.LoginRequest;
import com.mediqueue.mediqueue_backend.dto.RegisterRequest;
import com.mediqueue.mediqueue_backend.dto.UserResponse;
import com.mediqueue.mediqueue_backend.entity.RevokedToken;
import com.mediqueue.mediqueue_backend.entity.User;
import com.mediqueue.mediqueue_backend.entity.enums.Role;
import com.mediqueue.mediqueue_backend.repository.RevokedTokenRepository;
import com.mediqueue.mediqueue_backend.repository.UserRepository;
import com.mediqueue.mediqueue_backend.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RevokedTokenRepository revokedTokenRepo;

    public AuthController(AuthenticationManager authManager,
                          UserRepository userRepo,
                          PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil,
                          RevokedTokenRepository revokedTokenRepo) {
        this.authManager = authManager;
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.revokedTokenRepo = revokedTokenRepo;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        if (userRepo.existsByEmail(req.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already registered");
        }

        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        user.setPhone(req.getPhone());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole(Role.PATIENT);
        user.setDateOfBirth(req.getDateOfBirth());
        userRepo.save(user);

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        UserResponse userRes = new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
        return ResponseEntity.status(HttpStatus.CREATED).body(new AuthResponse(token, userRes));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
        );

        User user = userRepo.findByEmail(req.getEmail()).orElseThrow();
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        UserResponse userRes = new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
        return ResponseEntity.ok(new AuthResponse(token, userRes));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
        }
        User user = userRepo.findByEmail(auth.getName()).orElseThrow();
        return ResponseEntity.ok(new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole()));
    }

    public record MessageResponse(String message) {}

    @PostMapping("/logout")
    public ResponseEntity<MessageResponse> logout(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Missing or invalid Authorization header");
        }

        String token = authHeader.substring(7);
        if (!revokedTokenRepo.existsByToken(token)) {
            LocalDateTime expiresAt = jwtUtil.extractExpiration(token);
            revokedTokenRepo.save(new RevokedToken(token, expiresAt));
        }

        return ResponseEntity.ok(new MessageResponse("Logged out successfully"));
    }
}