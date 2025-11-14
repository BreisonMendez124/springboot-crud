package com.prueba.tecnica.springboot.app.springbootcrud.repositories;

import org.springframework.data.repository.CrudRepository;

import com.prueba.tecnica.springboot.app.springbootcrud.entities.Product;

public interface ProductRepository extends CrudRepository<Product, Long> {
    boolean existsBySku(String sku);
}
