package com.shopsphere.controller;

import com.shopsphere.entity.FulfillmentStatus;
import com.shopsphere.entity.OrderItem;
import com.shopsphere.service.SellerFulfillmentService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/seller/order-items")
public class SellerFulfillmentController {

    private final SellerFulfillmentService sellerFulfillmentService;

    public SellerFulfillmentController(
            SellerFulfillmentService sellerFulfillmentService) {

        this.sellerFulfillmentService = sellerFulfillmentService;
    }

    @PatchMapping("/{orderItemId}/fulfillment")
    public ResponseEntity<String> updateFulfillmentStatus(
            Principal principal,
            @PathVariable Long orderItemId,
            @RequestBody FulfillmentStatus newStatus) {

        OrderItem updatedItem =
                sellerFulfillmentService.updateFulfillmentStatus(
                        principal.getName(),
                        orderItemId,
                        newStatus
                );

        return ResponseEntity.ok(
                "Order item " + updatedItem.getId()
                        + " fulfillment updated to "
                        + updatedItem.getFulfillmentStatus()
        );
    }
}