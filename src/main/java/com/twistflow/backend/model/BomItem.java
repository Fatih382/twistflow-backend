package com.twistflow.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class BomItem {

    @Column(name = "part_name")
    private String part;

    @Column(name = "knot_type")
    private String knot;

    @Column(name = "material_name")
    private String material;

    @Column(name = "per_pcs")
    private double perPcs;

    @Column(name = "unit_name")
    private String unit;

    public BomItem() {
    }

    public BomItem(String part, String knot, String material, double perPcs, String unit) {
        this.part = part;
        this.knot = knot;
        this.material = material;
        this.perPcs = perPcs;
        this.unit = unit;
    }

    public String getPart() { return part; }
    public void setPart(String part) { this.part = part; }

    public String getKnot() { return knot; }
    public void setKnot(String knot) { this.knot = knot; }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }

    public double getPerPcs() { return perPcs; }
    public void setPerPcs(double perPcs) { this.perPcs = perPcs; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
}