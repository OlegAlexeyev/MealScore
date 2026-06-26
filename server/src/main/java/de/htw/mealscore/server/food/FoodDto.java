package de.htw.mealscore.server.food;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record FoodDto(
        Long serverId,
        String ownerDeviceId,
        @NotBlank(message = "Name darf nicht leer sein.") String name,
        @NotBlank(message = "Kategorie darf nicht leer sein.") String category,
        @PositiveOrZero(message = "Kalorien dürfen nicht negativ sein.") double kcalPer100g,
        @PositiveOrZero(message = "Protein darf nicht negativ sein.") double proteinPer100g,
        @PositiveOrZero(message = "Kohlenhydrate dürfen nicht negativ sein.") double carbsPer100g,
        @PositiveOrZero(message = "Fett darf nicht negativ sein.") double fatPer100g,
        @PositiveOrZero(message = "Ballaststoffe dürfen nicht negativ sein.") double fiberPer100g,
        @NotNull(message = "Tags dürfen nicht null sein.") List<String> tags,
        boolean isPublic,
        boolean isArchived,
        long updatedAt,
        Long deletedAt) {
}
