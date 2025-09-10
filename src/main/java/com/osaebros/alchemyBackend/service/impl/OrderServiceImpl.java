package com.osaebros.alchemyBackend.service.impl;

import com.osaebros.alchemyBackend.dto.OrderDto;
import com.osaebros.alchemyBackend.entity.Drink;
import com.osaebros.alchemyBackend.entity.Order;
import com.osaebros.alchemyBackend.entity.OrderItem;
import com.osaebros.alchemyBackend.exception.OrderNotFoundException;
import com.osaebros.alchemyBackend.mapping.OrderMapper;
import com.osaebros.alchemyBackend.repository.DrinkRepository;
import com.osaebros.alchemyBackend.repository.OrderRepository;
import com.osaebros.alchemyBackend.service.OrderService;
import com.osaebros.alchemyBackend.util.DeviceRegistryUtil;
import com.osaebros.grpc.CreateOrderRequest;
import com.osaebros.grpc.CreateOrderResponse;
import com.osaebros.grpc.OrderServiceGrpc;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderServiceImpl extends OrderServiceGrpc.OrderServiceImplBase implements OrderService {

    private final OrderRepository orderRepository;
    private final DrinkRepository drinkRepository;
    private final OrderMapper orderMapper;
    private final DeviceRegistryUtil deviceRegistryUtil;

    private List<Drink> availableDrinks;

    @Override
    @Transactional
    public void createOrder(CreateOrderRequest request, StreamObserver<CreateOrderResponse> responseStreamObserver) {
        log.info("Received gRPC createOrder request: {}", request);

        String idempotencyKey = request.getIdempotencyKey();

        if (!deviceRegistryUtil.isValidRequest(request)) {
            responseStreamObserver.onError(
                    Status.PERMISSION_DENIED.withDescription("Invalid device ID").asException());
            return;
        }

        Optional<Order> existingOrder = orderRepository.findByIdempotencyKey(idempotencyKey);
        if (existingOrder.isPresent()) {
            log.debug("Order with idempotency key {} already exists. Returning existing order ID: {}", idempotencyKey, existingOrder.get().getOrderId());
            CreateOrderResponse response = CreateOrderResponse.newBuilder()
                    .setOrderId(existingOrder.get().getOrderId())
                    .build();
            responseStreamObserver.onNext(response);
            responseStreamObserver.onCompleted();
            return;
        }

        log.info("Processing new order with orderId: {}", idempotencyKey);


        OrderDto orderDto = createOrderToBeProcessed(request);

        CreateOrderResponse response = CreateOrderResponse.newBuilder()
                .setOrderId(orderDto.getOrderId())
                .build();

        responseStreamObserver.onNext(response);
        responseStreamObserver.onCompleted();
        log.info("gRPC createOrder response sent: {}", response);
    }

    private OrderDto createOrderToBeProcessed(CreateOrderRequest request) {
        List<OrderItem> orderItems = request.getItemsMap().entrySet().stream()
                .flatMap(entry -> {
                    String drinkName = entry.getKey();
                    Long quantity = entry.getValue();
                    return convertToDrink(drinkName)
                            .map(drink -> Stream.of(Map.entry(drink, quantity)))
                            .orElseGet(() -> {
                                log.warn("Drink not found: {}", drinkName);
                                return Stream.empty();
                            });
                })
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue))
                .entrySet()
                .stream()
                .map(e -> OrderItem.builder()
                        .drink(e.getKey())
                        .quantity(e.getValue())
                        .build())
                .toList();


        Order order = Order.builder()
                .idempotencyKey(request.getIdempotencyKey())
                .orderId(UUID.randomUUID().toString().replace("-", "").substring(0, 7))
                .items(orderItems)
                .location(request.getDeviceLocation())
                .build();
        orderItems.forEach(item -> item.setOrder(order));
        order.setItems(orderItems);

        log.info("Creating new order with ID: {} and items: {}", order.getOrderId(), orderItems);
        Order createdOrder = orderRepository.save(order);

        OrderDto orderDto = orderMapper.toOrderDto(createdOrder);
        log.info("Created new order with ID: {}", orderDto.getOrderId());
        return orderDto;
    }


    private Optional<Drink> convertToDrink(String drinkName) {
        log.info("Converting drink name {} to Drink entity", drinkName);
        if (availableDrinks == null) {
            availableDrinks = drinkRepository.findAll();
            log.debug("Fetched available drinks from repository: {}", availableDrinks);
        }

        return availableDrinks.stream()
                .filter(d -> d.getDrinkName().matches(drinkName))
                .findFirst()
                .or(() -> getDefaultDrink(drinkName));
    }

    private Optional<Drink> getDefaultDrink(String drinkName) {
        Drink defaultDrink = Drink.builder()
                .drinkName(drinkName)
                .price(BigDecimal.valueOf(new Random().nextDouble(1, 100)))
                .build();

        return Optional.of(drinkRepository.save(defaultDrink));
    }


    @Override
    public OrderDto getOrderById(String orderId) throws OrderNotFoundException {
        log.info("Retrieving order with ID: {}", orderId);
        Optional<Order> orderOptional = orderRepository.findByOrderId(orderId);
        return orderOptional
                .map(orderMapper::toOrderDto)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));
    }


}
