package com.smartweather.advisor.shared.error;

public class UnsupportedProfileException extends RuntimeException {

    private final String profile;

    public UnsupportedProfileException(String profile) {
        super("Perfil no soportado: " + profile);
        this.profile = profile;
    }

    public String profile() {
        return profile;
    }
}
