package com.osaebros.alchemyBackend.mapping;

import com.osaebros.alchemyBackend.dto.OrderDto;
import com.osaebros.alchemyBackend.dto.OrderItemDto;
import com.osaebros.alchemyBackend.entity.Order;
import com.osaebros.alchemyBackend.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "items", source = "items")
    @Mapping(target = "createdAt", dateFormat = "dd-MM-yyyy HH:mm:ss")
    OrderDto toOrderDto(Order order);

    @Mapping(target = "drinkName", source = "drink.drinkName")
    @Mapping(target = "price", source = "drink.price")
    OrderItemDto toOrderItemDto(OrderItem item);

    List<OrderItemDto> toOrderItemDtoList(List<OrderItem> items);
}
