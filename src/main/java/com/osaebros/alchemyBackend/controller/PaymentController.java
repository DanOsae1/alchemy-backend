package com.osaebros.alchemyBackend.controller;

import com.osaebros.alchemyBackend.model.PaymentRequest;
import com.osaebros.alchemyBackend.model.PaymentResponse;
import com.osaebros.alchemyBackend.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequiredArgsConstructor
public class PaymentController implements BaseController {

    private final PaymentService paymentService;

    @PostMapping("/payment/payment-intent")
    public ResponseEntity<PaymentResponse> createPaymentIntent(@RequestBody PaymentRequest paymentRequest) {
        log.info("Creating payment intent...");
        long startTime = System.currentTimeMillis();

        PaymentResponse paymentResponse = paymentService.createPaymentIntent(paymentRequest);

        log.info("Payment intent created successfully. Time taken: {}ms", System.currentTimeMillis() - startTime);
        return ResponseEntity.ok(paymentResponse);
    }

    @PostMapping("/payment/confirm")
    public ResponseEntity<Void> confirmPaymentWebhook(@RequestBody String payload,
                                                      @RequestHeader("Stripe-Signature") String sigHeader) {
        log.info("Confirming payment webhook...");
        long startTime = System.currentTimeMillis();
        paymentService.confirmPayment(payload, sigHeader);
        log.info("Payment confirmed successfully. Time taken: {}ms", System.currentTimeMillis() - startTime);
        return ResponseEntity.ok().build();
    }

}
