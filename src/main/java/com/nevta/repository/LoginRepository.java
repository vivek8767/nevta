package com.nevta.repository;

import com.nevta.entity.Login;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Repository for Login entity
 */
@Repository
public interface LoginRepository extends JpaRepository<Login, Long> {
    Optional<Login> findByEmailIgnoreCase(String email);
    Optional<Login> findByMobileNumber(String mobileNumber);
    Optional<Login> findByName(String name);
    Optional<Login> findByEmailIgnoreCaseAndMobileNumber(String email, String mobileNumber);
    Optional<Login> findByEmailIgnoreCaseOrMobileNumber(String email, String mobileNumber);
}
