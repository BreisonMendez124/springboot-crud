package com.prueba.tecnica.springboot.app.springbootcrud.services;

import java.util.List;
import java.util.Optional;

import com.prueba.tecnica.springboot.app.springbootcrud.entities.Order;
import com.prueba.tecnica.springboot.app.springbootcrud.entities.OrderItem;
import com.prueba.tecnica.springboot.app.springbootcrud.entities.Product;
import com.prueba.tecnica.springboot.app.springbootcrud.entities.User;

public interface OrderService {

    List<Order> findAll();

    Optional<Order> findById(Long id);

    Optional<Order> findByIdWithItemsAndProducts(Long id);

    Optional<Order> findByIdWithUser(Long id);

    List<Order> findByUserId(Long userId);

    List<Order> findByUserIdWithItemsAndProducts(Long userId);

    Order save(Order order);

    Optional<Order> update(Long id, Order order);

    Optional<Order> delete(Long id);

    Order createOrderForUser(User user);

    OrderItem addProductToOrder(Long orderId, Product product, Integer quantity);

    void removeProductFromOrder(Long orderId, Long productId);

    Optional<Order> updateOrderStatus(Long orderId, String status);

    Integer calculateOrderTotal(Long orderId);
}