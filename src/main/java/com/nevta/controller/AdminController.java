package com.nevta.controller;

import com.nevta.entity.Login;
import com.nevta.repository.LoginRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@Controller
@RequestMapping("/admin")
@AllArgsConstructor
public class AdminController {

    private final LoginRepository loginRepository;

    @GetMapping("/create-user")
    public String createUserPage() {
        return "create-user";
    }

    @PostMapping("/api/create-user")
    @ResponseBody
    public ResponseEntity<?> createUser(@RequestBody Map<String, String> request) {
        try {
            String name = request.get("name");
            String email = request.get("email");
            String mobileNumber = request.get("mobileNumber");

            if (loginRepository.findByEmail(email).isPresent()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email already exists"));
            }

            Login newUser = new Login();
            newUser.setName(name);
            newUser.setEmail(email);
            newUser.setMobileNumber(mobileNumber);
            newUser.setVerified(true); // Admin created users are verified by default
            
            loginRepository.save(newUser);

            return ResponseEntity.ok(Map.of("message", "User created successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Error creating user"));
        }
    }
}
