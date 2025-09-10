package com.osaebros.alchemyBackend.service.impl;

import com.osaebros.alchemyBackend.dto.OrderDto;
import com.osaebros.alchemyBackend.dto.OrderItemDto;
import com.osaebros.alchemyBackend.grpc.MicroControllerServiceGrpc;
import com.osaebros.alchemyBackend.service.AlchemyMicroControllerService;
import io.grpc.ManagedChannel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
@NoArgsConstructor
@Slf4j
public class MicroControllerGrpcClient implements AlchemyMicroControllerService {

    @Value("${alchemy.microcontroller.host:192.168.4.105}")
    private String HOST;
    @Value("${alchemy.microcontroller.port:3334}")
    private int PORT;
    private MicroControllerServiceGrpc.MicroControllerServiceStub stub;


    @Override
    public CompletableFuture<Void> dispenseOrder(OrderDto orderDto) {
        return CompletableFuture.runAsync(() -> {
            try {
                String secureHost = HOST != null ? HOST : orderDto.getLocation();
                ManagedChannel channel = io.grpc.ManagedChannelBuilder.forAddress(secureHost, PORT)
                        .usePlaintext()
                        .build();
                MicroControllerServiceGrpc.MicroControllerServiceStub stub = MicroControllerServiceGrpc.newStub(channel);

                com.osaebros.alchemyBackend.grpc.DispenseRequest request = com.osaebros.alchemyBackend.grpc.DispenseRequest.newBuilder()
                        .setOrderId(orderDto.getOrderId())
                        .putAllItems(convertItemsToInstructions(orderDto.getItems()))
                        .build();
                stub.dispenseOrder(request, new io.grpc.stub.StreamObserver<com.osaebros.alchemyBackend.grpc.DispenseResponse>() {
                    @Override
                    public void onNext(com.osaebros.alchemyBackend.grpc.DispenseResponse response) {
                        handleDispenseResponse(response.getOrderId(), response.getStatus());
                    }

                    @Override
                    public void onError(Throwable t) {
                        log.error("Error dispensing order: {}", t.getMessage());
                    }

                    @Override
                    public void onCompleted() {
                        log.info("Order dispense request completed successfully");
                    }
                });


            } catch (Exception e) {
                log.error("Error dispensing order: {}", e.getMessage());
                throw new RuntimeException(e);
            }
        });
    }

    private Map<String, Long> convertItemsToInstructions(List<OrderItemDto> items) {
        return items.stream()
                .collect(java.util.stream.Collectors.toMap(OrderItemDto::getDrinkName, OrderItemDto::getQuantity));
    }

    private void handleDispenseResponse(String orderId, String status) {
        log.info("Dispense response received for orderId: {}, status: {}", orderId, status);
    }

}
