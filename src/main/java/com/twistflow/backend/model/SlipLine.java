package com.twistflow.backend.model;

public class SlipLine {

    private String item;
    private String calc;
    private long amount;

    public SlipLine() {
    }

    public SlipLine(String item, String calc, long amount) {
        this.item = item;
        this.calc = calc;
        this.amount = amount;
    }

    public String getItem() { return item; }
    public void setItem(String item) { this.item = item; }

    public String getCalc() { return calc; }
    public void setCalc(String calc) { this.calc = calc; }

    public long getAmount() { return amount; }
    public void setAmount(long amount) { this.amount = amount; }
}