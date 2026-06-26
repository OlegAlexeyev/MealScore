package de.htw.mealscore.server.sync;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import de.htw.mealscore.server.food.FoodMapper;
import de.htw.mealscore.server.food.FoodRepository;
import de.htw.mealscore.server.meal.MealMapper;
import de.htw.mealscore.server.meal.MealRepository;

@RestController
@RequestMapping("/api/sync")
public class SyncController {

    private final FoodRepository foodRepository;
    private final MealRepository mealRepository;

    public SyncController(FoodRepository foodRepository, MealRepository mealRepository) {
        this.foodRepository = foodRepository;
        this.mealRepository = mealRepository;
    }

    @GetMapping
    public SyncDto getSync(@RequestParam(defaultValue = "0") long updatedSince) {
        return new SyncDto(
                foodRepository.findByUpdatedAtGreaterThanEqualOrderByUpdatedAtAsc(updatedSince)
                        .stream()
                        .map(FoodMapper::toDto)
                        .toList(),
                mealRepository.findByUpdatedAtGreaterThanEqualOrderByUpdatedAtAsc(updatedSince)
                        .stream()
                        .map(MealMapper::toDto)
                        .toList(),
                System.currentTimeMillis());
    }
}
