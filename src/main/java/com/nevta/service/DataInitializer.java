package com.nevta.service;

import com.nevta.entity.Admin;
import com.nevta.repository.AdminRepository;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class DataInitializer {

    private final AdminRepository adminRepository;

    @PostConstruct
    public void init() {
        if (adminRepository.count() == 0) {
            Admin admin = new Admin();
            admin.setEmail("admin@nevta.com");
            admin.setMobileNumber("1234567890");
            adminRepository.save(admin);
            log.info("Initial admin created: admin@nevta.com / 1234567890");
        }
    }
}
