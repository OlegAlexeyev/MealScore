package de.htw.mealscore.server.meal;

import de.htw.mealscore.server.food.FoodDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public record MealIngredientDto(
        @PositiveOrZero(message = "Zutatenmenge darf nicht negativ sein.") double amount,
        @NotBlank(message = "Einheit darf nicht leer sein.") String unit,
        Long foodServerId,
        FoodDto foodSnapshot) {
}
