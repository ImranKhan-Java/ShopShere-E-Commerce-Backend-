package com.shopsphere.controller;

import com.shopsphere.entity.Product;
import com.shopsphere.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.shopsphere.dto.requestDto.StockAdjustmentRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@RestController
@RequestMapping("/api/admin/products")
public class InventoryAdminController {

    private final ProductService productService;

    public InventoryAdminController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/low-stock")
    public List<Product> getLowStockProducts() {
        return productService.getLowStockProducts();
    }

    @PatchMapping("/{productId}/stock")
    public ResponseEntity<Product> updateProductStock(
            @PathVariable Long productId,
            @Valid @RequestBody StockAdjustmentRequest request) {

        Product updatedProduct = productService.updateProductStock(
                productId,
                request.getStock()
        );

        return ResponseEntity.ok(updatedProduct);
    }

}