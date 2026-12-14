package com.shopsphere.service;

import com.shopsphere.dto.requestDto.ReviewRequest;
import com.shopsphere.dto.responseDto.ProductRatingResponse;
import com.shopsphere.dto.responseDto.ReviewResponse;
import com.shopsphere.entity.Product;
import com.shopsphere.entity.ProductReview;
import com.shopsphere.entity.User;
import com.shopsphere.exception.ConflictException;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.ProductRepository;
import com.shopsphere.repository.ProductReviewRepository;
import com.shopsphere.repository.OrderItemRepository;
import com.shopsphere.repository.UserRepository;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductReviewService {

    private final ProductReviewRepository productReviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderItemRepository orderItemRepository;

    public ProductReviewService(
            ProductReviewRepository productReviewRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            OrderItemRepository orderItemRepository
    ) {
        this.productReviewRepository = productReviewRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Transactional
    public ReviewResponse addReview(String email, Long productId, ReviewRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        if (!orderItemRepository.hasUserPurchasedProduct(user.getId(), productId)) {
            throw new ConflictException("You can only review products you have purchased");
        }

        if (productReviewRepository.existsByUser_IdAndProduct_Id(user.getId(), productId)) {
            throw new ConflictException("You have already reviewed this product");
        }

        ProductReview review = new ProductReview();
        review.setUser(user);
        review.setProduct(product);
        review.setRating(request.getRating());
        review.setComment(request.getComment());


        ProductReview savedReview = productReviewRepository.save(review);

        ReviewResponse response = new ReviewResponse();
        response.setReviewId(savedReview.getId());
        response.setProductId(product.getId());
        response.setCustomerName(user.getName());
        response.setRating(savedReview.getRating());
        response.setComment(savedReview.getComment());

        return response;
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getProductReviews(Long productId) {

        // Step 1: Check whether product exists
        productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        // Step 2: Fetch all reviews belonging to this product
        List<ProductReview> reviews =
                productReviewRepository.findAllByProduct_Id(productId);

        // Step 3: Convert Entity into DTO
        return reviews.stream()
                .map(review -> {

                    ReviewResponse response = new ReviewResponse();

                    response.setReviewId(review.getId());
                    response.setProductId(productId);
                    response.setCustomerName(review.getUser().getName());
                    response.setRating(review.getRating());
                    response.setComment(review.getComment());

                    return response;
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProductRatingResponse getProductRating(Long productId) {

        // Step 1: Check whether product exists
        productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        // Step 2: Calculate average rating
        Double averageRating =
                productReviewRepository.findAverageRatingByProductId(productId);

        // Step 3: Count total reviews
        long totalReviews =
                productReviewRepository.countByProduct_Id(productId);

        // Step 4: Handle products without reviews
        if (averageRating == null) {
            averageRating = 0.0;
        }

        // Step 5: Create response DTO
        ProductRatingResponse response = new ProductRatingResponse();

        response.setProductId(productId);
        response.setAverageRating(averageRating);
        response.setTotalReviews(totalReviews);

        return response;
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getMyReviews(String email) {

        // Step 1: Find logged-in user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        // Step 2: Fetch reviews written by this user
        List<ProductReview> reviews =
                productReviewRepository.findAllByUser_Id(user.getId());

        // Step 3: Convert entities into DTOs
        return reviews.stream()
                .map(review -> {
                    ReviewResponse response = new ReviewResponse();

                    response.setReviewId(review.getId());
                    response.setProductId(review.getProduct().getId());
                    response.setCustomerName(user.getName());
                    response.setRating(review.getRating());
                    response.setComment(review.getComment());

                    return response;
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public ReviewResponse updateMyReview(
            String email,
            Long reviewId,
            ReviewRequest request
    ) {
        // Step 1: Find logged-in user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        // Step 2: Find review
        ProductReview review = productReviewRepository.findById(reviewId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Review not found"));

        // Step 3: Verify review ownership
        if (!review.getUser().getId().equals(user.getId())) {
            throw new ConflictException(
                    "You are not allowed to update this review"
            );
        }

        // Step 4: Update review details
        review.setRating(request.getRating());
        review.setComment(request.getComment());

        // Step 5: Save updated review
        ProductReview updatedReview =
                productReviewRepository.save(review);

        // Step 6: Convert entity into DTO
        ReviewResponse response = new ReviewResponse();
        response.setReviewId(updatedReview.getId());
        response.setProductId(updatedReview.getProduct().getId());
        response.setCustomerName(user.getName());
        response.setRating(updatedReview.getRating());
        response.setComment(updatedReview.getComment());

        return response;
    }

    @Transactional
    public void deleteMyReview(String email, Long reviewId) {

        // Step 1: Find logged-in user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        // Step 2: Find review
        ProductReview review = productReviewRepository.findById(reviewId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Review not found"));

        // Step 3: Verify ownership
        if (!review.getUser().getId().equals(user.getId())) {
            throw new ConflictException(
                    "You are not allowed to delete this review"
            );
        }

        // Step 4: Delete review
        productReviewRepository.delete(review);
    }
}