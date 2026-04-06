package com.nevta.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Data Transfer Object for PaymentForm
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentFormDTO {

    private Long id;
    private LocalDate date;
    private String name;
    private Double amount;
    private String address;
    private String mobileNumber;
    private String relation;
    private String kiskiSadi;
    private String receiptImage; // Base64 Image Data
    private String paymentMethod; // Cash or Online

    @Builder.Default
    private String upiId = "876784154@ybl"; // Default UPI ID

    @Builder.Default
    private String payeeName = "vivek ramesh gupta";    // Default payee name

    // ✅ Business Method
    public Double getTotalAmount() {
        return amount;
    }

    // ✅ UPI URL Generator
    public String generateUpiUrl() {
        String formattedAmount = String.format("%.2f", getTotalAmount());
        return String.format("upi://pay?pa=%s&pn=%s&am=%s&cu=INR",
                upiId, payeeName.replaceAll("\\s+", ""), formattedAmount);
    }
}