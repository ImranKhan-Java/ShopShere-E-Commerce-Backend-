package com.shopsphere.dto.requestDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectSellerApplicationRequest(

        @NotBlank(message = "Rejection reason is required")
        @Size(max = 500, message = "Reason cannot exceed 500 characters")
        String reason

) {
}