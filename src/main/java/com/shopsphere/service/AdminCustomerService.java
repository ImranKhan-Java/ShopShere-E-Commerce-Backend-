package com.shopsphere.service;

import com.shopsphere.dto.requestDto.CustomerStatusRequest;
import com.shopsphere.dto.responseDto.AdminCustomerResponse;
import com.shopsphere.dto.responseDto.OrderItemResponse;
import com.shopsphere.dto.responseDto.OrderResponse;
import com.shopsphere.entity.CustomerOrder;
import com.shopsphere.entity.Role;
import com.shopsphere.entity.User;
import com.shopsphere.exception.ConflictException;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.AddressRepository;
import com.shopsphere.repository.CartRepository;
import com.shopsphere.repository.OrderRepository;
import com.shopsphere.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminCustomerService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;


    public Page<AdminCustomerResponse> getAllCustomers(Pageable pageable) {

        Page<User> customers = userRepository.findAllByRole(Role.CUSTOMER, pageable);

        return customers.map(this::mapToResponse);
    }

    public Page<AdminCustomerResponse> searchCustomers(
            String keyword,
            Pageable pageable) {

        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("Search keyword cannot be empty");
        }

        Page<User> customers = userRepository.searchCustomers(
                Role.CUSTOMER,
                keyword.trim(),
                pageable
        );

        return customers.map(this::mapToResponse);
    }

    public AdminCustomerResponse getCustomerById(Long customerId) {

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        if (customer.getRole() != Role.CUSTOMER) {
            throw new ResourceNotFoundException("Customer not found");
        }

        return mapToResponse(customer);
    }

    public List<OrderResponse> getCustomerOrders(Long customerId) {

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        if (customer.getRole() != Role.CUSTOMER) {
            throw new ResourceNotFoundException("Customer not found");
        }

        List<CustomerOrder> orders = orderRepository.findByUserId(customerId);

        return orders.stream()
                .map(this::mapOrderToResponse)
                .toList();
    }

    public AdminCustomerResponse updateCustomerStatus(
            Long customerId,
            CustomerStatusRequest request) {

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        if (customer.getRole() != Role.CUSTOMER) {
            throw new ResourceNotFoundException("Customer not found");
        }

        customer.setActive(request.getActive());
        User updatedCustomer = userRepository.save(customer);

        return mapToResponse(updatedCustomer);
    }

    @Transactional
    public void deleteCustomer(Long customerId) {

        User customer = userRepository.findById(customerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found"));

        if (customer.getRole() != Role.CUSTOMER) {
            throw new ResourceNotFoundException("Customer not found");
        }

        // Prevent deletion if customer has existing orders
        if (orderRepository.existsByUser_Id(customerId)) {
            throw new ConflictException("Cannot delete customer because order history exists");
        }

        // Delete customer's cart and its cart items
        cartRepository.findByUser_Id(customerId)
                .ifPresent(cartRepository::delete);

        // Delete customer's addresses
        addressRepository.deleteAllByUser_Id(customerId);

        // Finally delete customer
        userRepository.delete(customer);
    }

    private AdminCustomerResponse mapToResponse(User user) {

        AdminCustomerResponse response = new AdminCustomerResponse();

        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());

        return response;
    }

    private OrderResponse mapOrderToResponse(CustomerOrder order) {

        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getUnitPrice()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getCreatedAt(),
                order.getStatus(),
                order.getSubtotalAmount(),
                order.getDiscountAmount(),
                order.getCouponCode(),
                order.getTotalAmount(),
                items,
                order.getShippingAddress()
        );
    }
}