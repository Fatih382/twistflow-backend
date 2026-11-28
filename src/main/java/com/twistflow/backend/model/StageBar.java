package com.twistflow.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class StageBar {

    @Column(name = "stage_name")
    private String name;

    @Column(name = "stage_group")
    private String group;

    @Column(name = "start_day")
    private int start;

    @Column(name = "end_day")
    private int end;

    @Column(name = "percent_done")
    private int percent;

    @Column(name = "stage_weight")
    private int weight;

    @Column(name = "stage_qty")
    private int qty;

    public StageBar() {
    }

    public StageBar(String name, String group, int start, int end, int percent, int weight, int qty) {
        this.name = name;
        this.group = group;
        this.start = start;
        this.end = end;
        this.percent = percent;
        this.weight = weight;
        this.qty = qty;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getGroup() { return group; }
    public void setGroup(String group) { this.group = group; }

    public int getStart() { return start; }
    public void setStart(int start) { this.start = start; }

    public int getEnd() { return end; }
    public void setEnd(int end) { this.end = end; }

    public int getPercent() { return percent; }
    public void setPercent(int percent) { this.percent = percent; }

    public int getWeight() { return weight; }
    public void setWeight(int weight) { this.weight = weight; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }
}