package com.prueba.tecnica.springboot.app.springbootcrud.repositories;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.prueba.tecnica.springboot.app.springbootcrud.entities.Order;

public interface OrderRepository extends CrudRepository<Order, Long> {

    List<Order> findByUserId(Long userId);
}