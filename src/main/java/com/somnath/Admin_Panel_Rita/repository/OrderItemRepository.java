package com.somnath.Admin_Panel_Rita.repository;

import com.somnath.Admin_Panel_Rita.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Modifying
    @Query("DELETE FROM OrderItem oi WHERE oi.order.id IN (SELECT o.id FROM Order o WHERE o.orderDate < :cutoffDate)")
    void deleteByOrderDateBefore(@Param("cutoffDate") LocalDateTime cutoffDate);
}
