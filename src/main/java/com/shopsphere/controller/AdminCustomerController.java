package com.shopsphere.controller;

import com.shopsphere.dto.requestDto.CustomerStatusRequest;
import com.shopsphere.dto.responseDto.AdminCustomerResponse;
import com.shopsphere.dto.responseDto.OrderResponse;
import com.shopsphere.service.AdminCustomerService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/customers")
public class AdminCustomerController {

    private final AdminCustomerService adminCustomerService;

    public AdminCustomerController(AdminCustomerService adminCustomerService) {
        this.adminCustomerService = adminCustomerService;
    }

    @GetMapping
    public ResponseEntity<Page<AdminCustomerResponse>> getAllCustomers(Pageable pageable) {
        return ResponseEntity.ok(adminCustomerService.getAllCustomers(pageable));
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<AdminCustomerResponse> getCustomerById(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(adminCustomerService.getCustomerById(customerId));
    }

    @GetMapping("/{customerId}/orders")
    public ResponseEntity<List<OrderResponse>> getCustomerOrders(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                adminCustomerService.getCustomerOrders(customerId)
        );
    }

    @PatchMapping("/{customerId}/status")
    public ResponseEntity<AdminCustomerResponse> updateCustomerStatus(
            @PathVariable Long customerId,
            @RequestBody CustomerStatusRequest request) {

        return ResponseEntity.ok(
                adminCustomerService.updateCustomerStatus(customerId, request)
        );
    }

    @GetMapping("/search")
    public ResponseEntity<Page<AdminCustomerResponse>> searchCustomers(
            @RequestParam String keyword,
            Pageable pageable) {

        return ResponseEntity.ok(
                adminCustomerService.searchCustomers(keyword, pageable)
        );
    }

    @DeleteMapping("/{customerId}")
    public ResponseEntity<Void> deleteCustomer(
            @PathVariable Long customerId) {

        adminCustomerService.deleteCustomer(customerId);

        return ResponseEntity.noContent().build();
    }

}