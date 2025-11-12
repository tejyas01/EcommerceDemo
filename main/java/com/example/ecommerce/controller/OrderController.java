package com.example.ecommerce.controller;

import com.example.ecommerce.dto.OrderDto;
import com.example.ecommerce.entity.Order;
import com.example.ecommerce.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<Order> create(@RequestParam Long userId, @Valid @RequestBody OrderDto dto){
        return ResponseEntity.ok(orderService.createOrder(userId, dto));
    }

    @GetMapping
    public ResponseEntity<List<Order>> getOrders(@RequestParam Long userId){
        return ResponseEntity.ok(orderService.getOrdersForUser(userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Long id, @RequestParam Long userId){
        orderService.cancelOrder(id, userId);
        return ResponseEntity.noContent().build();
    }
}
