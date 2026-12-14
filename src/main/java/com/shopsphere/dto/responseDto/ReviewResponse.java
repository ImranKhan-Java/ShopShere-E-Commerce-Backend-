package com.shopsphere.dto.responseDto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReviewResponse {

    private Long reviewId;
    private Long productId;
    private String customerName;
    private Integer rating;
    private String comment;
}