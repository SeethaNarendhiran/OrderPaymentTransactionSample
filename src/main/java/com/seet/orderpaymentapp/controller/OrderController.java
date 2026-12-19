package com.seet.orderpaymentapp.controller;

import com.seet.orderpaymentapp.entity.Orders;
import com.seet.orderpaymentapp.repository.OrderRepository;
import com.seet.orderpaymentapp.service.OrderService;
import org.hibernate.query.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/order")
public class OrderController {
    OrderService orderService;
    public OrderController(OrderService service){
        this.orderService = service;
    }

    @PostMapping
    public ResponseEntity<String> placeOrder(@RequestBody Orders order){
        orderService.saveOrder(order);
        return ResponseEntity.ok("Done");
    }
}
