package de.htw.mealscore.server.food;

import java.util.List;

public final class FoodMapper {

    private FoodMapper() {
    }

    public static FoodDto toDto(FoodServerEntity entity) {
        return new FoodDto(
                entity.getId(),
                entity.getOwnerDeviceId(),
                entity.getName(),
                entity.getCategory(),
                entity.getKcalPer100g(),
                entity.getProteinPer100g(),
                entity.getCarbsPer100g(),
                entity.getFatPer100g(),
                entity.getFiberPer100g(),
                List.copyOf(entity.getTags()),
                entity.isPublicFood(),
                entity.isArchived(),
                entity.getUpdatedAt(),
                entity.getDeletedAt());
    }

    public static FoodServerEntity apply(FoodDto dto, FoodServerEntity entity, long updatedAt) {
        entity.setOwnerDeviceId(dto.ownerDeviceId());
        entity.setName(dto.name().trim());
        entity.setCategory(dto.category());
        entity.setKcalPer100g(dto.kcalPer100g());
        entity.setProteinPer100g(dto.proteinPer100g());
        entity.setCarbsPer100g(dto.carbsPer100g());
        entity.setFatPer100g(dto.fatPer100g());
        entity.setFiberPer100g(dto.fiberPer100g());
        entity.setTags(dto.tags());
        entity.setPublicFood(dto.isPublic());
        entity.setArchived(dto.isArchived());
        entity.setUpdatedAt(updatedAt);
        entity.setDeletedAt(dto.deletedAt());
        return entity;
    }
}
