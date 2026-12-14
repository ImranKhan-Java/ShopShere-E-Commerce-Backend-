package com.shopsphere.repository;

import com.shopsphere.entity.Product;
import com.shopsphere.entity.ProductApprovalStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :productId")
    Optional<Product> findByIdForUpdate(
            @Param("productId") Long productId
    );

    List<Product> findByStockLessThanEqual(Integer threshold);

    // Search products by name
    Page<Product> findByNameContainingIgnoreCase(
            String name, Pageable pageable);

    // Get products by active status
    Page<Product> findAllByActive(
            Boolean active, Pageable pageable);

    boolean existsByCategory_Id(Long categoryId);

    Page<Product> findAllBySeller_Id(
            Long sellerId, Pageable pageable);

    Optional<Product> findByIdAndSeller_Id(
            Long productId, Long sellerId);

    Page<Product> findAllByApprovalStatus(
            ProductApprovalStatus status, Pageable pageable);

    Page<Product> findAllByApprovalStatusAndActive(
            ProductApprovalStatus status,
            Boolean active,
            Pageable pageable);

    long countBySeller_Id(Long sellerId);

    long countBySeller_IdAndApprovalStatus(
            Long sellerId,
            ProductApprovalStatus approvalStatus
    );

}