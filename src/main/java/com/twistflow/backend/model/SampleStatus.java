package com.twistflow.backend.model;

public enum SampleStatus {
    DISETUJUI("Disetujui"),
    MENUNGGU_BUYER("Menunggu buyer"),
    DALAM_PENGERJAAN("Dalam pengerjaan");

    private final String label;

    SampleStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}