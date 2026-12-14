package com.shopsphere.service;

import com.shopsphere.dto.requestDto.CreateCouponRequest;
import com.shopsphere.dto.responseDto.CouponResponse;
import com.shopsphere.entity.Coupon;
import com.shopsphere.entity.CouponType;
import com.shopsphere.entity.CouponUsage;
import com.shopsphere.exception.BadRequestException;
import com.shopsphere.exception.ConflictException;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shopsphere.dto.responseDto.CouponDiscountResponse;
import com.shopsphere.repository.CouponUsageRepository;
import com.shopsphere.entity.User;
import com.shopsphere.repository.UserRepository;

import java.math.RoundingMode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;
    private final CouponUsageRepository couponUsageRepository;
    private final UserRepository userRepository;

    @Transactional
    public CouponResponse createCoupon(CreateCouponRequest request) {

        String code = request.getCode().trim().toUpperCase(Locale.ROOT);

        if (couponRepository.existsByCodeIgnoreCase(code)) {
            throw new ConflictException("Coupon code already exists");
        }

        if (request.getCouponType() == CouponType.PERCENTAGE
                && request.getDiscountValue().compareTo(new BigDecimal("100")) > 0) {
            throw new BadRequestException(
                    "Percentage discount cannot exceed 100"
            );
        }

        if (request.getExpiresAt() != null
                && !request.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new BadRequestException(
                    "Coupon expiry date must be in the future"
            );
        }

        Coupon coupon = new Coupon();

        coupon.setCode(code);
        coupon.setCouponType(request.getCouponType());
        coupon.setDiscountValue(request.getDiscountValue());

        coupon.setMinOrderAmount(
                request.getMinOrderAmount() != null
                        ? request.getMinOrderAmount()
                        : BigDecimal.ZERO
        );

        coupon.setMaxDiscountAmount(request.getMaxDiscountAmount());
        coupon.setExpiresAt(request.getExpiresAt());
        coupon.setUsageLimit(request.getUsageLimit());
        coupon.setUsageCount(0);
        coupon.setActive(true);

        Coupon savedCoupon = couponRepository.save(coupon);

        return mapToResponse(savedCoupon);
    }

    @Transactional(readOnly = true)
    public List<CouponResponse> getAllCoupons() {

        return couponRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CouponDiscountResponse validateCoupon(
            String code,
            BigDecimal orderAmount,
            String email) {

        // Validate order amount
        if (orderAmount == null || orderAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Invalid order amount");
        }

        // Find coupon
        Coupon coupon = couponRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new BadRequestException("Invalid coupon code"));

        // Check whether coupon is active
        if (!Boolean.TRUE.equals(coupon.getActive())) {
            throw new BadRequestException("Coupon is inactive");
        }

        // Check expiry
        if (coupon.getExpiresAt() != null
                && !coupon.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new BadRequestException("Coupon has expired");
        }

        // Check minimum order amount
        if (orderAmount.compareTo(coupon.getMinOrderAmount()) < 0) {
            throw new BadRequestException(
                    "Minimum order amount is " + coupon.getMinOrderAmount()
            );
        }

        // Check global usage limit
        if (coupon.getUsageLimit() != null
                && coupon.getUsageCount() >= coupon.getUsageLimit()) {
            throw new BadRequestException("Coupon usage limit reached");
        }

        // Find authenticated customer
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Check whether customer has already used this coupon
        if (couponUsageRepository.existsByCoupon_IdAndUser_Id(
                coupon.getId(), user.getId())) {
            throw new BadRequestException("You have already used this coupon");
        }

        // Calculate discount
        BigDecimal discount;

        if (coupon.getCouponType() == CouponType.PERCENTAGE) {

            discount = orderAmount
                    .multiply(coupon.getDiscountValue())
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

            // Apply maximum discount limit
            if (coupon.getMaxDiscountAmount() != null
                    && discount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
                discount = coupon.getMaxDiscountAmount();
            }

        } else {

            // Fixed discount
            discount = coupon.getDiscountValue();
        }

        // Discount cannot exceed order amount
        if (discount.compareTo(orderAmount) > 0) {
            discount = orderAmount;
        }

        BigDecimal finalAmount = orderAmount.subtract(discount);

        // Prepare response
        CouponDiscountResponse response = new CouponDiscountResponse();

        response.setCouponCode(coupon.getCode());
        response.setOrderAmount(orderAmount);
        response.setDiscountAmount(discount);
        response.setFinalAmount(finalAmount);

        return response;
    }

    @Transactional
    public CouponDiscountResponse applyCouponForCheckout(
            String code,
            BigDecimal orderAmount,
            User user) {

        if (code == null || code.isBlank()) {
            throw new BadRequestException("Coupon code is required");
        }

        if (orderAmount == null || orderAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Invalid order amount");
        }

        Coupon coupon = couponRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new BadRequestException("Invalid coupon code"));

        // Lock coupon to prevent concurrent usage-limit violations
        coupon = couponRepository.findByIdForUpdate(coupon.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found"));

        if (!Boolean.TRUE.equals(coupon.getActive())) {
            throw new BadRequestException("Coupon is inactive");
        }

        if (coupon.getExpiresAt() != null
                && !coupon.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new BadRequestException("Coupon has expired");
        }

        if (orderAmount.compareTo(coupon.getMinOrderAmount()) < 0) {
            throw new BadRequestException(
                    "Minimum order amount is " + coupon.getMinOrderAmount()
            );
        }

        if (coupon.getUsageLimit() != null
                && coupon.getUsageCount() >= coupon.getUsageLimit()) {
            throw new BadRequestException("Coupon usage limit reached");
        }

        if (couponUsageRepository.existsByCoupon_IdAndUser_Id(
                coupon.getId(), user.getId())) {
            throw new ConflictException("You have already used this coupon");
        }

        // Calculate discount
        BigDecimal discount;

        if (coupon.getCouponType() == CouponType.PERCENTAGE) {

            discount = orderAmount
                    .multiply(coupon.getDiscountValue())
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

            if (coupon.getMaxDiscountAmount() != null
                    && discount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
                discount = coupon.getMaxDiscountAmount();
            }

        } else {
            discount = coupon.getDiscountValue();
        }

        if (discount.compareTo(orderAmount) > 0) {
            discount = orderAmount;
        }

        // Increment global usage count
        coupon.setUsageCount(coupon.getUsageCount() + 1);
        couponRepository.save(coupon);

        // Record customer usage
        CouponUsage usage = new CouponUsage();
        usage.setCoupon(coupon);
        usage.setUser(user);
        usage.setUsedAt(LocalDateTime.now());

        couponUsageRepository.save(usage);

        // Prepare response
        CouponDiscountResponse response = new CouponDiscountResponse();

        response.setCouponCode(coupon.getCode());
        response.setOrderAmount(orderAmount);
        response.setDiscountAmount(discount);
        response.setFinalAmount(orderAmount.subtract(discount));

        return response;
    }

    private CouponResponse mapToResponse(Coupon coupon) {

        CouponResponse response = new CouponResponse();

        response.setId(coupon.getId());
        response.setCode(coupon.getCode());
        response.setCouponType(coupon.getCouponType());
        response.setDiscountValue(coupon.getDiscountValue());
        response.setMinOrderAmount(coupon.getMinOrderAmount());
        response.setMaxDiscountAmount(coupon.getMaxDiscountAmount());
        response.setExpiresAt(coupon.getExpiresAt());
        response.setUsageLimit(coupon.getUsageLimit());
        response.setUsageCount(coupon.getUsageCount());
        response.setActive(coupon.getActive());

        return response;
    }
}