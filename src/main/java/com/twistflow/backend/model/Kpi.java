package com.twistflow.backend.model;

public class Kpi {

    private String label;
    private String value;
    private String sub;
    private boolean alert;

    public Kpi() {
    }

    public Kpi(String label, String value, String sub, boolean alert) {
        this.label = label;
        this.value = value;
        this.sub = sub;
        this.alert = alert;
    }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public String getSub() { return sub; }
    public void setSub(String sub) { this.sub = sub; }

    public boolean isAlert() { return alert; }
    public void setAlert(boolean alert) { this.alert = alert; }
}