package com.shopsphere.dto.responseDto;

public class CartItemResponse {

    private Long productId;
    private String productName;
    private Double price;
    private Integer quantity;
    private Double subtotal;

    public CartItemResponse(Long productId, String productName,
                            Double price, Integer quantity) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
        this.subtotal = price * quantity;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public Double getPrice() {
        return price;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public Double getSubtotal() {
        return subtotal;
    }
}
