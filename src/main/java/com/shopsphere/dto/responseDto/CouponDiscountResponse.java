package com.shopsphere.dto.responseDto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CouponDiscountResponse {

    private String couponCode;

    private BigDecimal orderAmount;

    private BigDecimal discountAmount;

    private BigDecimal finalAmount;
}