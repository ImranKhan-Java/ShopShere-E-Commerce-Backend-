package com.shopsphere.dto.responseDto;

import lombok.Data;

@Data
public class ProductRatingResponse {

    private Long productId;
    private Double averageRating;
    private Long totalReviews;
}