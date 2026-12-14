package com.shopsphere.dto.responseDto;

import com.shopsphere.entity.SellerApplicationStatus;

import java.time.LocalDateTime;

public record AdminSellerApplicationResponse(
        Long applicationId,
        Long userId,
        String name,
        String email,
        SellerApplicationStatus status,
        LocalDateTime appliedAt,
        LocalDateTime reviewedAt,
        String rejectionReason
) {
}