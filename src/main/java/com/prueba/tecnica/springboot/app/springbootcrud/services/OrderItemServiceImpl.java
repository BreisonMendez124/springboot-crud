package com.prueba.tecnica.springboot.app.springbootcrud.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.prueba.tecnica.springboot.app.springbootcrud.entities.OrderItem;
import com.prueba.tecnica.springboot.app.springbootcrud.repositories.OrderItemRepository;

@Service
public class OrderItemServiceImpl implements OrderItemService {

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Override
    @Transactional(readOnly = true)
    public List<OrderItem> findAll() {
        return (List<OrderItem>) orderItemRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OrderItem> findById(Long id) {
        return orderItemRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OrderItem> findByIdWithOrderAndProduct(Long id) {
        return orderItemRepository.findById(id).map(item -> {
            // Forzar la carga de la orden y el producto
            item.getOrder().getId();
            item.getProduct().getName();
            return item;
        });
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderItem> findByOrderId(Long orderId) {
        return orderItemRepository.findByOrderId(orderId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderItem> findByOrderIdWithProducts(Long orderId) {
        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        items.forEach(item -> item.getProduct().getName());
        return items;
    }

    @Override
    @Transactional
    public OrderItem save(OrderItem orderItem) {
        return orderItemRepository.save(orderItem);
    }

    @Override
    @Transactional
    public Optional<OrderItem> update(Long id, OrderItem orderItem) {
        Optional<OrderItem> itemOptional = orderItemRepository.findById(id);
        if (itemOptional.isPresent()) {
            OrderItem itemDb = itemOptional.get();
            itemDb.setQuantity(orderItem.getQuantity());
            itemDb.setUnitPrice(orderItem.getUnitPrice());
            return Optional.of(orderItemRepository.save(itemDb));
        }
        return Optional.empty();
    }

    @Override
    @Transactional
    public Optional<OrderItem> delete(Long id) {
        Optional<OrderItem> itemOptional = orderItemRepository.findById(id);
        if (itemOptional.isPresent()) {
            orderItemRepository.delete(itemOptional.get());
            return itemOptional;
        }
        return Optional.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public Integer calculateItemTotal(Long itemId) {
        return orderItemRepository.findById(itemId)
                .map(OrderItem::getTotalPrice)
                .orElse(0);
    }
}