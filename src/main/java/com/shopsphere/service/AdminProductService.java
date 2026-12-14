package com.shopsphere.service;

import com.shopsphere.entity.Product;
import com.shopsphere.exception.ConflictException;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.CartItemRepository;
import com.shopsphere.repository.OrderItemRepository;
import com.shopsphere.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shopsphere.dto.responseDto.AdminProductReviewResponse;
import com.shopsphere.entity.Product;
import com.shopsphere.entity.ProductApprovalStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class AdminProductService {

    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartItemRepository cartItemRepository;

    public AdminProductService(
            ProductRepository productRepository,
            OrderItemRepository orderItemRepository,
            CartItemRepository cartItemRepository) {
        this.productRepository = productRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartItemRepository = cartItemRepository;
    }

    // GET ALL PRODUCTS
    @Transactional(readOnly = true)
    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    // GET PRODUCT BY ID
    @Transactional(readOnly = true)
    public Product getProductById(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));
    }

    // SEARCH PRODUCTS
    @Transactional(readOnly = true)
    public Page<Product> searchProducts(
            String keyword, Pageable pageable) {

        return productRepository.findByNameContainingIgnoreCase(
                keyword, pageable);
    }

    // ACTIVATE / DEACTIVATE PRODUCT
    @Transactional
    public Product updateProductStatus(
            Long productId, Boolean active) {

        Product product = getProductById(productId);
        product.setActive(active);

        return productRepository.save(product);
    }

    // SAFE PRODUCT DELETION
    @Transactional
    public void deleteProduct(Long productId) {

        Product product = getProductById(productId);

        if (orderItemRepository.existsByProduct_Id(productId)) {
            throw new ConflictException(
                    "Cannot delete product because it exists in order history. Deactivate it instead.");
        }

        cartItemRepository.deleteAllByProduct_Id(productId);

        productRepository.delete(product);
    }

    @Transactional
    public Product updateProduct(Long productId, Product updatedProduct) {

        Product existingProduct = getProductById(productId);

        existingProduct.setName(updatedProduct.getName());
        existingProduct.setDescription(updatedProduct.getDescription());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setStock(updatedProduct.getStock());
        existingProduct.setImageUrl(updatedProduct.getImageUrl());
        existingProduct.setCategory(updatedProduct.getCategory());

        return productRepository.save(existingProduct);
    }

    @Transactional(readOnly = true)
    public Page<AdminProductReviewResponse> getPendingProducts(Pageable pageable) {

        Page<Product> products = productRepository.findAllByApprovalStatus(
                ProductApprovalStatus.PENDING,
                pageable
        );

        return products.map(this::mapToAdminProductReviewResponse);
    }

    @Transactional
    public AdminProductReviewResponse approveProduct(Long productId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        if (product.getApprovalStatus() == ProductApprovalStatus.APPROVED) {
            throw new IllegalStateException("Product is already approved");
        }

        product.setApprovalStatus(ProductApprovalStatus.APPROVED);
        product.setActive(true);

        Product savedProduct = productRepository.save(product);

        return mapToAdminProductReviewResponse(savedProduct);
    }

    @Transactional
    public AdminProductReviewResponse rejectProduct(Long productId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        if (product.getApprovalStatus() == ProductApprovalStatus.REJECTED) {
            throw new IllegalStateException("Product is already rejected");
        }

        product.setApprovalStatus(ProductApprovalStatus.REJECTED);
        product.setActive(false);

        Product savedProduct = productRepository.save(product);

        return mapToAdminProductReviewResponse(savedProduct);
    }

    private AdminProductReviewResponse mapToAdminProductReviewResponse(Product product) {

        return new AdminProductReviewResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getImageUrl(),
                product.getActive(),
                product.getApprovalStatus().name(),

                product.getSeller() != null
                        ? product.getSeller().getId()
                        : null,

                product.getSeller() != null
                        ? product.getSeller().getName()
                        : null,

                product.getSeller() != null
                        ? product.getSeller().getEmail()
                        : null,

                product.getCategory() != null
                        ? product.getCategory().getId()
                        : null,

                product.getCategory() != null
                        ? product.getCategory().getName()
                        : null
        );
    }
}