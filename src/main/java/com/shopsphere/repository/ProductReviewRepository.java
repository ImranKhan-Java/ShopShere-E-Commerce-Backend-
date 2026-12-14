package com.shopsphere.repository;

import com.shopsphere.entity.ProductReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductReviewRepository extends JpaRepository<ProductReview, Long> {

    boolean existsByUser_IdAndProduct_Id(Long userId, Long productId);

    Optional<ProductReview> findByUser_IdAndProduct_Id(Long userId, Long productId);

    List<ProductReview> findAllByProduct_Id(Long productId);

    @Query("SELECT AVG(r.rating) FROM ProductReview r WHERE r.product.id = :productId")
    Double findAverageRatingByProductId(@Param("productId") Long productId);

    long countByProduct_Id(Long productId);

    List<ProductReview> findAllByUser_Id(Long userId);

}