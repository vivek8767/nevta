package com.nevta.service;

import com.nevta.dto.PaymentFormDTO;
import com.nevta.entity.PaymentForm;
import com.nevta.repository.PaymentFormRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing payment forms
 */
@Service
@AllArgsConstructor
@Slf4j
public class PaymentFormService {

    private static final String UPLOAD_DIR = "src/main/resources/static/receipts/";
    private final PaymentFormRepository paymentFormRepository;

    /**
     * Save a new payment form
     */
    public PaymentForm savePaymentForm(PaymentFormDTO dto) {
        PaymentForm paymentForm = new PaymentForm();
        paymentForm.setDate(dto.getDate());
        paymentForm.setName(dto.getName());
        paymentForm.setAmount(dto.getAmount());
        paymentForm.setAddress(dto.getAddress());
        paymentForm.setMobileNumber(dto.getMobileNumber());
        paymentForm.setRelation(dto.getRelation());
        paymentForm.setKiskiSadi(dto.getKiskiSadi());

        // Handle Image Storage (Base64 to File)
        if (dto.getReceiptImage() != null && dto.getReceiptImage().startsWith("data:image")) {
            String filename = saveImageToFile(dto.getReceiptImage());
            paymentForm.setReceiptImage(filename);
        } else {
            paymentForm.setReceiptImage(dto.getReceiptImage());
        }

        paymentForm.setPaymentMethod(dto.getPaymentMethod() != null ? dto.getPaymentMethod().toUpperCase() : "CASH");

        return paymentFormRepository.save(paymentForm);
    }

    /**
     * Get all active payment forms (for Dashboard filtered by collector)
     */
    public List<PaymentForm> getAllActiveForms(String kiskiSadi) {
        return paymentFormRepository.findAllActiveByKiskiSadi(PaymentForm.ActiveStatus.Y, kiskiSadi);
    }

    /**
     * Get all deleted payment forms (for Deleted Dashboard filtered by collector)
     */
    public List<PaymentForm> getAllDeletedForms(String kiskiSadi) {
        return paymentFormRepository.findAllDeletedByKiskiSadi(PaymentForm.ActiveStatus.N, kiskiSadi);
    }

    /**
     * Get all payment forms including deleted (for Excel)
     */
    public List<PaymentForm> getAllForms() {
        return paymentFormRepository.findAll();
    }

    /**
     * Get all payment forms (deprecated/legacy) - now filtered by collector
     */
    public List<PaymentForm> getAllPaymentForms(String kiskiSadi) {
        return getAllActiveForms(kiskiSadi);
    }

    /**
     * Get payment form by ID
     */
    public Optional<PaymentForm> getPaymentFormById(@org.springframework.lang.NonNull Long id) {
        return paymentFormRepository.findById(id);
    }

    /**
     * Get payment forms by date
     */
    public List<PaymentForm> getPaymentFormsByDate(LocalDate date) {
        return paymentFormRepository.findByDate(date);
    }

    /**
     * Get payment forms by name
     */
    public List<PaymentForm> getPaymentFormsByName(String name) {
        return paymentFormRepository.findByNameContainingIgnoreCase(name);
    }

    /**
     * Delete payment form by ID
     */
    public void deletePaymentForm(@org.springframework.lang.NonNull Long id, String reason) {
        Optional<PaymentForm> existing = paymentFormRepository.findById(id);
        if (existing.isPresent()) {
            PaymentForm form = existing.get();
            form.setActiveStatus(PaymentForm.ActiveStatus.N);
            form.setDeleteReason(reason);
            paymentFormRepository.save(form);
        } else {
            throw new RuntimeException("Payment form not found with id: " + id);
        }
    }

    /**
     * Restore payment form by ID
     */
    public void restorePaymentForm(@org.springframework.lang.NonNull Long id) {
        Optional<PaymentForm> existing = paymentFormRepository.findById(id);
        if (existing.isPresent()) {
            PaymentForm paymentForm = existing.get();
            paymentForm.setActiveStatus(PaymentForm.ActiveStatus.Y);
            paymentFormRepository.save(paymentForm);
        } else {
            throw new RuntimeException("Payment form not found with id: " + id);
        }
    }

    /**
     * Update payment form
     */
    public PaymentForm updatePaymentForm(@org.springframework.lang.NonNull Long id, PaymentFormDTO dto) {
        Optional<PaymentForm> existing = paymentFormRepository.findById(id);
        if (existing.isPresent()) {
            PaymentForm paymentForm = existing.get();
            paymentForm.setDate(dto.getDate());
            paymentForm.setName(dto.getName());
            paymentForm.setAmount(dto.getAmount());
            paymentForm.setAddress(dto.getAddress());
            paymentForm.setMobileNumber(dto.getMobileNumber());
            paymentForm.setRelation(dto.getRelation());
            paymentForm.setKiskiSadi(dto.getKiskiSadi());

            // Handle Image Storage (Base64 to File)
            if (dto.getReceiptImage() != null && dto.getReceiptImage().startsWith("data:image")) {
                String filename = saveImageToFile(dto.getReceiptImage());
                paymentForm.setReceiptImage(filename);
            } else {
                paymentForm.setReceiptImage(dto.getReceiptImage());
            }

            paymentForm.setPaymentMethod(dto.getPaymentMethod() != null ? dto.getPaymentMethod().toUpperCase() : "CASH");

            return paymentFormRepository.save(paymentForm);
        }
        throw new RuntimeException("Payment form not found with id: " + id);
    }

    /**
     * Helper to save Base64 image to physical file
     */
    private String saveImageToFile(String base64Data) {
        try {
            // Create directory if not exists
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Extract base64 part
            String base64Image = base64Data.split(",")[1];
            byte[] imageBytes = Base64.getDecoder().decode(base64Image);

            // Generate unique filename
            String filename = "receipt_" + UUID.randomUUID().toString() + ".png";
            Path filePath = uploadPath.resolve(filename);

            // Write to resources/static (for persistence across builds)
            Files.write(filePath, imageBytes);

            // Also write to target/classes/static (for immediate availability)
            try {
                Path targetPath = Paths.get("target/classes/static/receipts/").resolve(filename);
                if (!Files.exists(targetPath.getParent())) {
                    Files.createDirectories(targetPath.getParent());
                }
                Files.write(targetPath, imageBytes);
            } catch (Exception e) {
                log.warn("Secondary save to target failed (usually okay in tests or if target doesn't exist yet): "
                        + e.getMessage());
            }

            return filename;
        } catch (IOException e) {
            log.error("Failed to save image to file", e);
            return null;
        }
    }
}
