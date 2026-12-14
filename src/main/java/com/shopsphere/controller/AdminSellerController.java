package com.shopsphere.controller;

import com.shopsphere.dto.requestDto.RejectSellerApplicationRequest;
import com.shopsphere.dto.responseDto.AdminSellerApplicationResponse;
import com.shopsphere.service.SellerApplicationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/sellers/applications")
public class AdminSellerController {

    private final SellerApplicationService applicationService;

    public AdminSellerController(SellerApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @GetMapping("/pending")
    public ResponseEntity<Page<AdminSellerApplicationResponse>> getPendingApplications(
            Pageable pageable) {

        return ResponseEntity.ok(
                applicationService.getPendingApplications(pageable));
    }

    @PatchMapping("/{applicationId}/approve")
    public ResponseEntity<AdminSellerApplicationResponse> approveApplication(
            @PathVariable Long applicationId) {

        return ResponseEntity.ok(
                applicationService.approveApplication(applicationId));
    }

    @PatchMapping("/{applicationId}/reject")
    public ResponseEntity<AdminSellerApplicationResponse> rejectApplication(
            @PathVariable Long applicationId,
            @Valid @RequestBody RejectSellerApplicationRequest request) {

        return ResponseEntity.ok(
                applicationService.rejectApplication(
                        applicationId, request.reason()));
    }
}