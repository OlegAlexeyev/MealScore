package de.htw.mealscore.server.meal;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MealDto(
        Long serverId,
        String ownerDeviceId,
        @NotBlank(message = "Gerichtsname darf nicht leer sein.") String name,
        @NotBlank(message = "Kategorie darf nicht leer sein.") String category,
        String notes,
        @Min(value = 1, message = "Portionszahl muss größer als 0 sein.") int portions,
        Double lastScore,
        boolean isPublic,
        boolean isArchived,
        long updatedAt,
        Long deletedAt,
        @NotNull(message = "Zutaten dürfen nicht null sein.") List<@Valid MealIngredientDto> ingredients) {
}
