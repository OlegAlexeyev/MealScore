package de.htw.mealscore.server.food;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FoodRepository extends JpaRepository<FoodServerEntity, Long> {

    List<FoodServerEntity> findByUpdatedAtGreaterThanEqualOrderByUpdatedAtAsc(long updatedSince);
}
