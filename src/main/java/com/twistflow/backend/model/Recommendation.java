package com.twistflow.backend.model;

public class Recommendation {

    private String craftsmanId;
    private int rank;
    private String name;
    private String kecamatan;
    private int remaining;
    private int capacity;
    private double rejectRate;
    private int score;

    public Recommendation() {
    }

    public Recommendation(String craftsmanId, int rank, String name, String kecamatan,
            int remaining, int capacity, double rejectRate, int score) {
        this.craftsmanId = craftsmanId;
        this.rank = rank;
        this.name = name;
        this.kecamatan = kecamatan;
        this.remaining = remaining;
        this.capacity = capacity;
        this.rejectRate = rejectRate;
        this.score = score;
    }

    public String getCraftsmanId() { return craftsmanId; }
    public void setCraftsmanId(String craftsmanId) { this.craftsmanId = craftsmanId; }

    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getKecamatan() { return kecamatan; }
    public void setKecamatan(String kecamatan) { this.kecamatan = kecamatan; }

    public int getRemaining() { return remaining; }
    public void setRemaining(int remaining) { this.remaining = remaining; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public double getRejectRate() { return rejectRate; }
    public void setRejectRate(double rejectRate) { this.rejectRate = rejectRate; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
}