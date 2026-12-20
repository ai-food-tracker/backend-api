package com.aifoodtracker.backend_api.meal;

import com.aifoodtracker.backend_api.auth.User;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "meals")
public class Meal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    private String dishKey;
    private String displayName;
    private double portion;      // 1.0 = one normal serving
    private int calories;
    private double protein;
    private double carbs;
    private double fat;
    private Instant loggedAt;
    private String mealType;     // BREAKFAST, LUNCH, SNACK or DINNER (null for old meals)

    public Meal() {}

    public Meal(User user, String dishKey, String displayName, double portion,
                int calories, double protein, double carbs, double fat) {
        this.user = user;
        this.dishKey = dishKey;
        this.displayName = displayName;
        this.portion = portion;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
        this.loggedAt = Instant.now();
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public String getDishKey() { return dishKey; }
    public String getDisplayName() { return displayName; }
    public double getPortion() { return portion; }
    public int getCalories() { return calories; }
    public double getProtein() { return protein; }
    public double getCarbs() { return carbs; }
    public double getFat() { return fat; }
    public Instant getLoggedAt() { return loggedAt; }
    public String getMealType() { return mealType; }

    public void setDishKey(String dishKey) { this.dishKey = dishKey; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public void setPortion(double portion) { this.portion = portion; }
    public void setCalories(int calories) { this.calories = calories; }
    public void setProtein(double protein) { this.protein = protein; }
    public void setCarbs(double carbs) { this.carbs = carbs; }
    public void setFat(double fat) { this.fat = fat; }
    public void setMealType(String mealType) { this.mealType = mealType; }
}