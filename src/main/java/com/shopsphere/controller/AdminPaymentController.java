package com.shopsphere.controller;

import com.shopsphere.dto.responseDto.PaymentResponse;
import com.shopsphere.dto.responseDto.AdminPaymentResponse;
import com.shopsphere.entity.PaymentStatus;
import com.shopsphere.service.PaymentService;
import com.shopsphere.service.AdminPaymentService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/payments")
public class AdminPaymentController {

    private final PaymentService paymentService;
    private final AdminPaymentService adminPaymentService;

    public AdminPaymentController(
            PaymentService paymentService,
            AdminPaymentService adminPaymentService) {

        this.paymentService = paymentService;
        this.adminPaymentService = adminPaymentService;
    }

    // View all payments
    @GetMapping
    public ResponseEntity<Page<AdminPaymentResponse>> getAllPayments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);

        return ResponseEntity.ok(
                adminPaymentService.getAllPayments(pageable)
        );
    }

    // View payment by ID
    @GetMapping("/{paymentId}")
    public ResponseEntity<AdminPaymentResponse> getPaymentById(
            @PathVariable Long paymentId) {

        return ResponseEntity.ok(
                adminPaymentService.getPaymentById(paymentId)
        );
    }

    // Filter payments by status
    @GetMapping("/status/{status}")
    public ResponseEntity<Page<AdminPaymentResponse>> getPaymentsByStatus(
            @PathVariable PaymentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);

        return ResponseEntity.ok(
                adminPaymentService.getPaymentsByStatus(status, pageable)
        );
    }

    // Search payments
    @GetMapping("/search")
    public ResponseEntity<Page<AdminPaymentResponse>> searchPayments(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);

        return ResponseEntity.ok(
                adminPaymentService.searchPayments(keyword, pageable)
        );
    }

    // Collect COD payment
    @PatchMapping("/{paymentId}/collect")
    public ResponseEntity<PaymentResponse> markCodPaymentCollected(
            @PathVariable Long paymentId) {

        return ResponseEntity.ok(
                paymentService.markCodPaymentCollected(paymentId)
        );
    }

    @PatchMapping("/{paymentId}/refund")
    public ResponseEntity<AdminPaymentResponse> refundPayment(
            @PathVariable Long paymentId) {

        AdminPaymentResponse response =
                adminPaymentService.refundPayment(paymentId);

        return ResponseEntity.ok(response);
    }
}