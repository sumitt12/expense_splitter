package com.sumit.expense_splitter.service;

import com.sumit.expense_splitter.entity.User;
import com.sumit.expense_splitter.repository.UserRepository;
import com.sumit.expense_splitter.security.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final AuditLogService auditLogService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(
            UserRepository userRepository,
            JwtUtil jwtUtil,
            AuditLogService auditLogService
    ) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
        this.auditLogService = auditLogService;
    }

    public String register(User user) {
        if (user == null || user.getEmail() == null || user.getPassword() == null) {
            throw new IllegalArgumentException("Email and password are required");
        }

        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new IllegalStateException("Email already registered! Please login instead.");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User savedUser = userRepository.save(user);

        // 🔍 AUDIT: user registered
        auditLogService.logAction(
                savedUser.getId(),
                "USER_REGISTERED",
                "User registered with email: " + savedUser.getEmail()
        );

        return "User registered successfully!";
    }

    public String login(String email, String password) {
        if (email == null || password == null) {
            throw new IllegalArgumentException("Email and password are required");
        }

        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isPresent() && passwordEncoder.matches(password, userOpt.get().getPassword())) {

            User user = userOpt.get();

            //AUDIT: user logged in
            auditLogService.logAction(
                    user.getId(),
                    "USER_LOGGED_IN",
                    "User logged in with email: " + user.getEmail()
            );

            return jwtUtil.generateToken(email);
        }

        throw new RuntimeException("Invalid credentials");
    }
}