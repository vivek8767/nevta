package com.nevta.controller;

import com.nevta.dto.LoginRequest;
import com.nevta.dto.VerifyOtpRequest;
import com.nevta.service.AuthService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import java.util.Map;

/**
 * Controller for Authentication APIs (OTP request and verification)
 */
@RestController
@RequestMapping("/api/auth")
@AllArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    private final AuthService authService;
    private final com.nevta.config.UserSessionRegistry sessionRegistry;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request, HttpSession session) {
        try {
            // Check if Admin
            if (authService.isAdmin(request.getEmail(), request.getMobileNumber())) {
                session.setAttribute("isAdmin", true);
                session.setAttribute("loggedInEmail", request.getEmail());
                return ResponseEntity.ok(Map.of("message", "Admin access granted", "redirect", "/admin/create-user"));
            }

            String loggedInName = authService.login(request.getEmail(), request.getMobileNumber());
            if (loggedInName != null) {
                // Register session for single-user login enforcement
                session.setAttribute("loggedInName", loggedInName);
                session.setAttribute("loggedInEmail", request.getEmail());
                sessionRegistry.registerSession(request.getEmail(), session);
                
                return ResponseEntity.ok(Map.of("message", "Login successful", "redirect", "/"));
            } else {
                return ResponseEntity.status(401).body(Map.of("error", "Invalid Email or Mobile Number."));
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "An unexpected error occurred."));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        String email = (String) session.getAttribute("loggedInEmail");
        if (email != null) {
            sessionRegistry.removeSession(email, session.getId());
        }
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "Logged out successfully", "redirect", "/login"));
    }

    @GetMapping("/logout")
    public String logoutGet(HttpSession session) {
        String email = (String) session.getAttribute("loggedInEmail");
        if (email != null) {
            sessionRegistry.removeSession(email, session.getId());
        }
        session.invalidate();
        return "redirect:/login";
    }

    @PostMapping("/request-otp")
    public ResponseEntity<?> requestOtp(@RequestBody LoginRequest request) {
        try {
            authService.requestOtp(request.getName(), request.getEmail(), request.getMobileNumber());
            return ResponseEntity.ok(Map.of("message", "OTP sent successfully to email and mobile"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "An unexpected error occurred."));
        }
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody VerifyOtpRequest request, HttpSession session) {
        String loggedInName = authService.verifyOtp(request.getEmail(), request.getOtp());
        if (loggedInName != null) {
            session.setAttribute("loggedInName", loggedInName);
            session.setAttribute("loggedInEmail", request.getEmail());
            sessionRegistry.registerSession(request.getEmail(), session);
            
            return ResponseEntity.ok(Map.of("message", "Login successful", "redirect", "/"));
        } else {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid or expired OTP"));
        }
    }
}
