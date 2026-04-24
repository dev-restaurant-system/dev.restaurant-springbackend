package com.somnath.Admin_Panel_Rita.repository;

import com.somnath.Admin_Panel_Rita.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional; // Make sure Optional is imported

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("SELECT o FROM Order o " +
            "LEFT JOIN FETCH o.customer c " +
            "WHERE o.id = :orderId")
    Optional<Order> findByIdWithDetails(@Param("orderId") Long orderId);
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.customer WHERE o.deliveryPerson.id = :deliveryPersonId")
    List<Order> findByDeliveryPersonIdWithDetails(@Param("deliveryPersonId") Long deliveryPersonId);

    @Query("SELECT o FROM Order o " +
            "LEFT JOIN FETCH o.orderItems oi " +
            "LEFT JOIN FETCH oi.menuItem " +
            "WHERE o.customer.id = :customerId " +
            "ORDER BY o.orderDate DESC")
    List<Order> findByCustomerIdWithDetails(@Param("customerId") Long customerId);
    @Query("SELECT o FROM Order o " +
            "LEFT JOIN FETCH o.orderItems oi " +
            "LEFT JOIN FETCH oi.menuItem mi " +
            "LEFT JOIN FETCH o.customer c " +
            "LEFT JOIN FETCH o.deliveryPerson dp " +
            "ORDER BY o.orderDate DESC")
    List<Order> findAllWithDetails();

    @Modifying
    @Query("DELETE FROM Order o WHERE o.orderDate < :cutoffDate")
    void deleteByOrderDateBefore(@Param("cutoffDate") LocalDateTime cutoffDate);
    List<Order> findByDeliveryPersonId(Long deliveryPersonId);
}
