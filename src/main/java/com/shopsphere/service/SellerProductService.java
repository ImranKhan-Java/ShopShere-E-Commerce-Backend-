package com.shopsphere.service;

import com.shopsphere.dto.requestDto.SellerProductRequest;
import com.shopsphere.entity.Category;
import com.shopsphere.entity.Product;
import com.shopsphere.entity.ProductApprovalStatus;
import com.shopsphere.entity.Role;
import com.shopsphere.entity.User;
import com.shopsphere.exception.BadRequestException;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.CategoryRepository;
import com.shopsphere.repository.ProductRepository;
import com.shopsphere.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SellerProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public SellerProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository) {

        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Product createProduct(
            String email,
            SellerProductRequest request) {

        User seller = getApprovedSeller(email);

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found"));

        Product product = new Product();

        product.setSeller(seller);
        product.setCategory(category);

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setImageUrl(request.getImageUrl());

        // Seller-created products require admin approval
        product.setApprovalStatus(ProductApprovalStatus.PENDING);

        // Seller products are active but cannot be listed until approved
        product.setActive(true);

        return productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public Page<Product> getMyProducts(
            String email,
            Pageable pageable) {

        User seller = getApprovedSeller(email);

        return productRepository.findAllBySeller_Id(
                seller.getId(), pageable);
    }

    private User getApprovedSeller(String email) {

        User seller = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (seller.getRole() != Role.SELLER) {
            throw new BadRequestException(
                    "Only approved sellers can manage products");
        }

        if (!Boolean.TRUE.equals(seller.getActive())) {
            throw new BadRequestException(
                    "Seller account is inactive");
        }

        return seller;
    }

    @Transactional(readOnly = true)
    public Product getMyProductById(String email, Long productId) {

        User seller = getApprovedSeller(email);

        return productRepository.findByIdAndSeller_Id(
                        productId, seller.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));
    }

    @Transactional
    public Product updateMyProduct(
            String email,
            Long productId,
            SellerProductRequest request) {

        User seller = getApprovedSeller(email);

        Product product = productRepository
                .findByIdAndSeller_Id(productId, seller.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found"));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setImageUrl(request.getImageUrl());
        product.setCategory(category);

        // Require admin review after seller edits
        product.setApprovalStatus(ProductApprovalStatus.PENDING);

        return productRepository.save(product);
    }

    @Transactional
    public void deleteMyProduct(String email, Long productId) {

        User seller = getApprovedSeller(email);

        Product product = productRepository
                .findByIdAndSeller_Id(productId, seller.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        productRepository.delete(product);
    }
}