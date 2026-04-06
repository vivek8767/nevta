package com.nevta.controller;

import com.nevta.dto.PaymentFormDTO;
import com.nevta.entity.PaymentForm;
import com.nevta.service.PdfExportService;
import com.nevta.service.PaymentFormService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * REST Controller for Payment Form APIs
 */
@RestController
@RequestMapping("/api/payment-forms")
@AllArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class PaymentFormController {

    private final PaymentFormService paymentFormService;
    private final PdfExportService pdfExportService;

    /**
     * Save payment form (POST /api/payment-forms/save)
     */
    @PostMapping("/save")
    public ResponseEntity<?> savePaymentForm(@RequestBody PaymentFormDTO dto, HttpSession session) {
        try {
            // Automatically set the new Kiski Sadi field with logged in user's name
            String loggedInName = (String) session.getAttribute("loggedInName");
            if (loggedInName != null) {
                dto.setKiskiSadi(loggedInName);
            } else {
                dto.setKiskiSadi("Guest"); // Fallback if no session found
            }
            
            // Validate mobile number
            if (dto.getMobileNumber() == null || dto.getMobileNumber().length() != 10) {
                return ResponseEntity.badRequest().body(new ErrorResponse("Mobile number must be 10 digits"));
            }

            // Validate amount
            if (dto.getAmount() == null || dto.getAmount() <= 0) {
                return ResponseEntity.badRequest().body(new ErrorResponse("Amount must be greater than 0"));
            }

            PaymentForm savedForm = paymentFormService.savePaymentForm(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(new SuccessResponse("Form saved successfully", savedForm));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error saving form: " + e.getMessage()));
        }
    }

    /**
     * Get all payment forms (GET /api/payment-forms) - Filtered by collector from session
     */
    @GetMapping
    public ResponseEntity<?> getAllPaymentForms(HttpSession session) {
        try {
            String loggedInName = (String) session.getAttribute("loggedInName");
            if (loggedInName == null) return ResponseEntity.status(401).body(new ErrorResponse("Session Expired"));
            
            List<PaymentForm> forms = paymentFormService.getAllActiveForms(loggedInName);
            return ResponseEntity.ok(new SuccessResponse("Forms retrieved successfully", forms));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error retrieving forms: " + e.getMessage()));
        }
    }

    /**
     * Get deleted payment forms (GET /api/payment-forms/deleted) - Filtered by collector
     */
    @GetMapping("/deleted")
    public ResponseEntity<?> getDeletedPaymentForms(HttpSession session) {
        try {
            String loggedInName = (String) session.getAttribute("loggedInName");
            if (loggedInName == null) return ResponseEntity.status(401).body(new ErrorResponse("Session Expired"));

            List<PaymentForm> forms = paymentFormService.getAllDeletedForms(loggedInName);
            return ResponseEntity.ok(new SuccessResponse("Deleted forms retrieved successfully", forms));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error retrieving deleted forms: " + e.getMessage()));
        }
    }

    /**
     * Get payment form by ID (GET /api/payment-forms/{id})
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getPaymentFormById(@PathVariable @org.springframework.lang.NonNull Long id) {
        try {
            Optional<PaymentForm> form = paymentFormService.getPaymentFormById(id);
            if (form.isPresent()) {
                return ResponseEntity.ok(new SuccessResponse("Form retrieved successfully", form.get()));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Form not found with id: " + id));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error retrieving form: " + e.getMessage()));
        }
    }

    /**
     * Update payment form (PUT /api/payment-forms/{id})
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updatePaymentForm(@PathVariable @org.springframework.lang.NonNull Long id, @RequestBody PaymentFormDTO dto) {
        try {
            PaymentForm updatedForm = paymentFormService.updatePaymentForm(id, dto);
            return ResponseEntity.ok(new SuccessResponse("Form updated successfully", updatedForm));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error updating form: " + e.getMessage()));
        }
    }

    /**
     * Delete payment form (DELETE /api/payment-forms/{id})
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePaymentForm(@PathVariable @org.springframework.lang.NonNull Long id, @RequestParam(required = false) String reason) {
        try {
            if (reason == null || reason.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(new ErrorResponse("Deletion reason is mandatory"));
            }
            paymentFormService.deletePaymentForm(id, reason);
            return ResponseEntity.ok(new SuccessResponse("Form deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error deleting form: " + e.getMessage()));
        }
    }

    /**
     * Restore payment form (PUT /api/payment-forms/{id}/restore)
     */
    @PutMapping("/{id}/restore")
    public ResponseEntity<?> restorePaymentForm(@PathVariable @org.springframework.lang.NonNull Long id) {
        try {
            paymentFormService.restorePaymentForm(id);
            return ResponseEntity.ok(new SuccessResponse("Form restored successfully", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error restoring form: " + e.getMessage()));
        }
    }

    /**
     * Download PDF file (GET /api/payment-forms/download/pdf)
     */
    @GetMapping("/download/pdf")
    public ResponseEntity<byte[]> downloadPdf(@RequestParam(required = false, defaultValue = "active") String filter, HttpSession session) {
        try {
            List<PaymentForm> forms;
            String loggedInName = (String) session.getAttribute("loggedInName");
            if (loggedInName == null) return ResponseEntity.status(401).build();

            if ("deleted".equalsIgnoreCase(filter)) {
                forms = paymentFormService.getAllDeletedForms(loggedInName);
            } else {
                forms = paymentFormService.getAllActiveForms(loggedInName);
            }
            byte[] pdfData = pdfExportService.exportToPdf(forms, "deleted".equalsIgnoreCase(filter));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            String filename = "deleted".equalsIgnoreCase(filter) ? "deleted_records_" : "collection_report_";
            headers.setContentDispositionFormData("attachment", filename+ LocalDate.now() + ".pdf");

            return new ResponseEntity<>(pdfData, headers, HttpStatus.OK);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Health check endpoint (GET /api/payment-forms/health)
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(new SuccessResponse("Application is running", "OK"));
    }

    /**
     * Get UPI URL for payment (POST /api/payment-forms/generate-upi)
     */
    @PostMapping("/generate-upi")
    public ResponseEntity<?> generateUpiUrl(@RequestBody PaymentFormDTO dto) {
        try {
            String upiUrl = dto.generateUpiUrl();
            return ResponseEntity.ok(new SuccessResponse("UPI URL generated", new UpiResponse(upiUrl)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error generating UPI URL: " + e.getMessage()));
        }
    }

    // Inner classes for response handling
    @lombok.Data
    @lombok.AllArgsConstructor
    public static class SuccessResponse {
        private String message;
        private Object data;
    }

    @lombok.Data
    @lombok.NoArgsConstructor
    public static class ErrorResponse {
        private String message;
        private String error = "Error";

        public ErrorResponse(String message) {
            this.message = message;
            this.error = "Error";
        }

        public ErrorResponse(String message, String error) {
            this.message = message;
            this.error = error;
        }
    }

    @lombok.Data
    @lombok.AllArgsConstructor
    public static class UpiResponse {
        private String upiUrl;
    }
}

