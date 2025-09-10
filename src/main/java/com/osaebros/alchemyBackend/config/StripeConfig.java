package com.osaebros.alchemyBackend.config;

import com.stripe.Stripe;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StripeConfig {

    @Value("${stripe.api.key}")
    private String stripeSecretKey;

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeSecretKey;
    }

    public static String getStripeSecretKey() {
        return Stripe.apiKey;
    }

    public static final String PAYMENT_SUCCESS_INTENT = "payment_intent.succeeded";

    public static final String PAYMENT_FAILURE_INTENT =  "payment_intent.payment_failed";
}
