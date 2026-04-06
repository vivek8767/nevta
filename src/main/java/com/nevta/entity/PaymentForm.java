package com.nevta.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLDelete;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity for Payment Form
 */
@Entity
@Table(name = "payment_forms")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentForm {
    
    public enum ActiveStatus {
        Y, N
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private Double amount;

    @Column(columnDefinition = "TEXT")
    private String address;

    @Column(nullable = false, length = 10)
    private String mobileNumber;

    @Column(nullable = false, length = 100)
    private String relation;

    @Column(nullable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime updatedAt;
    
    @Column(name = "active_status", length = 1, columnDefinition = "char(1) default 'Y'")
    @Enumerated(EnumType.STRING)
    private ActiveStatus activeStatus = ActiveStatus.Y;

    @Lob
    @Column(name = "receipt_image", columnDefinition = "LONGTEXT")
    private String receiptImage;

    @Column(name = "kiski_sadi", length = 100)
    private String kiskiSadi;

    @Column(name = "payment_method", length = 20)
    private String paymentMethod; // Cash or Online

    @Column(name = "delete_reason", columnDefinition = "TEXT")
    private String deleteReason;

    // ✅ Business Method
    public Double getTotalAmount() {
        return amount;
    }

    // ✅ Lifecycle Methods
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}