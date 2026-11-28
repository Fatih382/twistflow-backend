package com.twistflow.backend.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "production_orders")
public class CustomerOrder {

    @Id
    @Column(length = 20)
    private String code; // Contoh: ORD-024

    @Column(nullable = false)
    private String product;

    private String buyer;
    private String buyerSub;
    private int qty;
    private String qtySub;
    private LocalDate startDate;
    private int todayDay;
    private int targetDays;
    private int estimateDay;
    private int progress;
    private int targetProgress;

    @Enumerated(EnumType.STRING)
    private Status status;

    @Column(length = 500)
    private String cause;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_stages", joinColumns = @JoinColumn(name = "order_code"))
    @OrderColumn(name = "stage_index")
    private List<StageBar> stages = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_bom_items", joinColumns = @JoinColumn(name = "order_code"))
    @OrderColumn(name = "bom_index")
    private List<BomItem> bom = new ArrayList<>();

    public CustomerOrder() {
    }

    public CustomerOrder(String code, String product, String buyer, String buyerSub, int qty, String qtySub,
            LocalDate startDate, int todayDay, int targetDays, int estimateDay, int progress,
            int targetProgress, Status status, String cause, List<StageBar> stages, List<BomItem> bom) {
        this.code = code;
        this.product = product;
        this.buyer = buyer;
        this.buyerSub = buyerSub;
        this.qty = qty;
        this.qtySub = qtySub;
        this.startDate = startDate;
        this.todayDay = todayDay;
        this.targetDays = targetDays;
        this.estimateDay = estimateDay;
        this.progress = progress;
        this.targetProgress = targetProgress;
        this.status = status;
        this.cause = cause;
        this.stages = stages;
        this.bom = bom;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getProduct() { return product; }
    public void setProduct(String product) { this.product = product; }

    public String getBuyer() { return buyer; }
    public void setBuyer(String buyer) { this.buyer = buyer; }

    public String getBuyerSub() { return buyerSub; }
    public void setBuyerSub(String buyerSub) { this.buyerSub = buyerSub; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public String getQtySub() { return qtySub; }
    public void setQtySub(String qtySub) { this.qtySub = qtySub; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public int getTodayDay() { return todayDay; }
    public void setTodayDay(int todayDay) { this.todayDay = todayDay; }

    public int getTargetDays() { return targetDays; }
    public void setTargetDays(int targetDays) { this.targetDays = targetDays; }

    public int getEstimateDay() { return estimateDay; }
    public void setEstimateDay(int estimateDay) { this.estimateDay = estimateDay; }

    public int getProgress() { return progress; }
    public void setProgress(int progress) { this.progress = progress; }

    public int getTargetProgress() { return targetProgress; }
    public void setTargetProgress(int targetProgress) { this.targetProgress = targetProgress; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getCause() { return cause; }
    public void setCause(String cause) { this.cause = cause; }

    public List<StageBar> getStages() { return stages; }
    public void setStages(List<StageBar> stages) { this.stages = stages; }

    public List<BomItem> getBom() { return bom; }
    public void setBom(List<BomItem> bom) { this.bom = bom; }
}