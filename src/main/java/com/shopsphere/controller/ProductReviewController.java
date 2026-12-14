package com.shopsphere.controller;

import com.shopsphere.dto.requestDto.ReviewRequest;
import com.shopsphere.dto.responseDto.ProductRatingResponse;
import com.shopsphere.dto.responseDto.ReviewResponse;
import com.shopsphere.service.ProductReviewService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductReviewController {

    private final ProductReviewService productReviewService;

    public ProductReviewController(ProductReviewService productReviewService) {
        this.productReviewService = productReviewService;
    }

    @PostMapping("/{productId}/reviews")
    public ResponseEntity<ReviewResponse> addReview(
            @PathVariable Long productId,
            @Valid @RequestBody ReviewRequest request,
            Authentication authentication
    ) {
        String email = authentication.getName();

        ReviewResponse response = productReviewService.addReview(email, productId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{productId}/reviews")
    public ResponseEntity<List<ReviewResponse>> getProductReviews(
            @PathVariable Long productId
    ) {

        List<ReviewResponse> reviews =
                productReviewService.getProductReviews(productId);

        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/{productId}/rating")
    public ResponseEntity<ProductRatingResponse> getProductRating(
            @PathVariable Long productId
    ) {

        ProductRatingResponse response =
                productReviewService.getProductRating(productId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-reviews")
    public ResponseEntity<List<ReviewResponse>> getMyReviews(
            Authentication authentication
    ) {
        String email = authentication.getName();

        List<ReviewResponse> reviews =
                productReviewService.getMyReviews(email);

        return ResponseEntity.ok(reviews);
    }

    @PutMapping("/{productId}/reviews/{reviewId}")
    public ResponseEntity<ReviewResponse> updateMyReview(
            @PathVariable Long productId,
            @PathVariable Long reviewId,
            @Valid @RequestBody ReviewRequest request,
            Authentication authentication
    ) {
        String email = authentication.getName();

        ReviewResponse response =
                productReviewService.updateMyReview(email, reviewId, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{productId}/reviews/{reviewId}")
    public ResponseEntity<Void> deleteMyReview(
            @PathVariable Long productId,
            @PathVariable Long reviewId,
            Authentication authentication
    ) {
        String email = authentication.getName();

        productReviewService.deleteMyReview(email, reviewId);

        return ResponseEntity.noContent().build();
    }
}