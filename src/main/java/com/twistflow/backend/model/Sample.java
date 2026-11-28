package com.twistflow.backend.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "samples")
public class Sample {

    @Id
    @Column(length = 20)
    private String code; // Contoh: SMP-012

    @Column(nullable = false)
    private String name;

    private String version;
    private String buyer;
    private int workDays;

    @Enumerated(EnumType.STRING)
    private SampleStatus status;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "sample_revisions", joinColumns = @JoinColumn(name = "sample_code"))
    @OrderColumn(name = "rev_index")
    private List<Revision> revisions = new ArrayList<>();

    public Sample() {
    }

    public Sample(String code, String name, String version, String buyer, int workDays,
            SampleStatus status, List<Revision> revisions) {
        this.code = code;
        this.name = name;
        this.version = version;
        this.buyer = buyer;
        this.workDays = workDays;
        this.status = status;
        this.revisions = revisions;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public String getBuyer() { return buyer; }
    public void setBuyer(String buyer) { this.buyer = buyer; }

    public int getWorkDays() { return workDays; }
    public void setWorkDays(int workDays) { this.workDays = workDays; }

    public SampleStatus getStatus() { return status; }
    public void setStatus(SampleStatus status) { this.status = status; }

    public List<Revision> getRevisions() { return revisions; }
    public void setRevisions(List<Revision> revisions) { this.revisions = revisions; }
}