package com.osaebros.alchemyBackend.service;

import com.osaebros.alchemyBackend.dto.OrderDto;

import java.util.concurrent.CompletableFuture;

public interface AlchemyMicroControllerService {

    CompletableFuture<Void> dispenseOrder(OrderDto orderDto);


}
