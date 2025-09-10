package com.osaebros.alchemyBackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Builder
@NoArgsConstructor
@Data
public class OrderItemDto {

    private String drinkName;
    private long quantity;
    private long price;
    private final String image = "https://images.unsplash.com/photo-1556881286-fc6915169721?w=400";

}
