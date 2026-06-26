package de.htw.mealscore.server.food;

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
@RequestMapping("/api/foods")
public class FoodController {

    private final FoodRepository repository;

    public FoodController(FoodRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<FoodDto> getFoods(@RequestParam(required = false) Long updatedSince) {
        List<FoodServerEntity> foods = updatedSince == null
                ? repository.findAll()
                : repository.findByUpdatedAtGreaterThanEqualOrderByUpdatedAtAsc(updatedSince);
        return foods.stream().map(FoodMapper::toDto).toList();
    }

    @GetMapping("/{id}")
    public FoodDto getFood(@PathVariable Long id) {
        return repository.findById(id)
                .map(FoodMapper::toDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lebensmittel wurde nicht gefunden."));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FoodDto createFood(@Valid @RequestBody FoodDto dto) {
        FoodServerEntity saved = repository.save(FoodMapper.apply(dto, new FoodServerEntity(), System.currentTimeMillis()));
        return FoodMapper.toDto(saved);
    }

    @PutMapping("/{id}")
    public FoodDto updateFood(@PathVariable Long id, @Valid @RequestBody FoodDto dto) {
        FoodServerEntity existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lebensmittel wurde nicht gefunden."));
        return FoodMapper.toDto(repository.save(FoodMapper.apply(dto, existing, System.currentTimeMillis())));
    }

    @DeleteMapping("/{id}")
    public FoodDto archiveFood(@PathVariable Long id) {
        FoodServerEntity existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lebensmittel wurde nicht gefunden."));
        long now = System.currentTimeMillis();
        existing.setArchived(true);
        existing.setDeletedAt(now);
        existing.setUpdatedAt(now);
        return FoodMapper.toDto(repository.save(existing));
    }
}
