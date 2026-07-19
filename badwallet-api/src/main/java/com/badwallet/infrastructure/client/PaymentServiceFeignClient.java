package com.badwallet.infrastructure.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "payment-service",
        url = "${services.payment.base-url}"
)
public interface PaymentServiceFeignClient {

    @PostMapping("/api/external/pay")
    PaymentServiceResponse pay(
            @RequestBody PaymentServiceRequest request
    );
}