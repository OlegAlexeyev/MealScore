package de.htw.mealscore.server.sync;

import java.util.List;

import de.htw.mealscore.server.food.FoodDto;
import de.htw.mealscore.server.meal.MealDto;

public record SyncDto(
        List<FoodDto> foods,
        List<MealDto> meals,
        long serverTime) {
}
