package com.shopsphere.dto.responseDto;

import com.shopsphere.entity.PaymentMethod;
import com.shopsphere.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class AdminPaymentResponse {

    private Long paymentId;

    private Long orderId;

    private Long customerId;
    private String customerName;
    private String customerEmail;

    private BigDecimal amount;

    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;

    private String transactionReference;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}