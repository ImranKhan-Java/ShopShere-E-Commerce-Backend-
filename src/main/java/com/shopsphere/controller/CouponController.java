package com.shopsphere.controller;

import com.shopsphere.dto.responseDto.CouponDiscountResponse;
import com.shopsphere.service.CouponService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/coupons")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
@Validated
public class CouponController {

    private final CouponService couponService;

    @PostMapping("/validate")
    public ResponseEntity<CouponDiscountResponse> validateCoupon(
            @RequestParam @NotBlank String code,
            @RequestParam @NotNull @DecimalMin("0.01") BigDecimal orderAmount,
            Authentication authentication) {

        CouponDiscountResponse response = couponService.validateCoupon(
                code,
                orderAmount,
                authentication.getName()
        );

        return ResponseEntity.ok(response);
    }
}