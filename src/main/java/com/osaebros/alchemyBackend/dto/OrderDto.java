package com.osaebros.alchemyBackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class OrderDto {

    private String orderId;
    private String idempotencyKey;
    private String location;
    private List<OrderItemDto> items;
    private Long subtotal;
    private Long tax;
    private Long total;
    private String status;
    private String createdAt;


}
