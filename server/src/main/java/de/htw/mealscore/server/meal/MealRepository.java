package de.htw.mealscore.server.meal;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MealRepository extends JpaRepository<MealServerEntity, Long> {

    List<MealServerEntity> findByUpdatedAtGreaterThanEqualOrderByUpdatedAtAsc(long updatedSince);
}
