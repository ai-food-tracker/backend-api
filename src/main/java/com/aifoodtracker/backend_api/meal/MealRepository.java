package com.aifoodtracker.backend_api.meal;

import com.aifoodtracker.backend_api.auth.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MealRepository extends JpaRepository<Meal, Long> {
    List<Meal> findByUserOrderByLoggedAtDesc(User user);

    // Only finds the meal if it belongs to this user
    Optional<Meal> findByIdAndUser(Long id, User user);
}