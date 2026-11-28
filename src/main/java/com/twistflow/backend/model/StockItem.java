package com.twistflow.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "stock_items")
public class StockItem {

    @Id
    @Column(length = 100)
    private String name; // Contoh: Tali katun 5 mm

    private int stock;
    private int minimum;
    private String unit;
    private boolean ordered;

    // Constructor kosong wajib untuk Spring JPA / Hibernate
    public StockItem() {
    }

    // Constructor lengkap untuk DataSeeder
    public StockItem(String name, int stock, int minimum, String unit, boolean ordered) {
        this.name = name;
        this.stock = stock;
        this.minimum = minimum;
        this.unit = unit;
        this.ordered = ordered;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getMinimum() {
        return minimum;
    }

    public void setMinimum(int minimum) {
        this.minimum = minimum;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public boolean isOrdered() {
        return ordered;
    }

    public void setOrdered(boolean ordered) {
        this.ordered = ordered;
    }
}