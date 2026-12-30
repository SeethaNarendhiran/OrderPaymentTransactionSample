package com.seet.orderpaymentapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class OrderPaymentAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderPaymentAppApplication.class, args);
    }

}
