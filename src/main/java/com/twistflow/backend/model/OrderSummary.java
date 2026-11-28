package com.twistflow.backend.model;

public class OrderSummary {

    private String code;
    private String name;
    private String meta;
    private int progress;
    private int target;
    private int day;
    private int totalDays;
    private Status status;

    public OrderSummary() {
    }

    public OrderSummary(String code, String name, String meta, int progress,
            int target, int day, int totalDays, Status status) {
        this.code = code;
        this.name = name;
        this.meta = meta;
        this.progress = progress;
        this.target = target;
        this.day = day;
        this.totalDays = totalDays;
        this.status = status;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getMeta() { return meta; }
    public void setMeta(String meta) { this.meta = meta; }

    public int getProgress() { return progress; }
    public void setProgress(int progress) { this.progress = progress; }

    public int getTarget() { return target; }
    public void setTarget(int target) { this.target = target; }

    public int getDay() { return day; }
    public void setDay(int day) { this.day = day; }

    public int getTotalDays() { return totalDays; }
    public void setTotalDays(int totalDays) { this.totalDays = totalDays; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}