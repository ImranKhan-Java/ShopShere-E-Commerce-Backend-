package com.shopsphere.repository;

import com.shopsphere.entity.CouponUsage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CouponUsageRepository extends JpaRepository<CouponUsage, Long> {

    boolean existsByCoupon_IdAndUser_Id(Long couponId, Long userId);
}