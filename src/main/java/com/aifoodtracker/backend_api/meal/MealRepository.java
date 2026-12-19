package com.aifoodtracker.backend_api.meal;

import com.aifoodtracker.backend_api.auth.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MealRepository extends JpaRepository<Meal, Long> {
    List<Meal> findByUserOrderByLoggedAtDesc(User user);
}