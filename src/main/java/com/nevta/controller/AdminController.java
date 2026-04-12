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
    public ResponseEntity<?> createUser(
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam("mobileNumber") String mobileNumber,
            @RequestParam(value = "qrCode", required = false) org.springframework.web.multipart.MultipartFile qrCode) {
        try {
            if (loginRepository.findByEmailIgnoreCase(email).isPresent()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email already exists"));
            }

            Login newUser = new Login();
            newUser.setName(name);
            newUser.setEmail(email);
            newUser.setMobileNumber(mobileNumber);
            newUser.setVerified(true); // Admin created users are verified by default

            if (qrCode != null && !qrCode.isEmpty()) {
                if (qrCode.getSize() > 2 * 1024 * 1024) {
                    return ResponseEntity.badRequest().body(Map.of("error", "QR Code image size must be less than 2MB"));
                }
                
                String contentType = qrCode.getContentType();
                if (contentType == null || (!contentType.equals("image/jpeg") && !contentType.equals("image/png"))) {
                    return ResponseEntity.badRequest().body(Map.of("error", "Only JPG and PNG images are allowed for QR Code"));
                }

                String uploadDir = "uploads/qr-codes/";
                java.nio.file.Path uploadPath = java.nio.file.Paths.get(uploadDir);
                if (!java.nio.file.Files.exists(uploadPath)) {
                    java.nio.file.Files.createDirectories(uploadPath);
                }

                String originalFilename = qrCode.getOriginalFilename();
                String fileExtension = "";
                if (originalFilename != null && originalFilename.contains(".")) {
                    fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
                }
                String newFilename = java.util.UUID.randomUUID().toString() + fileExtension;
                
                java.nio.file.Path filePath = uploadPath.resolve(newFilename).toAbsolutePath();
                qrCode.transferTo(filePath.toFile());
                
                newUser.setQrCode("/uploads/qr-codes/" + newFilename);
            }
            
            loginRepository.save(newUser);

            return ResponseEntity.ok(Map.of("message", "User created successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "Error creating user"));
        }
    }
}
