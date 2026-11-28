package com.twistflow.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ImpactItem {

    @Column(name = "impact_value")
    private String value;

    @Column(name = "impact_label")
    private String label;

    public ImpactItem() {
    }

    public ImpactItem(String value, String label) {
        this.value = value;
        this.label = label;
    }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
}