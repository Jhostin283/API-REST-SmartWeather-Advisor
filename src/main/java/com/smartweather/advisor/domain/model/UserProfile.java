package com.smartweather.advisor.domain.model;

import java.util.Arrays;

public enum UserProfile {
    TOURIST("turista", "tourist"),
    ATHLETE("atleta", "athlete"),
    STUDENT("estudiante", "student"),
    WORKER("trabajador", "worker");

    private final String apiValue;
    private final String legacyValue;

    UserProfile(String apiValue, String legacyValue) {
        this.apiValue = apiValue;
        this.legacyValue = legacyValue;
    }

    public static UserProfile from(String value) {
        return Arrays.stream(values())
                .filter(profile -> profile.matches(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Perfil no soportado: " + value));
    }

    public String apiValue() {
        return apiValue;
    }

    private boolean matches(String value) {
        return name().equalsIgnoreCase(value)
                || apiValue.equalsIgnoreCase(value)
                || legacyValue.equalsIgnoreCase(value);
    }
}
