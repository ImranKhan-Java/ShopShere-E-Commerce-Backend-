package com.shopsphere.repository;

import com.shopsphere.entity.SellerApplication;
import com.shopsphere.entity.SellerApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SellerApplicationRepository
        extends JpaRepository<SellerApplication, Long> {

    Optional<SellerApplication> findByUser_Id(Long userId);

    Page<SellerApplication> findAllByStatus(
            SellerApplicationStatus status,
            Pageable pageable
    );

    boolean existsByUser_Id(Long userId);
}