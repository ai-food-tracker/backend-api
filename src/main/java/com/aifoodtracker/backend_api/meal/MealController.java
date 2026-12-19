package com.aifoodtracker.backend_api.meal;

import com.aifoodtracker.backend_api.auth.User;
import com.aifoodtracker.backend_api.auth.UserRepository;
import com.aifoodtracker.backend_api.nutrition.Nutrition;
import com.aifoodtracker.backend_api.nutrition.NutritionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/meals")
public class MealController {

    private final MealRepository mealRepository;
    private final NutritionRepository nutritionRepository;
    private final UserRepository userRepository;

    public MealController(MealRepository mealRepository,
                          NutritionRepository nutritionRepository,
                          UserRepository userRepository) {
        this.mealRepository = mealRepository;
        this.nutritionRepository = nutritionRepository;
        this.userRepository = userRepository;
    }

    // What the app sends when the user confirms a dish
    public record LogMealRequest(String dishKey, Double portion) {}

    // What we send back (a plain object, not the database entity)
    public record MealResponse(Long id, String dishKey, String displayName, double portion,
                               int calories, double protein, double carbs, double fat,
                               Instant loggedAt) {
        static MealResponse from(Meal m) {
            return new MealResponse(m.getId(), m.getDishKey(), m.getDisplayName(), m.getPortion(),
                    m.getCalories(), m.getProtein(), m.getCarbs(), m.getFat(), m.getLoggedAt());
        }
    }

    private static double round1(double v) {
        return Math.round(v * 10) / 10.0;
    }

    @PostMapping
    public ResponseEntity<?> log(@RequestBody LogMealRequest req, Authentication auth) {
        double portion = (req.portion() == null) ? 1.0 : req.portion();
        if (portion <= 0 || portion > 5) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Portion must be more than 0 and at most 5"));
        }

        Optional<Nutrition> found = nutritionRepository.findByDishKey(req.dishKey());
        if (found.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Unknown dish"));
        }

        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        Nutrition n = found.get();

        Meal meal = new Meal(user, n.getDishKey(), n.getDisplayName(), portion,
                (int) Math.round(n.getCalories() * portion),
                round1(n.getProtein() * portion),
                round1(n.getCarbs() * portion),
                round1(n.getFat() * portion));

        return ResponseEntity.ok(MealResponse.from(mealRepository.save(meal)));
    }

    @GetMapping
    public List<MealResponse> list(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        return mealRepository.findByUserOrderByLoggedAtDesc(user)
                .stream().map(MealResponse::from).toList();
    }
}