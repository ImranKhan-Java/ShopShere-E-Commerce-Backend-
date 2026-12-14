package com.shopsphere.service;

import com.shopsphere.dto.responseDto.AdminDashboardResponse;
import com.shopsphere.entity.OrderStatus;
import com.shopsphere.entity.Role;
import com.shopsphere.repository.OrderRepository;
import com.shopsphere.repository.ProductRepository;
import com.shopsphere.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class AdminDashboardService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public AdminDashboardService(
            UserRepository userRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository) {

        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    public AdminDashboardResponse getDashboardStats() {

        AdminDashboardResponse response = new AdminDashboardResponse();

        response.setTotalCustomers(
                userRepository.countByRole(Role.CUSTOMER));

        response.setTotalSellers(
                userRepository.countByRole(Role.SELLER));

        response.setTotalProducts(
                productRepository.count());

        response.setTotalOrders(
                orderRepository.count());

        response.setPendingOrders(
                orderRepository.countByStatus(OrderStatus.PENDING));

        response.setTotalRevenue(
                orderRepository.getTotalRevenue());

        return response;
    }
}