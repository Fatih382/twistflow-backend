package com.twistflow.backend.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "empowerment_reports")
public class ReportData {

    @Id
    @Column(length = 50)
    private String period; // Contoh: "Jan – Nov 2026"

    private int registered;
    private int active;
    private int pcsDone;
    private double wageMillion;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "report_monthly_wages", joinColumns = @JoinColumn(name = "report_period"))
    @OrderColumn(name = "month_index")
    private List<LabelValue> monthlyWages = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "report_kecamatan", joinColumns = @JoinColumn(name = "report_period"))
    @OrderColumn(name = "kec_index")
    private List<LabelValue> kecamatan = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "report_impacts", joinColumns = @JoinColumn(name = "report_period"))
    @OrderColumn(name = "impact_index")
    private List<ImpactItem> impact = new ArrayList<>();

    public ReportData() {
    }

    public ReportData(String period, int registered, int active, int pcsDone, double wageMillion,
            List<LabelValue> monthlyWages, List<LabelValue> kecamatan, List<ImpactItem> impact) {
        this.period = period;
        this.registered = registered;
        this.active = active;
        this.pcsDone = pcsDone;
        this.wageMillion = wageMillion;
        this.monthlyWages = monthlyWages;
        this.kecamatan = kecamatan;
        this.impact = impact;
    }

    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }

    public int getRegistered() { return registered; }
    public void setRegistered(int registered) { this.registered = registered; }

    public int getActive() { return active; }
    public void setActive(int active) { this.active = active; }

    public int getPcsDone() { return pcsDone; }
    public void setPcsDone(int pcsDone) { this.pcsDone = pcsDone; }

    public double getWageMillion() { return wageMillion; }
    public void setWageMillion(double wageMillion) { this.wageMillion = wageMillion; }

    public List<LabelValue> getMonthlyWages() { return monthlyWages; }
    public void setMonthlyWages(List<LabelValue> monthlyWages) { this.monthlyWages = monthlyWages; }

    public List<LabelValue> getKecamatan() { return kecamatan; }
    public void setKecamatan(List<LabelValue> kecamatan) { this.kecamatan = kecamatan; }

    public List<ImpactItem> getImpact() { return impact; }
    public void setImpact(List<ImpactItem> impact) { this.impact = impact; }
}