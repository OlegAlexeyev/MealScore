package de.htw.mealscore.server.meal;

import java.util.Collections;
import java.util.List;

import de.htw.mealscore.server.food.FoodDto;

public final class MealMapper {

    private MealMapper() {
    }

    public static MealDto toDto(MealServerEntity entity) {
        return new MealDto(
                entity.getId(),
                entity.getOwnerDeviceId(),
                entity.getName(),
                entity.getCategory(),
                entity.getNotes(),
                entity.getPortions(),
                entity.getLastScore(),
                entity.isPublicMeal(),
                entity.isArchived(),
                entity.getUpdatedAt(),
                entity.getDeletedAt(),
                entity.getIngredients().stream().map(MealMapper::toDto).toList());
    }

    public static MealServerEntity apply(MealDto dto, MealServerEntity entity, long updatedAt) {
        entity.setOwnerDeviceId(dto.ownerDeviceId());
        entity.setName(dto.name().trim());
        entity.setCategory(dto.category());
        entity.setNotes(dto.notes() == null ? "" : dto.notes());
        entity.setPortions(dto.portions());
        entity.setLastScore(dto.lastScore());
        entity.setPublicMeal(dto.isPublic());
        entity.setArchived(dto.isArchived());
        entity.setUpdatedAt(updatedAt);
        entity.setDeletedAt(dto.deletedAt());
        entity.replaceIngredients(dto.ingredients().stream().map(MealMapper::toEntity).toList());
        return entity;
    }

    private static MealIngredientDto toDto(MealIngredientServerEntity entity) {
        return new MealIngredientDto(
                entity.getAmount(),
                entity.getUnit(),
                entity.getFoodServerId(),
                toFoodSnapshot(entity));
    }

    private static MealIngredientServerEntity toEntity(MealIngredientDto dto) {
        MealIngredientServerEntity entity = new MealIngredientServerEntity();
        entity.setAmount(dto.amount());
        entity.setUnit(dto.unit());
        entity.setFoodServerId(dto.foodServerId());
        FoodDto snapshot = dto.foodSnapshot();
        if (snapshot != null) {
            entity.setSnapshotName(snapshot.name());
            entity.setSnapshotCategory(snapshot.category());
            entity.setSnapshotKcalPer100g(snapshot.kcalPer100g());
            entity.setSnapshotProteinPer100g(snapshot.proteinPer100g());
            entity.setSnapshotCarbsPer100g(snapshot.carbsPer100g());
            entity.setSnapshotFatPer100g(snapshot.fatPer100g());
            entity.setSnapshotFiberPer100g(snapshot.fiberPer100g());
        }
        return entity;
    }

    private static FoodDto toFoodSnapshot(MealIngredientServerEntity entity) {
        if (entity.getSnapshotName() == null) {
            return null;
        }
        return new FoodDto(
                entity.getFoodServerId(),
                null,
                entity.getSnapshotName(),
                entity.getSnapshotCategory(),
                entity.getSnapshotKcalPer100g() == null ? 0.0 : entity.getSnapshotKcalPer100g(),
                entity.getSnapshotProteinPer100g() == null ? 0.0 : entity.getSnapshotProteinPer100g(),
                entity.getSnapshotCarbsPer100g() == null ? 0.0 : entity.getSnapshotCarbsPer100g(),
                entity.getSnapshotFatPer100g() == null ? 0.0 : entity.getSnapshotFatPer100g(),
                entity.getSnapshotFiberPer100g() == null ? 0.0 : entity.getSnapshotFiberPer100g(),
                Collections.emptyList(),
                true,
                false,
                0L,
                null);
    }
}
