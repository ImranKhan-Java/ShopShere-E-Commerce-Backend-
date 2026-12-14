package com.shopsphere.repository;

import com.shopsphere.entity.FulfillmentStatus;
import com.shopsphere.entity.OrderItem;
import com.shopsphere.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query("""
            SELECT COUNT(oi) > 0
            FROM OrderItem oi
            WHERE oi.product.id = :productId
            AND oi.order.user.id = :userId
            AND oi.order.status <> 'CANCELLED'
            """)
    boolean hasUserPurchasedProduct(
            @Param("userId") Long userId,
            @Param("productId") Long productId
    );

    boolean existsByProduct_Id(Long productId);

    Optional<OrderItem> findByIdAndProduct_Seller_Id(Long orderItemId, Long sellerId);

    long countByProduct_Seller_IdAndFulfillmentStatus(
            Long sellerId,
            FulfillmentStatus fulfillmentStatus
    );

    @Query("""
        SELECT COALESCE(SUM(oi.quantity * oi.unitPrice), 0)
        FROM OrderItem oi
        WHERE oi.product.seller.id = :sellerId
        AND oi.order.status <> :cancelledStatus
        """)
    BigDecimal calculateSellerSales(
            @Param("sellerId") Long sellerId,
            @Param("cancelledStatus") OrderStatus cancelledStatus
    );
    @Query("""
        SELECT COUNT(DISTINCT oi.order.id)
        FROM OrderItem oi
        WHERE oi.product.seller.id = :sellerId
        """)
    long countDistinctOrdersBySellerId(@Param("sellerId") Long sellerId);

}