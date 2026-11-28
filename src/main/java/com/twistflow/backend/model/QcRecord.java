package com.twistflow.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "qc_records")
public class QcRecord {

    @Id
    @Column(length = 20)
    private String craftsmanId; // Contoh: P-001

    private String name;
    private int checked;
    private int rejected;
    private String cause;
    private int tasselPcs;
    private boolean paid;

    public QcRecord() {
    }

    public QcRecord(String craftsmanId, String name, int checked, int rejected,
            String cause, int tasselPcs, boolean paid) {
        this.craftsmanId = craftsmanId;
        this.name = name;
        this.checked = checked;
        this.rejected = rejected;
        this.cause = cause;
        this.tasselPcs = tasselPcs;
        this.paid = paid;
    }

    public String getCraftsmanId() { return craftsmanId; }
    public void setCraftsmanId(String craftsmanId) { this.craftsmanId = craftsmanId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getChecked() { return checked; }
    public void setChecked(int checked) { this.checked = checked; }

    public int getRejected() { return rejected; }
    public void setRejected(int rejected) { this.rejected = rejected; }

    public String getCause() { return cause; }
    public void setCause(String cause) { this.cause = cause; }

    public int getTasselPcs() { return tasselPcs; }
    public void setTasselPcs(int tasselPcs) { this.tasselPcs = tasselPcs; }

    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }
}