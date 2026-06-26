package de.htw.mealscore.server.meal;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/meals")
public class MealController {

    private final MealRepository repository;

    public MealController(MealRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<MealDto> getMeals(@RequestParam(required = false) Long updatedSince) {
        List<MealServerEntity> meals = updatedSince == null
                ? repository.findAll()
                : repository.findByUpdatedAtGreaterThanEqualOrderByUpdatedAtAsc(updatedSince);
        return meals.stream().map(MealMapper::toDto).toList();
    }

    @GetMapping("/{id}")
    public MealDto getMeal(@PathVariable Long id) {
        return repository.findById(id)
                .map(MealMapper::toDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Gericht wurde nicht gefunden."));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MealDto createMeal(@Valid @RequestBody MealDto dto) {
        return MealMapper.toDto(repository.save(MealMapper.apply(dto, new MealServerEntity(), System.currentTimeMillis())));
    }

    @PutMapping("/{id}")
    public MealDto updateMeal(@PathVariable Long id, @Valid @RequestBody MealDto dto) {
        MealServerEntity existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Gericht wurde nicht gefunden."));
        return MealMapper.toDto(repository.save(MealMapper.apply(dto, existing, System.currentTimeMillis())));
    }

    @DeleteMapping("/{id}")
    public MealDto archiveMeal(@PathVariable Long id) {
        MealServerEntity existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Gericht wurde nicht gefunden."));
        long now = System.currentTimeMillis();
        existing.setArchived(true);
        existing.setDeletedAt(now);
        existing.setUpdatedAt(now);
        return MealMapper.toDto(repository.save(existing));
    }
}
