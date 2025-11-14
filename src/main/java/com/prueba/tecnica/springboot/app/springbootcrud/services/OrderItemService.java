package com.prueba.tecnica.springboot.app.springbootcrud.services;

import java.util.List;
import java.util.Optional;

import com.prueba.tecnica.springboot.app.springbootcrud.entities.OrderItem;

public interface OrderItemService {

    List<OrderItem> findAll();

    Optional<OrderItem> findById(Long id);

    Optional<OrderItem> findByIdWithOrderAndProduct(Long id);

    List<OrderItem> findByOrderId(Long orderId);

    List<OrderItem> findByOrderIdWithProducts(Long orderId);

    OrderItem save(OrderItem orderItem);

    Optional<OrderItem> update(Long id, OrderItem orderItem);

    Optional<OrderItem> delete(Long id);

    Integer calculateItemTotal(Long itemId);
}