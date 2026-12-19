package com.seet.orderpaymentapp.service;

import com.seet.orderpaymentapp.entity.Orders;
import com.seet.orderpaymentapp.entity.PaymentAudit;
import com.seet.orderpaymentapp.repository.PaymentAuditRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentAuditService {
    private final PaymentAuditRepository repo;
    PaymentAuditService(PaymentAuditRepository repo){
        this.repo = repo;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void audit(Orders order) {
        PaymentAudit pay = new PaymentAudit(
                order.getAmount(),
                order.getId(),
                true
        );
        repo.save(pay);
        throw new RuntimeException();

    }
}
