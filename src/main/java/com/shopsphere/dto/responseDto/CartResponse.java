package com.shopsphere.dto.responseDto;

import java.util.List;

public class CartResponse {

    private Long cartId;
    private List<CartItemResponse> items;
    private Double totalAmount;

    public CartResponse(Long cartId, List<CartItemResponse> items,
                        Double totalAmount) {
        this.cartId = cartId;
        this.items = items;
        this.totalAmount = totalAmount;
    }

    public Long getCartId() {
        return cartId;
    }

    public List<CartItemResponse> getItems() {
        return items;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }
}