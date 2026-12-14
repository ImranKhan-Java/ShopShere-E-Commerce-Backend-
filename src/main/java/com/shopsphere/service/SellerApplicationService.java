package com.shopsphere.service;

import com.shopsphere.dto.responseDto.SellerApplicationResponse;
import com.shopsphere.entity.Role;
import com.shopsphere.entity.SellerApplication;
import com.shopsphere.entity.SellerApplicationStatus;
import com.shopsphere.entity.User;
import com.shopsphere.exception.ConflictException;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.SellerApplicationRepository;
import com.shopsphere.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shopsphere.dto.responseDto.AdminSellerApplicationResponse;
import com.shopsphere.entity.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

@Service
public class SellerApplicationService {

    private final SellerApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    public SellerApplicationService(
            SellerApplicationRepository applicationRepository,
            UserRepository userRepository) {
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public SellerApplicationResponse applyForSeller(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (applicationRepository.existsByUser_Id(user.getId())) {
            throw new ConflictException(
                    "You have already submitted a seller application");
        }

        SellerApplication application = new SellerApplication();
        application.setUser(user);
        application.setStatus(SellerApplicationStatus.PENDING);
        application.setAppliedAt(LocalDateTime.now());

        SellerApplication saved =
                applicationRepository.save(application);

        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public SellerApplicationResponse getMyApplication(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (user.getRole() != Role.CUSTOMER) {
            throw new ConflictException(
                    "Only customers can apply to become sellers");
        }

        SellerApplication application =
                applicationRepository.findByUser_Id(user.getId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Seller application not found"));

        return mapToResponse(application);
    }

    @Transactional(readOnly = true)
    public Page<AdminSellerApplicationResponse> getPendingApplications(
            Pageable pageable) {

        return applicationRepository.findAllByStatus(
                SellerApplicationStatus.PENDING, pageable
        ).map(this::mapToAdminResponse);
    }

    @Transactional
    public AdminSellerApplicationResponse approveApplication(Long applicationId) {

        SellerApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Application not found"));

        if (application.getStatus() != SellerApplicationStatus.PENDING) {
            throw new ConflictException("Application has already been reviewed");
        }

        User user = application.getUser();

        user.setRole(Role.SELLER);

        application.setStatus(SellerApplicationStatus.APPROVED);
        application.setReviewedAt(LocalDateTime.now());
        application.setRejectionReason(null);

        return mapToAdminResponse(application);
    }

    @Transactional
    public AdminSellerApplicationResponse rejectApplication(
            Long applicationId, String reason) {

        SellerApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Application not found"));

        if (application.getStatus() != SellerApplicationStatus.PENDING) {
            throw new ConflictException("Application has already been reviewed");
        }

        application.setStatus(SellerApplicationStatus.REJECTED);
        application.setReviewedAt(LocalDateTime.now());
        application.setRejectionReason(reason);

        return mapToAdminResponse(application);
    }

    private AdminSellerApplicationResponse mapToAdminResponse(
            SellerApplication application) {

        User user = application.getUser();

        return new AdminSellerApplicationResponse(
                application.getId(),
                user.getId(),
                user.getName(),
                user.getEmail(),
                application.getStatus(),
                application.getAppliedAt(),
                application.getReviewedAt(),
                application.getRejectionReason()
        );
    }

    private SellerApplicationResponse mapToResponse(
            SellerApplication application) {

        return new SellerApplicationResponse(
                application.getId(),
                application.getStatus(),
                application.getAppliedAt(),
                application.getReviewedAt(),
                application.getRejectionReason()
        );
    }
}
