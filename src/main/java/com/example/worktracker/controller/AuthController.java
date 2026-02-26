package com.example.worktracker.controller;

import com.example.worktracker.entity.User;
import com.example.worktracker.repository.UserRepository;
import com.example.worktracker.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

import com.example.worktracker.entity.PasswordResetToken;
import com.example.worktracker.repository.PasswordResetTokenRepository;
import com.example.worktracker.service.EmailService;
import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final PasswordResetTokenRepository tokenRepository;
    private final EmailService emailService;

    public AuthController(AuthenticationManager authenticationManager, UserRepository userRepository,
            PasswordEncoder passwordEncoder, JwtUtil jwtUtil, PasswordResetTokenRepository tokenRepository,
            EmailService emailService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody User request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Email already exists");
        }
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("USER");
        userRepository.save(user);
        return ResponseEntity.ok("User registered successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.get("email"), request.get("password")));
        String token = jwtUtil.generateToken(request.get("email"));
        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        java.util.Optional<User> optionalUser = userRepository.findByEmail(email);

        if (!optionalUser.isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", "User not found with this email."));
        }

        User user = optionalUser.get();

        // Delete any existing tokens for this user
        PasswordResetToken existingToken = tokenRepository.findByUser(user);
        if (existingToken != null) {
            tokenRepository.delete(existingToken);
        }

        // Generate new token
        String tokenString = String.format("%06d", new java.util.Random().nextInt(1000000));
        PasswordResetToken token = new PasswordResetToken();
        token.setToken(tokenString);
        token.setUser(user);
        token.setExpiryDate(LocalDateTime.now().plusHours(1)); // 1 hour expiry
        tokenRepository.save(token);

        // Send Email
        String emailBody = "<div style=\"font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #ecfdf5; padding: 40px 20px; text-align: center;\">"
                + "<div style=\"max-width: 500px; margin: 0 auto; background-color: #ffffff; border-radius: 12px; padding: 40px 30px; box-shadow: 0 4px 15px rgba(5, 150, 105, 0.1); border-top: 6px solid #059669;\">"
                + "<h2 style=\"color: #064e3b; font-size: 24px; margin-bottom: 10px;\">Reset Your Password</h2>"
                + "<p style=\"color: #4b5563; font-size: 16px; line-height: 1.5; margin-bottom: 30px;\">We received a request to reset the password for your <strong>Daily Work Tracker</strong> account. Please use the following One-Time Password (OTP) to proceed:</p>"
                + "<div style=\"font-size: 36px; font-weight: 800; color: #059669; letter-spacing: 8px; background-color: #d1fae5; padding: 20px; border-radius: 8px; margin: 0 auto 30px auto; max-width: 200px; border: 2px dashed #34d399;\">"
                + tokenString + "</div>"
                + "<p style=\"color: #6b7280; font-size: 14px; line-height: 1.5; margin-bottom: 5px;\"><strong>Note:</strong> This OTP is valid for exactly 1 hour.</p>"
                + "<p style=\"color: #6b7280; font-size: 14px; line-height: 1.5; margin-bottom: 30px;\">If you did not request this change, you can safely ignore this email.</p>"
                + "<hr style=\"border: none; border-top: 1px solid #e5e7eb; margin-bottom: 20px;\" />"
                + "<p style=\"color: #9ca3af; font-size: 12px;\">&copy; " + LocalDateTime.now().getYear()
                + " Daily Work Tracker. All rights reserved.</p>"
                + "</div></div>";
        try {
            emailService.sendEmail(user.getEmail(), "Password Reset Request", emailBody);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("message", "Failed to send email. Check SMTP setup in application.properties."));
        }

        Map<String, String> response = new HashMap<>();
        response.put("message", "A password reset link has been sent to your email.");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password-confirm")
    public ResponseEntity<Map<String, String>> resetPasswordConfirm(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String otp = request.get("otp");
        String newPassword = request.get("newPassword");

        java.util.Optional<User> optionalUser = userRepository.findByEmail(email);
        if (!optionalUser.isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid request."));
        }
        User user = optionalUser.get();
        PasswordResetToken token = tokenRepository.findByUser(user);

        if (token == null || !token.getToken().equals(otp) || token.getExpiryDate().isBefore(LocalDateTime.now())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid or expired OTP."));
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // Invalidate token
        tokenRepository.delete(token);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Password has been successfully updated.");
        return ResponseEntity.ok(response);
    }
}
