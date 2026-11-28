package com.twistflow.backend.service;

import com.twistflow.backend.model.*;
import com.twistflow.backend.repository.*;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private static final double ROPE_PER_PCS = 2.0;
    private static final double TOLERANCE_PCT = 3.0;

    private final OrderRepository orderRepo;
    private final CraftsmanRepository craftsmanRepo;
    private final QcRecordRepository qcRepo;
    private final MaterialLedgerRepository ledgerRepo;

    public DashboardService(
            OrderRepository orderRepo,
            CraftsmanRepository craftsmanRepo,
            QcRecordRepository qcRepo,
            MaterialLedgerRepository ledgerRepo) {
        this.orderRepo = orderRepo;
        this.craftsmanRepo = craftsmanRepo;
        this.qcRepo = qcRepo;
        this.ledgerRepo = ledgerRepo;
    }

    public List<Kpi> getKpis() {
        List<CustomerOrder> orders = orderRepo.findAll();
        long lateCount = orders.stream().filter(o -> o.getStatus() == Status.TERLAMBAT).count();

        List<Craftsman> craftsmen = craftsmanRepo.findAll();
        long activeCount = craftsmen.stream().filter(Craftsman::isActive).count();

        List<QcRecord> qcRecords = qcRepo.findAll();
        int totalChecked = 0;
        int totalRejected = 0;
        for (QcRecord r : qcRecords) {
            totalChecked += r.getChecked();
            totalRejected += r.getRejected();
        }
        double rejectRate = totalChecked == 0 ? 0.0 : (totalRejected * 100.0 / totalChecked);

        List<MaterialLedger> ledgers = ledgerRepo.findAll();
        double totalOut = 0;
        double totalDiff = 0;
        int needCheckCount = 0;
        for (MaterialLedger l : ledgers) {
            double diff = l.getOut() - (l.getPcs() * ROPE_PER_PCS) - l.getBack();
            totalOut += l.getOut();
            totalDiff += Math.max(0, diff);
            double pct = l.getOut() <= 0 ? 0 : (diff / l.getOut() * 100.0);
            if (!l.isCleared() && pct > TOLERANCE_PCT) {
                needCheckCount++;
            }
        }
        double materialDiffPct = totalOut <= 0 ? 0.0 : (totalDiff / totalOut * 100.0);

        return List.of(
                new Kpi("Order aktif",
                        String.valueOf(orders.size()),
                        lateCount + " berisiko terlambat",
                        lateCount > 0),
                new Kpi("Pengrajin aktif minggu ini",
                        String.valueOf(activeCount),
                        "dari " + craftsmen.size() + " terdaftar",
                        false),
                new Kpi("Reject rate (30 hari)",
                        formatPercent(rejectRate),
                        "target ≤ 5%",
                        rejectRate > 5.0),
                new Kpi("Selisih bahan",
                        formatPercent(materialDiffPct),
                        needCheckCount + " setoran perlu dicek",
                        needCheckCount > 0)
        );
    }

    public List<OrderSummary> getActiveOrders() {
        List<OrderSummary> list = new ArrayList<>();
        for (CustomerOrder o : orderRepo.findAll()) {
            String meta = formatNumber(o.getQty()) + " pcs · " + o.getBuyer();
            list.add(new OrderSummary(
                    o.getCode(),
                    o.getProduct(),
                    meta,
                    o.getProgress(),
                    o.getTargetProgress(),
                    o.getTodayDay(),
                    o.getTargetDays(),
                    o.getStatus()
            ));
        }
        return list;
    }

    public List<AlertItem> getAlerts() {
        List<AlertItem> alerts = new ArrayList<>();

        for (CustomerOrder o : orderRepo.findAll()) {
            if (o.getStatus() == Status.TERLAMBAT || o.getStatus() == Status.WASPADA) {
                int gap = Math.max(0, o.getTargetProgress() - o.getProgress());
                int extraDays = Math.max(0, o.getEstimateDay() - o.getTargetDays());
                String msg = o.getCode() + " tertinggal " + gap + " poin dari target.";
                if (extraDays > 0) {
                    msg += " Estimasi selesai hari ke-" + o.getEstimateDay() + " (+" + extraDays + " hari).";
                }
                alerts.add(new AlertItem(o.getStatus(), msg));
            }
        }

        List<String> flagged = new ArrayList<>();
        for (MaterialLedger l : ledgerRepo.findAll()) {
            double diff = l.getOut() - (l.getPcs() * ROPE_PER_PCS) - l.getBack();
            double pct = l.getOut() <= 0 ? 0 : (diff / l.getOut() * 100.0);
            if (!l.isCleared() && pct > TOLERANCE_PCT) {
                flagged.add(l.getName() + " (" + formatPercent(pct) + ")");
            }
        }
        if (!flagged.isEmpty()) {
            alerts.add(new AlertItem(Status.WASPADA,
                    flagged.size() + " setoran bahan perlu dicek: " + String.join(" dan ", flagged) + "."));
        }

        return alerts;
    }

    public List<CapacityItem> getCapacities() {
        List<Craftsman> craftsmen = craftsmanRepo.findAll();
        List<String> groups = List.of("Tassel", "Aksen", "Rakit");
        List<CapacityItem> result = new ArrayList<>();

        for (String skill : groups) {
            int totalCap = 0;
            int totalUsed = 0;
            for (Craftsman c : craftsmen) {
                if (c.isActive() && c.getSkills() != null && c.getSkills().contains(skill)) {
                    totalCap += c.getCapacity();
                    totalUsed += c.getUsed();
                }
            }
            int pct = totalCap == 0 ? 0 : (int) Math.round(totalUsed * 100.0 / totalCap);
            result.add(new CapacityItem(skill, pct, pct + "% terpakai"));
        }
        return result;
    }

    private String formatPercent(double val) {
        return String.format("%.1f%%", val).replace('.', ',');
    }

    private String formatNumber(int val) {
        return String.format("%,d", val).replace(',', '.');
    }
}