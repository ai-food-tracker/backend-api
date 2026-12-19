package com.aifoodtracker.backend_api.nutrition;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NutritionSeeder implements CommandLineRunner {

    private final NutritionRepository repo;

    public NutritionSeeder(NutritionRepository repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (repo.count() > 0) return;   // already loaded

        repo.saveAll(List.of(
                //          key,                  name,                   serving,                    kcal, prot, carb, fat, veg
                new Nutrition("biryani",              "Biryani",              "1 plate (250 g)",          400, 18, 50, 14, false),
                new Nutrition("chai",                 "Chai",                 "1 cup (150 ml)",            70,  2, 10, 2.5, true),
                new Nutrition("chapati",              "Chapati",              "1 medium (40 g)",          100,  3, 18,  2, true),
                new Nutrition("chole_bhature",        "Chole Bhature",        "1 plate (2 bhature)",      600, 16, 75, 28, true),
                new Nutrition("dabeli",               "Dabeli",               "1 piece",                  250,  6, 35, 10, true),
                new Nutrition("dal",                  "Dal",                  "1 bowl (150 g)",           150,  8, 20,  4, true),
                new Nutrition("dhokla",               "Dhokla",               "3 pieces (100 g)",         160,  6, 25,  4, true),
                new Nutrition("dosa",                 "Dosa",                 "1 plain dosa",             170,  4, 28,  5, true),
                new Nutrition("idli",                 "Idli",                 "2 pieces",                 120,  4, 24, 0.5, true),
                new Nutrition("jalebi",               "Jalebi",               "2 pieces (50 g)",          200,  1, 36,  6, true),
                new Nutrition("kathi_rolls",          "Kathi Roll",           "1 roll",                   350, 14, 40, 15, false),
                new Nutrition("kofta",                "Kofta Curry",          "1 bowl (4 pieces)",        300,  8, 18, 22, true),
                new Nutrition("kulfi",                "Kulfi",                "1 piece (80 g)",           180,  4, 20,  9, true),
                new Nutrition("naan",                 "Naan",                 "1 piece (90 g)",           260,  8, 45,  5, true),
                new Nutrition("pakoda",               "Pakoda",               "5 pieces (100 g)",         280,  6, 28, 16, true),
                new Nutrition("pani_puri",            "Pani Puri",            "6 pieces",                 200,  3, 32,  7, true),
                new Nutrition("panner_butter_masala", "Paneer Butter Masala", "1 bowl (200 g)",           350, 14, 12, 28, true),
                new Nutrition("pav_bhaji",            "Pav Bhaji",            "1 plate (2 pav)",          450, 10, 60, 18, true),
                new Nutrition("samosa",               "Samosa",               "1 medium (60 g)",          160,  3, 17,  9, true),
                new Nutrition("vadapav",              "Vada Pav",             "1 piece",                  290,  6, 40, 11, true)
        ));
    }
}