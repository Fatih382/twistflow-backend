package com.twistflow.backend.model;

public enum Status {
    AMAN("Aman"),
    WASPADA("Waspada"),
    TERLAMBAT("Terlambat");

    private final String label;

    Status(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}