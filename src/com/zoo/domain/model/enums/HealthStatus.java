package com.zoo.domain.model.enums;

public enum HealthStatus {
    HEALTHY("Healthy"),
    INJURED("Injured"),
    SICK("Sick"),
    RECOVERING("Recovering"),
    CRITICAL("Critical"),
    VACCINATED("Vaccinated");

    private final String displayName;

    HealthStatus(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

    public static HealthStatus fromDisplayName(String displayName) {
        for (HealthStatus status : values()) {
            if (status.displayName.equalsIgnoreCase(displayName)) {
                return status;
            }
        }
        return HEALTHY;
    }
}