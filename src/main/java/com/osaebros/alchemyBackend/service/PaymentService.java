package com.osaebros.alchemyBackend.service;

import com.osaebros.alchemyBackend.model.PaymentRequest;
import com.osaebros.alchemyBackend.model.PaymentResponse;

public interface PaymentService {

    PaymentResponse createPaymentIntent(PaymentRequest paymentRequest);

    void confirmPayment(String payload, String signedAuthHeader);
}
