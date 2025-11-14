package com.prueba.tecnica.springboot.app.springbootcrud.services;

import java.util.List;
import java.util.Optional;

import com.prueba.tecnica.springboot.app.springbootcrud.entities.User;

public interface UserService {
    
    List<User> findAll();

    User save(User user);

    boolean existsByUsername(String username);

    Optional<User> findByUsername(String username);
}
