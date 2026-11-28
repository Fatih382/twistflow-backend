package com.twistflow.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "assignment_jobs")
public class AssignmentJob {

    @Id
    @Column(length = 20)
    private String orderCode; // Contoh: ORD-024

    private String batchName;
    private String product;
    private String dueDate;
    private int remainingPcs;
    private String skill;
    private double ropePerPcs;

    public AssignmentJob() {
    }

    public AssignmentJob(String orderCode, String batchName, String product, String dueDate,
            int remainingPcs, String skill, double ropePerPcs) {
        this.orderCode = orderCode;
        this.batchName = batchName;
        this.product = product;
        this.dueDate = dueDate;
        this.remainingPcs = remainingPcs;
        this.skill = skill;
        this.ropePerPcs = ropePerPcs;
    }

    public String getOrderCode() { return orderCode; }
    public void setOrderCode(String orderCode) { this.orderCode = orderCode; }

    public String getBatchName() { return batchName; }
    public void setBatchName(String batchName) { this.batchName = batchName; }

    public String getProduct() { return product; }
    public void setProduct(String product) { this.product = product; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public int getRemainingPcs() { return remainingPcs; }
    public void setRemainingPcs(int remainingPcs) { this.remainingPcs = remainingPcs; }

    public String getSkill() { return skill; }
    public void setSkill(String skill) { this.skill = skill; }

    public double getRopePerPcs() { return ropePerPcs; }
    public void setRopePerPcs(double ropePerPcs) { this.ropePerPcs = ropePerPcs; }
}