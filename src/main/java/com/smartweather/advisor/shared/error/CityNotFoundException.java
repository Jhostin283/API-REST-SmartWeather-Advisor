package com.smartweather.advisor.shared.error;

public class CityNotFoundException extends RuntimeException {

    private final String city;

    public CityNotFoundException(String city) {
        super("Ciudad no encontrada: " + city);
        this.city = city;
    }

    public String city() {
        return city;
    }
}
