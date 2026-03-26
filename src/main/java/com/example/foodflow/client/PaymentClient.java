package com.example.foodflow.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@FeignClient(name = "payment-service", url = "${payment.service.url:http://localhost:8082}")
public interface PaymentClient {

    @PostMapping("/api/payments/process")
    boolean processPayment(@RequestParam("userId") Long userId, @RequestParam("amount") BigDecimal amount);

}