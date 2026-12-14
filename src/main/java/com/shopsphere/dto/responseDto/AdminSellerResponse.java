package com.shopsphere.dto.responseDto;

import com.shopsphere.entity.Role;

public record AdminSellerResponse(
        Long id,
        String name,
        String email,
        Role role,
        Boolean active
) {
}