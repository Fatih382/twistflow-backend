package com.twistflow.backend.model;

public class AlertItem {

    private Status level;
    private String text;

    public AlertItem() {
    }

    public AlertItem(Status level, String text) {
        this.level = level;
        this.text = text;
    }

    public Status getLevel() { return level; }
    public void setLevel(Status level) { this.level = level; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
}