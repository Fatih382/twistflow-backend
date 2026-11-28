package com.twistflow.backend.service;

import com.twistflow.backend.model.BomItem;
import com.twistflow.backend.model.CustomerOrder;
import com.twistflow.backend.model.StageBar;
import com.twistflow.backend.model.Status;
import com.twistflow.backend.repository.OrderRepository;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    public static final LocalDate SIM_TODAY = LocalDate.of(2026, 11, 18);
    private static final double OVERLAP = 1.15;

    private final OrderRepository repository;

    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }

    public LocalDate getToday() {
        return SIM_TODAY;
    }

    public List<CustomerOrder> getAll() {
        return repository.findAll();
    }

    public List<String> getOrderCodes() {
        List<String> codes = new ArrayList<>();
        for (CustomerOrder o : repository.findAll()) {
            codes.add(o.getCode());
        }
        return codes;
    }

    public CustomerOrder getDetail(String code) {
        return repository.findById(code).orElse(null);
    }

    @Transactional
    public CustomerOrder updateStageProgress(String code, String stageName, int percent) {
        CustomerOrder order = getDetail(code);
        if (order == null) {
            return null;
        }
        for (StageBar s : order.getStages()) {
            if (s.getName().equals(stageName)) {
                s.setPercent(Math.max(0, Math.min(100, percent)));
            }
        }
        recompute(order);
        return repository.save(order);
    }

    @Transactional
    public CustomerOrder createOrder(String product, String buyer, int qty, LocalDate startDate) {
        String code = generateNextCode();
        LocalDate effectiveStart = (startDate != null) ? startDate : SIM_TODAY;
        int today = (int) Math.max(0, ChronoUnit.DAYS.between(effectiveStart, SIM_TODAY));
        int targetProgress = (int) Math.round(today * 100.0 / 40);

        List<BomItem> defaultBom = new ArrayList<>();
        CustomerOrder ref = getDetail("ORD-024");
        if (ref != null && ref.getBom() != null) {
            for (BomItem b : ref.getBom()) {
                defaultBom.add(new BomItem(b.getPart(), b.getKnot(), b.getMaterial(), b.getPerPcs(), b.getUnit()));
            }
        } else {
            defaultBom.add(new BomItem("Panel makrame utama", "Square knot", "Tali katun 5 mm", 5.0, "m"));
        }

        CustomerOrder order = new CustomerOrder(
                code, product, buyer, "Order baru", qty, product,
                effectiveStart, today, 40, 40, 0, targetProgress,
                Status.AMAN, "Order baru, belum ada progres.",
                createDefaultStages(new int[]{0, 0, 0, 0, 0}, qty),
                defaultBom
        );
        recompute(order);
        return repository.save(order);
    }

    /** Menghitung ulang progres total, estimasi hari selesai, dan status risiko dari persen tiap tahap. */
    public void recompute(CustomerOrder order) {
        double sum = 0;
        for (StageBar s : order.getStages()) {
            sum += s.getWeight() * s.getPercent() / 100.0;
        }
        int progress = (int) Math.round(sum);
        order.setProgress(progress);

        int estimate;
        if (progress >= 100) {
            estimate = order.getTodayDay();
        } else if (progress <= 0) {
            estimate = order.getTargetDays() + order.getTodayDay();
        } else {
            double pace = (double) progress / Math.max(1, order.getTodayDay()) * OVERLAP;
            estimate = (int) Math.round(order.getTodayDay() + (100 - progress) / pace);
        }
        order.setEstimateDay(estimate);

        Status status;
        if (estimate > order.getTargetDays() + 3) {
            status = Status.TERLAMBAT;
        } else if (estimate > order.getTargetDays()) {
            status = Status.WASPADA;
        } else {
            status = Status.AMAN;
        }
        order.setStatus(status);

        String cause = order.getCause() != null ? order.getCause() : "";
        if (status == Status.AMAN) {
            cause = "Progres sesuai atau lebih cepat dari target.";
        } else if (cause.startsWith("Progres sesuai") || cause.isEmpty()) {
            cause = "Progres tertinggal dari target. Periksa kapasitas dan setoran pengrajin.";
        }
        order.setCause(cause);
    }

    public static List<StageBar> createDefaultStages(int[] pct, int qty) {
        List<StageBar> s = new ArrayList<>();
        s.add(new StageBar("Batch 1 · Tassel", "Kelompok Tassel", 0, 14, pct[0], 21, 0));
        s.add(new StageBar("Batch 2 · Aksen", "Kelompok Aksen", 10, 30, pct[1], 60, qty));
        s.add(new StageBar("Rakit & Finishing", "Kantor Bogor", 26, 36, pct[2], 10, 0));
        s.add(new StageBar("QC & Packing", "Kantor Bogor", 34, 38, pct[3], 5, 0));
        s.add(new StageBar("Kirim ke buyer", "Ekspedisi", 38, 40, pct[4], 4, 0));
        return s;
    }

    private String generateNextCode() {
        int max = 27;
        for (CustomerOrder o : repository.findAll()) {
            if (o.getCode() != null && o.getCode().startsWith("ORD-")) {
                try {
                    int num = Integer.parseInt(o.getCode().substring(4));
                    if (num > max) max = num;
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("ORD-%03d", max + 1);
    }
}