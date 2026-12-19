package com.aifoodtracker.backend_api.nutrition;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/nutrition")
public class NutritionController {

    private final NutritionRepository repo;

    public NutritionController(NutritionRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/{dishKey}")
    public ResponseEntity<Nutrition> get(@PathVariable String dishKey) {
        return repo.findByDishKey(dishKey)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}