package com.aifoodtracker.backend_api.nutrition;

import jakarta.persistence.*;

@Entity
@Table(name = "nutrition")
public class Nutrition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String dishKey;          // must match the model's class name, e.g. "vadapav"

    private String displayName;      // what the user sees, e.g. "Vada Pav"
    private String servingDescription;
    private int calories;
    private double protein;
    private double carbs;
    private double fat;
    private boolean vegetarian;

    public Nutrition() {}

    public Nutrition(String dishKey, String displayName, String servingDescription,
                     int calories, double protein, double carbs, double fat,
                     boolean vegetarian) {
        this.dishKey = dishKey;
        this.displayName = displayName;
        this.servingDescription = servingDescription;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
        this.vegetarian = vegetarian;
    }

    public Long getId() { return id; }
    public String getDishKey() { return dishKey; }
    public String getDisplayName() { return displayName; }
    public String getServingDescription() { return servingDescription; }
    public int getCalories() { return calories; }
    public double getProtein() { return protein; }
    public double getCarbs() { return carbs; }
    public double getFat() { return fat; }
    public boolean isVegetarian() { return vegetarian; }
}