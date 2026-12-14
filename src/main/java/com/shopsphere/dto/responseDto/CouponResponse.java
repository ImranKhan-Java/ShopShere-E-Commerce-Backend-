package com.shopsphere.dto.responseDto;

import com.shopsphere.entity.CouponType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class CouponResponse {

    private Long id;
    private String code;
    private CouponType couponType;
    private BigDecimal discountValue;
    private BigDecimal minOrderAmount;
    private BigDecimal maxDiscountAmount;
    private LocalDateTime expiresAt;
    private Integer usageLimit;
    private Integer usageCount;
    private Boolean active;
}