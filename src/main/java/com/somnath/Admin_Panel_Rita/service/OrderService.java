// --- main\\java\\com\\somnath\\Admin_Panel_Rita\\service\\OrderService.java ---
package com.somnath.Admin_Panel_Rita.service;

import com.somnath.Admin_Panel_Rita.dto.OrderDto;
import com.somnath.Admin_Panel_Rita.dto.OrderItemDto;
import com.somnath.Admin_Panel_Rita.dto.UpdateOrderAndPaymentRequest;
import com.somnath.Admin_Panel_Rita.model.*;
import com.somnath.Admin_Panel_Rita.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrderService {
    @Autowired
    private DeliveryPersonRepository deliveryPersonRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private MenuItemRepository menuItemRepository;
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Transactional
    public Optional<OrderDto> cancelOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .map(order -> {

                    if (order.getStatus() != OrderStatus.PENDING) {
                        throw new IllegalStateException("Not possible to cancel. Please contact the restaurant.");
                    }
                    order.setStatus(OrderStatus.CANCELLED);
                    Order updatedOrder = orderRepository.save(order);
                    return convertToDto(updatedOrder);
                });
    }

    @Transactional
    public OrderDto placeOrder(OrderDto orderDto) {
        if (orderDto == null) {
            throw new RuntimeException("Order data cannot be null");
        }
        if (orderDto.getOrderItems() == null || orderDto.getOrderItems().isEmpty()) {
            throw new RuntimeException("Order must contain at least one item");
        }
        if (orderDto.getDeliveryAddress() == null || orderDto.getDeliveryAddress().trim().isEmpty()) {
            throw new RuntimeException("Delivery address is required");
        }
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Customer customer = customerRepository.findByPhone(username)
                .orElseThrow(() -> new RuntimeException("Authenticated customer not found. Cannot place order."));
        Order order = new Order();
        order.setCustomer(customer);
        order.setOrderDate(LocalDateTime.now());
        order.setDeliveryAddress(orderDto.getDeliveryAddress());
        order.setPaymentMethod(orderDto.getPaymentMethod());
        order.setStatus(OrderStatus.PENDING);
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setRestaurantId(1L);
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal deliveryFee = orderDto.getDeliveryFee() != null ?
                orderDto.getDeliveryFee() : new BigDecimal("25.00");
        List<OrderItem> orderItems = new ArrayList<>();
        for (OrderItemDto itemDto : orderDto.getOrderItems()) {
            MenuItem menuItem = menuItemRepository.findById(itemDto.getMenuItemId())
                    .orElseThrow(() -> new RuntimeException("Menu item with ID " + itemDto.getMenuItemId() + " not found."));
            if (!menuItem.isAvailable()) {
                throw new RuntimeException("Menu item " + menuItem.getName() + " is not available");
            }
            OrderItem orderItem = new OrderItem();
            orderItem.setMenuItem(menuItem);
            orderItem.setQuantity(itemDto.getQuantity());
            orderItem.setPriceAtOrder(menuItem.getPrice());
            orderItem.setOrder(order);
            orderItems.add(orderItem);
            subtotal = subtotal.add(menuItem.getPrice().multiply(BigDecimal.valueOf(itemDto.getQuantity())));
        }
        order.setOrderItems(orderItems);
        order.setSubtotal(subtotal);
        order.setDeliveryFee(deliveryFee);
        order.setTotalAmount(subtotal.add(deliveryFee));
        Order savedOrder = orderRepository.save(order);
        OrderDto createdOrderDto = convertToDto(savedOrder); // Convert to DTO

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                System.out.println("Transaction committed. Broadcasting new order to /topic/new-orders: #" + createdOrderDto.getId());
                messagingTemplate.convertAndSend("/topic/new-orders", createdOrderDto);
            }
        });
        return createdOrderDto;
    }
    public List<OrderDto> getAllOrders() {
        return orderRepository.findAllWithDetails().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    public Optional<OrderDto> getOrderById(Long id) {
        return orderRepository.findById(id).map(this::convertToDto);

    }
    @Transactional
    public Optional<OrderDto> updateOrderStatus(Long id, OrderStatus newStatus) {
        return orderRepository.findById(id)
                .map(order -> {
                    order.setStatus(newStatus);
                    Order updatedOrder = orderRepository.save(order);
                    return convertToDto(updatedOrder);
                });
    }
    @Transactional
    public Optional<OrderDto> assignDeliveryPerson(Long orderId, Long personId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));
        DeliveryPerson person = deliveryPersonRepository.findById(personId)
                .orElseThrow(() -> new RuntimeException("Delivery person not found with ID: " + personId));
        if (person.getStatus() != DeliveryPersonStatus.APPROVED || !person.isAvailable()) {
            throw new RuntimeException("Delivery person is not approved or not available for new orders.");
        }
        order.setDeliveryPerson(person);
        order.setStatus(OrderStatus.ACCEPTED);
        Order savedOrder = orderRepository.save(order);
        return Optional.of(convertToDto(savedOrder));
    }
    @Transactional(readOnly = true)
    public List<OrderDto> getOrdersForAuthenticatedDeliveryPerson() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof DeliveryPerson) {
            DeliveryPerson deliveryPerson = (DeliveryPerson) principal;
            Long personId = deliveryPerson.getId();
            return orderRepository.findByDeliveryPersonId(personId)
                    .stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
    @Transactional
    public void deleteOrderHistoryOlderThan(int days) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(days);

        orderItemRepository.deleteByOrderDateBefore(cutoffDate);

        orderRepository.deleteByOrderDateBefore(cutoffDate);
    }

    @Transactional
    public Optional<OrderDto> updateOrderAndPaymentStatus(Long orderId, UpdateOrderAndPaymentRequest request) {
        return orderRepository.findById(orderId)
                .map(order -> {
                    boolean isUpdated = false;
                    if (request.getOrderStatus() != null) {
                        order.setStatus(request.getOrderStatus());
                        isUpdated = true;
                    }
                    if (request.getPaymentStatus() != null) {
                        order.setPaymentStatus(request.getPaymentStatus());
                        isUpdated = true;
                    }
                    if (isUpdated) {
                        Order updatedOrder = orderRepository.save(order);
                        return convertToDto(updatedOrder);
                    }
                    return convertToDto(order);
                });
    }
    public List<OrderDto> getOrderHistoryForCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String phoneNumber = authentication.getName();
        Customer customer = customerRepository.findByPhone(phoneNumber)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        List<Order> orders = orderRepository.findByCustomerIdWithDetails(customer.getId());
        return orders.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    public OrderDto convertToDto(Order order) {
        OrderDto dto = new OrderDto();
        dto.setId(order.getId());
        dto.setOrderDate(order.getOrderDate());
        dto.setStatus(order.getStatus());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setDeliveryAddress(order.getDeliveryAddress());
        dto.setPaymentMethod(order.getPaymentMethod());
        dto.setSubtotal(order.getSubtotal());
        dto.setDeliveryFee(order.getDeliveryFee());
        if (order.getCustomer() != null) {
            dto.setCustomerId(order.getCustomer().getId());
            dto.setCustomerName(order.getCustomer().getName());
            dto.setLatitude(order.getCustomer().getLatitude());
            dto.setLongitude(order.getCustomer().getLongitude());
        }
        if (order.getPaymentStatus() != null) {
            dto.setPaymentStatus(order.getPaymentStatus().name());
        }
        dto.setOrderItems(order.getOrderItems().stream()
                .map(this::convertItemToDto)
                .collect(Collectors.toList()));
        if (order.getDeliveryPerson() != null) {
            dto.setDeliveryPersonId(order.getDeliveryPerson().getId());
            dto.setDeliveryPersonName(order.getDeliveryPerson().getName());
        }
        return dto;
    }
    private OrderItemDto convertItemToDto(OrderItem item) {
        OrderItemDto itemDto = new OrderItemDto();
        itemDto.setId(item.getId());
        itemDto.setQuantity(item.getQuantity());
        itemDto.setPriceAtOrder(item.getPriceAtOrder());
        if (item.getMenuItem() != null) {
            itemDto.setMenuItemId(item.getMenuItem().getId());
            itemDto.setMenuItemName(item.getMenuItem().getName());
            itemDto.setImageUrl(item.getMenuItem().getImageUrl());
        }
        return itemDto;
    }
}
