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
import java.util.HashMap;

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

    // What the app sends when the user confirms a dish (mealType is optional)
    public record LogMealRequest(String dishKey, Double portion, String mealType) {}

    // What the app sends when editing a meal. Every field is optional: only what is sent changes.
    public record UpdateMealRequest(String dishKey, Double portion, String mealType) {}

    // What we send back (a plain object, not the database entity)
    public record MealResponse(Long id, String dishKey, String displayName, double portion,
                               int calories, double protein, double carbs, double fat,
                               Instant loggedAt, String mealType, boolean vegetarian) {
        static MealResponse from(Meal m, boolean vegetarian) {
            // Meals logged before meal types existed get one worked out from their time
            String type = (m.getMealType() != null)
                    ? m.getMealType()
                    : MealType.fromInstant(m.getLoggedAt()).name();
            return new MealResponse(m.getId(), m.getDishKey(), m.getDisplayName(), m.getPortion(),
                    m.getCalories(), m.getProtein(), m.getCarbs(), m.getFat(), m.getLoggedAt(), type, vegetarian);
        }
    }

    private static double round1(double v) {
        return Math.round(v * 10) / 10.0;
    }

    private static boolean badPortion(double portion) {
        return portion <= 0 || portion > 5;
    }

    private static final Map<String, String> PORTION_ERROR =
            Map.of("error", "Portion must be more than 0 and at most 5");

    @PostMapping
    public ResponseEntity<?> log(@RequestBody LogMealRequest req, Authentication auth) {
        double portion = (req.portion() == null) ? 1.0 : req.portion();
        if (badPortion(portion)) {
            return ResponseEntity.badRequest().body(PORTION_ERROR);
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

        MealType type = MealType.parseOrNull(req.mealType());
        if (type == null) type = MealType.fromInstant(meal.getLoggedAt());
        meal.setMealType(type.name());

        return ResponseEntity.ok(MealResponse.from(mealRepository.save(meal), n.isVegetarian()));
    }

    @GetMapping
    public List<MealResponse> list(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();

        // Veg status lives in the nutrition table, so look it up once for all dishes
        Map<String, Boolean> vegByDish = new HashMap<>();
        for (Nutrition n : nutritionRepository.findAll()) {
            vegByDish.put(n.getDishKey(), n.isVegetarian());
        }

        return mealRepository.findByUserOrderByLoggedAtDesc(user).stream()
                .map(m -> MealResponse.from(m, vegByDish.getOrDefault(m.getDishKey(), true)))
                .toList();
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @RequestBody UpdateMealRequest req,
                                    Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        Optional<Meal> foundMeal = mealRepository.findByIdAndUser(id, user);
        if (foundMeal.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Meal not found"));
        }
        Meal meal = foundMeal.get();

        String dishKey = (req.dishKey() == null) ? meal.getDishKey() : req.dishKey();
        double portion = (req.portion() == null) ? meal.getPortion() : req.portion();
        if (badPortion(portion)) {
            return ResponseEntity.badRequest().body(PORTION_ERROR);
        }

        Optional<Nutrition> foundDish = nutritionRepository.findByDishKey(dishKey);
        if (foundDish.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Unknown dish"));
        }
        Nutrition n = foundDish.get();

        if (req.mealType() != null) {
            MealType type = MealType.parseOrNull(req.mealType());
            if (type == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Unknown meal type"));
            }
            meal.setMealType(type.name());
        }

        // Recalculate the saved nutrition for the (possibly new) dish and portion
        meal.setDishKey(n.getDishKey());
        meal.setDisplayName(n.getDisplayName());
        meal.setPortion(portion);
        meal.setCalories((int) Math.round(n.getCalories() * portion));
        meal.setProtein(round1(n.getProtein() * portion));
        meal.setCarbs(round1(n.getCarbs() * portion));
        meal.setFat(round1(n.getFat() * portion));

        return ResponseEntity.ok(MealResponse.from(mealRepository.save(meal), n.isVegetarian()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        Optional<Meal> found = mealRepository.findByIdAndUser(id, user);
        if (found.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Meal not found"));
        }
        mealRepository.delete(found.get());
        return ResponseEntity.noContent().build();
    }
}