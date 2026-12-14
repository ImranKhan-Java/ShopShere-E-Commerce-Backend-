package com.shopsphere.controller;

import com.shopsphere.dto.requestDto.PaymentRequest;
import com.shopsphere.dto.responseDto.PaymentResponse;
import com.shopsphere.service.PaymentService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@SecurityRequirement(name = "bearerAuth")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // Initiate payment
    @PostMapping
    public ResponseEntity<PaymentResponse> initiatePayment(
            Authentication authentication,
            @Valid @RequestBody PaymentRequest request) {

        PaymentResponse response = paymentService.initiatePayment(
                authentication.getName(),
                request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get payment details by order ID
    @GetMapping("/orders/{orderId}")
    public ResponseEntity<PaymentResponse> getPaymentByOrder(
            Authentication authentication,
            @PathVariable Long orderId) {

        PaymentResponse response = paymentService.getPaymentByOrder(
                orderId,
                authentication.getName()
        );

        return ResponseEntity.ok(response);
    }
}