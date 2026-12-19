package com.aifoodtracker.backend_api.meal;

import com.aifoodtracker.backend_api.nutrition.Nutrition;
import com.aifoodtracker.backend_api.nutrition.NutritionRepository;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/meals")
public class ScanController {

    private final MlClient mlClient;
    private final NutritionRepository nutritionRepository;

    public ScanController(MlClient mlClient, NutritionRepository nutritionRepository) {
        this.mlClient = mlClient;
        this.nutritionRepository = nutritionRepository;
    }

    // One suggestion shown to the user: the dish, how sure the model is, and its nutrition
    public record Suggestion(String dishKey, String displayName, double confidence,
                             String serving, int calories, double protein,
                             double carbs, double fat, boolean vegetarian) {}

    @PostMapping(value = "/scan", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> scan(@RequestParam("image") MultipartFile image) {
        if (image.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "No image received"));
        }

        List<MlClient.Prediction> predictions;
        try {
            predictions = mlClient.predict(image);
        } catch (IOException | RestClientException e) {
            return ResponseEntity.status(503)
                    .body(Map.of("error", "Food recognition service is unavailable"));
        }

        List<Suggestion> suggestions = predictions.stream()
                .map(p -> {
                    Optional<Nutrition> n = nutritionRepository.findByDishKey(p.food());
                    return n.map(x -> new Suggestion(x.getDishKey(), x.getDisplayName(),
                            p.confidence(), x.getServingDescription(), x.getCalories(),
                            x.getProtein(), x.getCarbs(), x.getFat(), x.isVegetarian()));
                })
                .flatMap(Optional::stream)
                .toList();

        boolean confident = !suggestions.isEmpty() && suggestions.get(0).confidence() >= 0.5;
        return ResponseEntity.ok(Map.of("suggestions", suggestions, "confident", confident));
    }
}