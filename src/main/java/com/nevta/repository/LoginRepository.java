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
    Optional<Login> findByEmail(String email);
    Optional<Login> findByMobileNumber(String mobileNumber);
    Optional<Login> findByName(String name);
    Optional<Login> findByEmailAndMobileNumber(String email, String mobileNumber);
    Optional<Login> findByEmailOrMobileNumber(String email, String mobileNumber);
}
