package com.nevta.service;

import com.nevta.entity.Login;
import com.nevta.repository.AdminRepository;
import com.nevta.repository.LoginRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

/**
 * Service for Authentication and OTP management
 */
@Service
@Slf4j
public class AuthService {

    private final LoginRepository loginRepository;
    private final AdminRepository adminRepository;
    private final JavaMailSender mailSender;
    private final RestTemplate restTemplate;

    @Value("${msg91.authkey}")
    private String msg91AuthKey;

    @Value("${msg91.template.id}")
    private String msg91TemplateId;

    @Value("${msg91.api.url}")
    private String msg91ApiUrl;

    public AuthService(LoginRepository loginRepository, AdminRepository adminRepository, JavaMailSender mailSender, RestTemplate restTemplate) {
        this.loginRepository = loginRepository;
        this.adminRepository = adminRepository;
        this.mailSender = mailSender;
        this.restTemplate = restTemplate;
    }

    /**
     * Check if the credentials correspond to an Admin
     */
    public boolean isAdmin(String email, String mobileNumber) {
        return adminRepository.findByEmailIgnoreCaseAndMobileNumber(email, mobileNumber).isPresent();
    }

    /**
     * Login with Email and Mobile Number (No OTP)
     */
    public String login(String email, String mobileNumber) {
        Optional<Login> existing = loginRepository.findByEmailIgnoreCaseAndMobileNumber(email, mobileNumber);
        
        if (existing.isPresent()) {
            Login user = existing.get();
            user.setVerified(true);
            user.setOtp(null);
            user.setOtpExpiry(null);
            loginRepository.save(user);
            log.info("Login successful for email: {}", email);
            return user.getName();
        }
        
        log.warn("Login failed for email: {} and mobile: {}", email, mobileNumber);
        return null;
    }

    /**
     * Generate and send OTP to Email and Mobile
     */
    public void requestOtp(String name, String email, String mobileNumber) {
        Optional<Login> existing = loginRepository.findByEmailIgnoreCaseAndMobileNumber(email, mobileNumber);
        
        if (existing.isEmpty()) {
            throw new RuntimeException("No account found with matching Email and Mobile Number.");
        }

        Login user = existing.get();

        String otp = String.format("%06d", new Random().nextInt(1000000));
        user.setOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(10));
        user.setVerified(false);
        
        loginRepository.save(user);

        sendOtpToEmail(email, otp);
        sendOtpToMobile(mobileNumber, otp);
    }

    /**
     * Verify OTP
     */
    public String verifyOtp(String email, String otp) {
        Optional<Login> userOpt = loginRepository.findByEmailIgnoreCase(email);
        if (userOpt.isPresent()) {
            Login user = userOpt.get();
            if (user.getOtp() != null && user.getOtp().equals(otp) && 
                user.getOtpExpiry().isAfter(LocalDateTime.now())) {
                user.setVerified(true);
                user.setOtp(null); // Clear OTP after success
                loginRepository.save(user);
                return user.getName();
            }
        }
        return null;
    }

    private void sendOtpToEmail(String email, String otp) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Nevta Portal Login OTP");
            message.setText("Your One-Time Password for Nevta Portal is: " + otp + "\nValid for 10 minutes.");
            mailSender.send(message);
            log.info("OTP sent to email: {}", email);
        } catch (Exception e) {
            log.error("Failed to send email OTP", e);
        }
    }

    private void sendOtpToMobile(String mobileNumber, String otp) {
        // Real MSG91 API call
        try {
            String url = String.format("%s?template_id=%s&mobile=91%s&authkey=%s&otp=%s", 
                                       msg91ApiUrl, msg91TemplateId, mobileNumber, msg91AuthKey, otp);
            
            log.info("Sending OTP via MSG91 to: {}", mobileNumber);
            String response = restTemplate.getForObject(url, String.class);
            log.info("MSG91 Response: {}", response);
            
        } catch (Exception e) {
            log.error("Failed to send SMS OTP via MSG91", e);
            // Fallback: log to console as well for debugging
            log.info("************************************************");
            log.info("FALLBACK SMS OTP for {}: {}", mobileNumber, otp);
            log.info("************************************************");
        }
    }
}
