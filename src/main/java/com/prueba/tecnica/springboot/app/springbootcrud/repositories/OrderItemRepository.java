package com.prueba.tecnica.springboot.app.springbootcrud.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.prueba.tecnica.springboot.app.springbootcrud.entities.OrderItem;

public interface OrderItemRepository extends CrudRepository<OrderItem, Long> {

    List<OrderItem> findByOrderId(Long orderId);
    
    @Query("select oi from OrderItem oi join fetch oi.product where oi.order.id = ?1")
    List<OrderItem> findByOrderIdWithProducts(Long orderId);
    
    @Query("select oi from OrderItem oi join fetch oi.order join fetch oi.product where oi.id = ?1")
    OrderItem findByIdWithOrderAndProduct(Long id);
}