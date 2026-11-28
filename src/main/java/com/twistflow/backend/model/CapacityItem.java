package com.twistflow.backend.model;

public class CapacityItem {

    private String label;
    private int percent;
    private String text;

    public CapacityItem() {
    }

    public CapacityItem(String label, int percent, String text) {
        this.label = label;
        this.percent = percent;
        this.text = text;
    }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public int getPercent() { return percent; }
    public void setPercent(int percent) { this.percent = percent; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
}