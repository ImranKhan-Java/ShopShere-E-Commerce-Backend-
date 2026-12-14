package com.shopsphere.dto.responseDto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class SellerProfileResponse {

    private Long profileId;

    private Long sellerId;

    private String sellerName;

    private String email;

    private String businessName;

    private String phone;

    private String addressLine1;

    private String addressLine2;

    private String city;

    private String state;

    private String postalCode;

    private String country;

    private String description;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}