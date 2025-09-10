package com.osaebros.alchemyBackend.service.impl;

import com.osaebros.alchemyBackend.entity.Order;
import com.osaebros.alchemyBackend.exception.OrderNotFoundException;
import com.osaebros.alchemyBackend.mapping.OrderMapper;
import com.osaebros.alchemyBackend.model.OrderStatus;
import com.osaebros.alchemyBackend.model.PaymentRequest;
import com.osaebros.alchemyBackend.model.PaymentResponse;
import com.osaebros.alchemyBackend.repository.OrderRepository;
import com.osaebros.alchemyBackend.service.AlchemyMicroControllerService;
import com.osaebros.alchemyBackend.service.PaymentService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import com.stripe.param.PaymentIntentCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static com.osaebros.alchemyBackend.config.StripeConfig.*;
import static com.osaebros.alchemyBackend.model.OrderStatus.FAILED;
import static com.osaebros.alchemyBackend.model.OrderStatus.PAID;


@RequiredArgsConstructor
@Service
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final OrderRepository orderRepository;
    private final AlchemyMicroControllerService alchemyMicroController;
    private final OrderMapper orderMapper;

    @Override
    public PaymentResponse createPaymentIntent(PaymentRequest paymentRequest) {
        try {
            String orderId = paymentRequest.getOrderId();
            log.info("Creating payment intent for order: {}", orderId);
            Order order = orderRepository.findByOrderId(orderId)
                    .or(this::defaultTestOrder)
                    .orElseThrow(() -> new OrderNotFoundException(
                            "Order not found with ID: " + orderId
                    ));
            //Create a payment intent using the order details


            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount(calculateOrderAmount(order)) // amount in cents
                    .setCurrency("gbp") // or your currency
                    .setDescription("Order #" + order.getOrderId())
                    .build();

            PaymentIntent intent = PaymentIntent.create(params);


            return new PaymentResponse(intent.getClientSecret());
        } catch (Exception e) {
            log.error("Stripe PaymentIntent creation failed", e);
            throw new RuntimeException("Payment processing failed");
        }
    }

    @Override
    public void confirmPayment(String payload, String authsignature) {
        try {
            Event event = Webhook.constructEvent(
                    payload,
                    authsignature,
                    getStripeSecretKey());

            switch (event.getType()) {
                case PAYMENT_FAILURE_INTENT:
                    PaymentIntent failedPaymentIntent = (PaymentIntent) event.getDataObjectDeserializer().getObject().orElseThrow();
                    log.error("PaymentIntent failed: {}", failedPaymentIntent.getId());
                    handlePaymentProcessWebHook(failedPaymentIntent, FAILED);
                    break;
                case PAYMENT_SUCCESS_INTENT:
                    PaymentIntent paymentIntent = (PaymentIntent) event.getDataObjectDeserializer().getObject().orElseThrow();
                    handlePaymentProcessWebHook(paymentIntent, PAID);
                    break;
                default:
                    log.warn("Unhandled event type: {}", event.getType());
            }

        } catch (SignatureVerificationException e) {
            log.error("Stripe signature verification failed", e);
            throw new RuntimeException(e);
        }
    }

    private void handlePaymentProcessWebHook(PaymentIntent paymentIntent, OrderStatus orderStatus) {
        log.info("PaymentIntent was successful: {}", paymentIntent.getId());
        String orderId = paymentIntent.getDescription().replace("Order #", "");
        Optional<Order> orderOptional = orderRepository.findByOrderId(orderId);
        if (orderOptional.isPresent()) {
            Order order = orderOptional.get();
            order.setStatus(orderStatus);
            Order payed = orderRepository.save(order);
            alchemyMicroController.dispenseOrder(orderMapper.toOrderDto(payed))
                    .thenAccept(result -> log.info("Order dispensed successfully: {}", result))
                    .exceptionally(ex -> {
                        log.error("Error dispensing order: {}", ex.getMessage());
                        return null;
                    });
        } else {
            log.warn("Order not found for payment intent: {}", orderId);
        }
    }

    private Optional<? extends Order> defaultTestOrder() {
        return Optional.of(Order.builder()
                .orderId("test-order-id")
                .build());
    }

    private Long calculateOrderAmount(Order order) {
        return 100L;
    }
}


