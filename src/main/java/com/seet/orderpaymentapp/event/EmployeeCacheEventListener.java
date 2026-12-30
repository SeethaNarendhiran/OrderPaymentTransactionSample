package com.seet.orderpaymentapp.event;

import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class EmployeeCacheEventListener {
    private final CacheManager cacheManager;

    public EmployeeCacheEventListener(CacheManager cacheManager){
        this.cacheManager = cacheManager;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleEvictEmployeeOnCommit(EmployeeUpdatedEvent event){
        cacheManager.getCache("employees").evictIfPresent(event.EmployeeId());
        System.out.println("Employee cache evicted successfully after commit for id : "+event.EmployeeId());
    }
}
