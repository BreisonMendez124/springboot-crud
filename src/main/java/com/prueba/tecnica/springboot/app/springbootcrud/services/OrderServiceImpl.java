package com.prueba.tecnica.springboot.app.springbootcrud.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.prueba.tecnica.springboot.app.springbootcrud.entities.Order;
import com.prueba.tecnica.springboot.app.springbootcrud.entities.OrderItem;
import com.prueba.tecnica.springboot.app.springbootcrud.entities.Product;
import com.prueba.tecnica.springboot.app.springbootcrud.entities.User;
import com.prueba.tecnica.springboot.app.springbootcrud.repositories.OrderItemRepository;
import com.prueba.tecnica.springboot.app.springbootcrud.repositories.OrderRepository;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductService productService;

    @Override
    @Transactional(readOnly = true)
    public List<Order> findAll() {
        return (List<Order>) orderRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> findByIdWithItemsAndProducts(Long id) {
        return orderRepository.findById(id).map(order -> {
            // Forzar la carga de items y productos
            order.getItems().size();
            order.getItems().forEach(item -> item.getProduct().getName());
            return order;
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> findByIdWithUser(Long id) {
        return orderRepository.findById(id).map(order -> {
            // Forzar la carga del usuario
            order.getUser().getUsername();
            return order;
        });
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findByUserIdWithItemsAndProducts(Long userId) {
        List<Order> orders = orderRepository.findByUserId(userId);
        // Forzar la carga de items y productos para cada orden
        orders.forEach(order -> {
            order.getItems().size();
            order.getItems().forEach(item -> item.getProduct().getName());
        });
        return orders;
    }

    @Override
    @Transactional
    public Order save(Order order) {
        // Calcular el total antes de guardar
        order.calculateTotal();
        return orderRepository.save(order);
    }

    @Override
    @Transactional
    public Optional<Order> update(Long id, Order order) {
        Optional<Order> orderOptional = orderRepository.findById(id);
        if (orderOptional.isPresent()) {
            Order orderDb = orderOptional.get();
            orderDb.setStatus(order.getStatus());
            orderDb.setOrderDate(order.getOrderDate());
            // Recalcular el total antes de guardar
            orderDb.calculateTotal();
            return Optional.of(orderRepository.save(orderDb));
        }
        return Optional.empty();
    }

    @Override
    @Transactional
    public Optional<Order> delete(Long id) {
        Optional<Order> orderOptional = orderRepository.findById(id);
        if (orderOptional.isPresent()) {
            orderRepository.delete(orderOptional.get());
            return orderOptional;
        }
        return Optional.empty();
    }

    @Override
    @Transactional
    public Order createOrderForUser(User user) {
        Order order = new Order();
        order.setUser(user);
        return orderRepository.save(order);
    }

    @Override
    @Transactional
    public OrderItem addProductToOrder(Long orderId, Product product, Integer quantity) {
        Optional<Order> orderOptional = orderRepository.findById(orderId);
        if (orderOptional.isPresent()) {
            Order order = orderOptional.get();
            
            // Verificar que el producto existe usando el servicio
            Optional<Product> productOptional = productService.findById(product.getId());
            if (productOptional.isPresent()) {
                Product existingProduct = productOptional.get();
                
                OrderItem item = new OrderItem();
                item.setOrder(order);
                item.setProduct(existingProduct);
                item.setQuantity(quantity);
                item.setUnitPrice(existingProduct.getPrice());
                
                order.addItem(item);
                orderRepository.save(order);
                
                return item;
            }
        }
        return null;
    }

    @Override
    @Transactional
    public void removeProductFromOrder(Long orderId, Long productId) {
        Optional<Order> orderOptional = orderRepository.findById(orderId);
        if (orderOptional.isPresent()) {
            Order order = orderOptional.get();
            order.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .ifPresent(item -> {
                    order.removeItem(item);
                    orderItemRepository.delete(item);
                });
        }
    }

    @Override
    @Transactional
    public Optional<Order> updateOrderStatus(Long orderId, String status) {
        Optional<Order> orderOptional = orderRepository.findById(orderId);
        if (orderOptional.isPresent()) {
            Order order = orderOptional.get();
            order.setStatus(status);
            return Optional.of(orderRepository.save(order));
        }
        return Optional.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public Integer calculateOrderTotal(Long orderId) {
        Optional<Order> orderOptional = orderRepository.findById(orderId);
        return orderOptional.map(order -> {
            order.calculateTotal();
            return order.getTotal();
        }).orElse(0);
    }
}