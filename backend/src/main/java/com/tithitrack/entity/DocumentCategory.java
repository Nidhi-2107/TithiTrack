package com.tithitrack.entity;

public enum DocumentCategory {
    DRIVING_LICENCE("Driving Licence"),
    VEHICLE_INSURANCE("Vehicle Insurance"),
    PUC_CERTIFICATE("PUC Certificate"),
    PASSPORT("Passport"),
    VEHICLE_REGISTRATION("Vehicle Registration"),
    IDENTITY_DOCUMENT("Identity Document"),
    WARRANTY("Warranty"),
    OTHER("Other");

    private final String displayName;

    DocumentCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
