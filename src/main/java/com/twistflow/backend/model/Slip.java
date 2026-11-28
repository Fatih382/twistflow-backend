package com.twistflow.backend.model;

import java.util.List;

public class Slip {

    private String number;
    private String period;
    private String craftsmanName;
    private String subtitle;
    private List<SlipLine> lines;
    private long total;
    private int rejectedPcs;
    private boolean paid;

    public Slip() {
    }

    public Slip(String number, String period, String craftsmanName, String subtitle,
            List<SlipLine> lines, long total, int rejectedPcs, boolean paid) {
        this.number = number;
        this.period = period;
        this.craftsmanName = craftsmanName;
        this.subtitle = subtitle;
        this.lines = lines;
        this.total = total;
        this.rejectedPcs = rejectedPcs;
        this.paid = paid;
    }

    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }

    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }

    public String getCraftsmanName() { return craftsmanName; }
    public void setCraftsmanName(String craftsmanName) { this.craftsmanName = craftsmanName; }

    public String getSubtitle() { return subtitle; }
    public void setSubtitle(String subtitle) { this.subtitle = subtitle; }

    public List<SlipLine> getLines() { return lines; }
    public void setLines(List<SlipLine> lines) { this.lines = lines; }

    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }

    public int getRejectedPcs() { return rejectedPcs; }
    public void setRejectedPcs(int rejectedPcs) { this.rejectedPcs = rejectedPcs; }

    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }
}