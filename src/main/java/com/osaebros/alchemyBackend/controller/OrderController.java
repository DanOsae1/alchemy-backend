package com.osaebros.alchemyBackend.controller;

import com.osaebros.alchemyBackend.dto.OrderDto;
import com.osaebros.alchemyBackend.exception.OrderNotFoundException;
import com.osaebros.alchemyBackend.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/order")
public class OrderController implements BaseController {

    private final OrderService orderService;

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDto> getOrderById(@PathVariable String orderId) throws OrderNotFoundException {
        log.info("Fetching order with ID: {}", orderId);
        long startTime = System.currentTimeMillis();
        OrderDto orderDto = orderService.getOrderById(orderId);
        log.info("Order fetched successfully with ID: {} Time taken {}ms", orderId, System.currentTimeMillis() - startTime);
        return ResponseEntity.ok(orderDto);
    }


}
