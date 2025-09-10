package com.osaebros.alchemyBackend.repository;

import com.osaebros.alchemyBackend.entity.Drink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DrinkRepository extends JpaRepository<Drink, Long> {

    // Custom query methods can be defined here if needed
    // For example, to find a drink by its name:
     Optional<Drink> findByDrinkName(String drinkName);
}
