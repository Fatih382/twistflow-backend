package com.twistflow.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class Revision {

    @Column(name = "rev_version")
    private String version;

    @Column(name = "rev_date")
    private String date;

    @Column(name = "rev_status")
    private String status;

    @Column(name = "rev_note", length = 500)
    private String note;

    public Revision() {
    }

    public Revision(String version, String date, String status, String note) {
        this.version = version;
        this.date = date;
        this.status = status;
        this.note = note;
    }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}