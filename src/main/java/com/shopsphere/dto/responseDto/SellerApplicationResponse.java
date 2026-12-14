package com.shopsphere.dto.responseDto;

import com.shopsphere.entity.SellerApplicationStatus;

import java.time.LocalDateTime;

public record SellerApplicationResponse(
        Long id,
        SellerApplicationStatus status,
        LocalDateTime appliedAt,
        LocalDateTime reviewedAt,
        String rejectionReason
) {
}