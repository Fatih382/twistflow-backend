package com.twistflow.backend.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "craftsmen")
public class Craftsman {

    @Id
    @Column(length = 20)
    private String id; // Contoh: P-001, P-002

    @Column(nullable = false)
    private String name;

    private String kecamatan;
    private int joinYear;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "craftsman_skills", joinColumns = @JoinColumn(name = "craftsman_id"))
    @Column(name = "skill")
    private List<String> skills = new ArrayList<>();

    private int capacity;
    private int used;
    private double rejectRate;
    private boolean active;
    private int totalOutput;
    private double ropeDiffPct;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "craftsman_weekly", joinColumns = @JoinColumn(name = "craftsman_id"))
    @OrderColumn(name = "week_index")
    @Column(name = "output_qty")
    private List<Integer> weekly = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "craftsman_days", joinColumns = @JoinColumn(name = "craftsman_id"))
    @OrderColumn(name = "day_index")
    @Column(name = "is_available")
    private List<Boolean> days = new ArrayList<>();

    @Column(length = 500)
    private String note;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "craftsman_history", joinColumns = @JoinColumn(name = "craftsman_id"))
    @OrderColumn(name = "history_index")
    @Column(name = "history_text")
    private List<String> assignmentHistory = new ArrayList<>();

    // 1. Constructor kosong (wajib ada untuk Spring JPA / Hibernate)
    public Craftsman() {
    }

    // 2. Constructor lengkap (dipakai oleh CraftsmanService dan DataSeeder)
    public Craftsman(String id, String name, String kecamatan, int joinYear, List<String> skills,
            int capacity, int used, double rejectRate, boolean active, int totalOutput,
            double ropeDiffPct, List<Integer> weekly, List<Boolean> days, String note,
            List<String> assignmentHistory) {
        this.id = id;
        this.name = name;
        this.kecamatan = kecamatan;
        this.joinYear = joinYear;
        this.skills = skills;
        this.capacity = capacity;
        this.used = used;
        this.rejectRate = rejectRate;
        this.active = active;
        this.totalOutput = totalOutput;
        this.ropeDiffPct = ropeDiffPct;
        this.weekly = weekly;
        this.days = days;
        this.note = note;
        this.assignmentHistory = assignmentHistory;
    }

    // 3. Getter & Setter (dipakai oleh Java dan konverter JSON)
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getKecamatan() {
        return kecamatan;
    }

    public void setKecamatan(String kecamatan) {
        this.kecamatan = kecamatan;
    }

    public int getJoinYear() {
        return joinYear;
    }

    public void setJoinYear(int joinYear) {
        this.joinYear = joinYear;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getUsed() {
        return used;
    }

    public void setUsed(int used) {
        this.used = used;
    }

    public double getRejectRate() {
        return rejectRate;
    }

    public void setRejectRate(double rejectRate) {
        this.rejectRate = rejectRate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getTotalOutput() {
        return totalOutput;
    }

    public void setTotalOutput(int totalOutput) {
        this.totalOutput = totalOutput;
    }

    public double getRopeDiffPct() {
        return ropeDiffPct;
    }

    public void setRopeDiffPct(double ropeDiffPct) {
        this.ropeDiffPct = ropeDiffPct;
    }

    public List<Integer> getWeekly() {
        return weekly;
    }

    public void setWeekly(List<Integer> weekly) {
        this.weekly = weekly;
    }

    public List<Boolean> getDays() {
        return days;
    }

    public void setDays(List<Boolean> days) {
        this.days = days;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public List<String> getAssignmentHistory() {
        return assignmentHistory;
    }

    public void setAssignmentHistory(List<String> assignmentHistory) {
        this.assignmentHistory = assignmentHistory;
    }
}