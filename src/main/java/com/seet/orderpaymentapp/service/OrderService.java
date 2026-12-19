package com.seet.orderpaymentapp.service;

import com.seet.orderpaymentapp.entity.Orders;
import com.seet.orderpaymentapp.repository.OrderRepository;
import org.hibernate.query.Order;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final OrderRepository repo;
    private final PaymentAuditService paymentAuditService;
    public OrderService(OrderRepository repository,PaymentAuditService paymentAuditService){
        this.repo = repository;
        this.paymentAuditService = paymentAuditService;
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void saveOrder(Orders order) {
        repo.save(order);
        try{
            paymentAuditService.audit(order);
        } catch (Exception e) {

        }

    }
}
