package com.shopsphere.service;

import com.shopsphere.dto.requestDto.WishlistRequest;
import com.shopsphere.dto.responseDto.WishlistResponse;
import com.shopsphere.entity.Product;
import com.shopsphere.entity.User;
import com.shopsphere.entity.Wishlist;
import com.shopsphere.exception.ConflictException;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.ProductRepository;
import com.shopsphere.repository.UserRepository;
import com.shopsphere.repository.WishlistRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public WishlistService(
            WishlistRepository wishlistRepository,
            UserRepository userRepository,
            ProductRepository productRepository) {

        this.wishlistRepository = wishlistRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    // ADD PRODUCT TO WISHLIST
    @Transactional
    public WishlistResponse addToWishlist(
            String email,
            WishlistRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        if (wishlistRepository.existsByUser_IdAndProduct_Id(
                user.getId(), product.getId())) {

            throw new ConflictException(
                    "Product already exists in your wishlist");
        }

        Wishlist wishlist = new Wishlist();
        wishlist.setUser(user);
        wishlist.setProduct(product);

        Wishlist savedWishlist = wishlistRepository.save(wishlist);

        return mapToResponse(savedWishlist);
    }

    // GET CUSTOMER WISHLIST
    @Transactional(readOnly = true)
    public List<WishlistResponse> getMyWishlist(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return wishlistRepository.findAllByUser_Id(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // REMOVE PRODUCT FROM WISHLIST
    @Transactional
    public void removeFromWishlist(String email, Long productId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Wishlist wishlist = wishlistRepository
                .findByUser_IdAndProduct_Id(user.getId(), productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found in your wishlist"));

        wishlistRepository.delete(wishlist);
    }

    // MAP ENTITY TO RESPONSE DTO
    private WishlistResponse mapToResponse(Wishlist wishlist) {

        Product product = wishlist.getProduct();

        return new WishlistResponse(
                wishlist.getId(),
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getImageUrl()
        );
    }
}