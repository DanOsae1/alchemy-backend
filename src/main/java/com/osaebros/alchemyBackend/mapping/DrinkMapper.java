package com.osaebros.alchemyBackend.mapping;

import com.osaebros.alchemyBackend.dto.DrinkDto;
import com.osaebros.alchemyBackend.entity.Drink;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DrinkMapper {

    DrinkDto toDrinkDto(Drink drink);

    Drink toDrink(DrinkDto drinkDto);
}
