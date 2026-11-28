package com.twistflow.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class LabelValue {

    @Column(name = "item_label")
    private String label;

    @Column(name = "item_value")
    private double value;

    public LabelValue() {
    }

    public LabelValue(String label, double value) {
        this.label = label;
        this.value = value;
    }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }
}