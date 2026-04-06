package com.nevta.repository;

import com.nevta.entity.PaymentForm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

/**
 * Repository for PaymentForm entity
 */
@Repository
public interface PaymentFormRepository extends JpaRepository<PaymentForm, Long> {

    /**
     * Find all payment forms by date
     */
    List<PaymentForm> findByDate(LocalDate date);

    /**
     * Find all payment forms by name
     */
    List<PaymentForm> findByNameContainingIgnoreCase(String name);

    /**
     * Find all payment forms by mobile number
     */
    PaymentForm findByMobileNumber(String mobileNumber);

    /**
     * Find all active payment forms (Status 'Y' or NULL)
     */
    @org.springframework.data.jpa.repository.Query("SELECT p FROM PaymentForm p WHERE p.activeStatus IS NULL OR p.activeStatus = :status")
    List<PaymentForm> findAllActive(@Param("status") PaymentForm.ActiveStatus status);

    /**
     * Find all deleted payment forms (Status strictly 'N')
     */
    @org.springframework.data.jpa.repository.Query("SELECT p FROM PaymentForm p WHERE p.activeStatus = :status")
    List<PaymentForm> findAllDeleted(@Param("status") PaymentForm.ActiveStatus status);

    /**
     * Find all active payment forms by Kiski Sadi
     */
    @org.springframework.data.jpa.repository.Query("SELECT p FROM PaymentForm p WHERE (p.activeStatus IS NULL OR p.activeStatus = :status) AND p.kiskiSadi = :kiskiSadi")
    List<PaymentForm> findAllActiveByKiskiSadi(@Param("status") PaymentForm.ActiveStatus status, @Param("kiskiSadi") String kiskiSadi);

    /**
     * Find all deleted payment forms by Kiski Sadi
     */
    @org.springframework.data.jpa.repository.Query("SELECT p FROM PaymentForm p WHERE p.activeStatus = :status AND p.kiskiSadi = :kiskiSadi")
    List<PaymentForm> findAllDeletedByKiskiSadi(@Param("status") PaymentForm.ActiveStatus status, @Param("kiskiSadi") String kiskiSadi);
}

