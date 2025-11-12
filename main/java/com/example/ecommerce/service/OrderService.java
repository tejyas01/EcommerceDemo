package com.example.ecommerce.service;

import com.example.ecommerce.dto.OrderDto;
import com.example.ecommerce.entity.*;
import com.example.ecommerce.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    @Transactional
    public Order createOrder(Long userId, OrderDto dto){
        User user = userRepository.findById(userId).orElseThrow(() -> new EntityNotFoundException("User not found"));
        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.CREATED);
        order.setCreatedAt(Instant.now());

        BigDecimal total = BigDecimal.ZERO;
        for(OrderDto.OrderLine ol : dto.getItems()){
            Item it = itemRepository.findById(ol.getItemId()).orElseThrow(() -> new EntityNotFoundException("Item not found: " + ol.getItemId()));
            if(it.getStock() < ol.getQuantity()){
                throw new IllegalArgumentException("Insufficient stock for item: " + it.getId());
            }
            it.setStock(it.getStock() - ol.getQuantity());
            itemRepository.save(it);

            OrderItem oi = OrderItem.builder()
                    .item(it)
                    .quantity(ol.getQuantity())
                    .price(it.getPrice())
                    .order(order)
                    .build();
            order.getItems().add(oi);
            total = total.add(it.getPrice().multiply(BigDecimal.valueOf(ol.getQuantity())));
        }
        order.setTotalAmount(total);
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersForUser(Long userId){
        User u = userRepository.findById(userId).orElseThrow(() -> new EntityNotFoundException("User not found"));
        return orderRepository.findByUserOrderByCreatedAtDesc(u);
    }

    @Transactional
    public void cancelOrder(Long orderId, Long userId){
        Order o = orderRepository.findById(orderId).orElseThrow(() -> new EntityNotFoundException("Order not found"));
        if(!o.getUser().getId().equals(userId)){
            throw new SecurityException("Not allowed");
        }
        if(o.getStatus() == OrderStatus.CANCELLED){
            throw new IllegalStateException("Already cancelled");
        }
        for(OrderItem oi : o.getItems()){
            Item item = oi.getItem();
            item.setStock(item.getStock() + oi.getQuantity());
            itemRepository.save(item);
        }
        o.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(o);
    }
}
