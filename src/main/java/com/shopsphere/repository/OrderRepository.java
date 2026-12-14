package com.shopsphere.repository;

import com.shopsphere.entity.CustomerOrder;
import com.shopsphere.entity.OrderStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {

    List<CustomerOrder> findAllByUser_IdOrderByCreatedAtDesc(Long userId);

    Optional<CustomerOrder> findByIdAndUser_Id(Long orderId, Long userId);

    List<CustomerOrder> findAllByOrderByCreatedAtDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM CustomerOrder o WHERE o.id = :orderId AND o.user.id = :userId")
    Optional<CustomerOrder> findByIdAndUser_IdForUpdate(
            @Param("orderId") Long orderId,
            @Param("userId") Long userId
    );

    long count();

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM CustomerOrder o")
    Double getTotalRevenue();

    long countByStatus(OrderStatus status);

    List<CustomerOrder> findByUserId(Long userId);

    boolean existsByUser_Id(Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM CustomerOrder o WHERE o.id = :orderId")
    Optional<CustomerOrder> findByIdForUpdate(
            @Param("orderId") Long orderId
    );

    Page<CustomerOrder> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<CustomerOrder> findAllByStatusOrderByCreatedAtDesc(
            OrderStatus status,
            Pageable pageable
    );

    @Query("""
        SELECT o FROM CustomerOrder o
        WHERE LOWER(o.user.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(o.user.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
        ORDER BY o.createdAt DESC
        """)
    Page<CustomerOrder> searchOrders(
            @Param("keyword") String keyword,
            Pageable pageable
    );

    Page<CustomerOrder> findDistinctByItems_Product_Seller_Id(
            Long sellerId,
            Pageable pageable
    );

    Page<CustomerOrder> findDistinctByItems_Product_Seller_IdAndStatus(
            Long sellerId,
            OrderStatus status,
            Pageable pageable
    );


}