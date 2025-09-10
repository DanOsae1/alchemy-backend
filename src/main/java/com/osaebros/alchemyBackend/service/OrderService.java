package com.osaebros.alchemyBackend.service;

import com.osaebros.alchemyBackend.dto.OrderDto;
import com.osaebros.alchemyBackend.exception.OrderNotFoundException;
import com.osaebros.alchemyBackend.model.OrderRequest;

public interface OrderService {


    OrderDto getOrderById(String orderId) throws OrderNotFoundException;
}
