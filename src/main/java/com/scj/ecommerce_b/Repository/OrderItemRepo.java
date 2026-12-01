package com.scj.ecommerce_b.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.scj.ecommerce_b.Model.OrderItems;

public interface OrderItemRepo extends JpaRepository<OrderItems,Long> {

    @Query("SELECT CASE WHEN COUNT(item) > 0 THEN true ELSE false END FROM Order placedOrder " +
            "JOIN placedOrder.OrderList item " +
            "WHERE item.product.id = :productId AND placedOrder.User.id = :userId " +
            "AND placedOrder.payment_details.status = 'COMPLETED'")
    boolean hasReviewablePurchase(@Param("productId") Long productId, @Param("userId") Long userId);
}
