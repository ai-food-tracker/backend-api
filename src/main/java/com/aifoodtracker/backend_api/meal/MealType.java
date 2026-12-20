package com.aifoodtracker.backend_api.meal;

import java.time.Instant;
import java.time.ZoneId;

public enum MealType {
    BREAKFAST, LUNCH, SNACK, DINNER;

    // 05:00-10:59 breakfast, 11:00-15:59 lunch, 16:00-18:59 snack, 19:00-23:59 dinner,
    // 00:00-04:59 counts as a late-night snack
    public static MealType fromHour(int hour) {
        if (hour >= 5 && hour < 11) return BREAKFAST;
        if (hour >= 11 && hour < 16) return LUNCH;
        if (hour >= 16 && hour < 19) return SNACK;
        if (hour >= 19) return DINNER;
        return SNACK;
    }

    // Fallback when the app doesn't send a type (and for meals logged before this feature)
    public static MealType fromInstant(Instant t) {
        return fromHour(t.atZone(ZoneId.of("Asia/Kolkata")).getHour());
    }

    // Returns null for missing or unknown text
    public static MealType parseOrNull(String s) {
        if (s == null) return null;
        try {
            return valueOf(s.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}