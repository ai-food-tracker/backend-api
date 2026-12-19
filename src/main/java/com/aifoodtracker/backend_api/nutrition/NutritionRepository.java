package com.aifoodtracker.backend_api.nutrition;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface NutritionRepository extends JpaRepository<Nutrition, Long> {
    Optional<Nutrition> findByDishKey(String dishKey);
}