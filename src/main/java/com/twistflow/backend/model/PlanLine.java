package com.twistflow.backend.model;

public class PlanLine {

    private String craftsmanId;
    private String name;
    private int pcs;
    private double rope;

    public PlanLine() {
    }

    public PlanLine(String craftsmanId, String name, int pcs, double rope) {
        this.craftsmanId = craftsmanId;
        this.name = name;
        this.pcs = pcs;
        this.rope = rope;
    }

    public String getCraftsmanId() { return craftsmanId; }
    public void setCraftsmanId(String craftsmanId) { this.craftsmanId = craftsmanId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getPcs() { return pcs; }
    public void setPcs(int pcs) { this.pcs = pcs; }

    public double getRope() { return rope; }
    public void setRope(double rope) { this.rope = rope; }
}