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
    private static final int CUSTOMS_BUFFER_DAYS = 3;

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
        return updateStageProgress(code, stageName, percent, null);
    }

    @Transactional
    public CustomerOrder updateStageProgress(String code, String stageName, int percent, String delayNote) {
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
        if (delayNote != null && !delayNote.isBlank() && order.getStatus() != Status.AMAN) {
            order.setCause("Kendala lapangan (" + stageName + "): " + delayNote.trim() + " — " + order.getCause());
        }
        return repository.save(order);
    }

    @Transactional
    public CustomerOrder extendTargetDays(String code, int extraDays, String reason) {
        CustomerOrder order = getDetail(code);
        if (order == null || extraDays <= 0) {
            return order;
        }
        int newTarget = order.getTargetDays() + extraDays;
        order.setTargetDays(newTarget);
        List<StageBar> stages = order.getStages();
        if (stages != null && !stages.isEmpty()) {
            StageBar last = stages.get(stages.size() - 1);
            last.setEnd(newTarget);
        }
        recompute(order);
        if (reason != null && !reason.isBlank()) {
            order.setCause("Penyesuaian jadwal (+" + extraDays + " hari): " + reason.trim() + ". " + order.getCause());
        }
        return repository.save(order);
    }

    @Transactional
    public CustomerOrder createOrder(String product, String buyer, int qty, LocalDate startDate) {
        return createOrder(product, buyer, qty, startDate, 40);
    }

    @Transactional
    public CustomerOrder createOrder(String product, String buyer, int qty, LocalDate startDate, int targetDays) {
        String code = generateNextCode();
        LocalDate effectiveStart = (startDate != null) ? startDate : SIM_TODAY;
        int effTarget = targetDays > 0 ? targetDays : 40;
        int today = (int) Math.max(0, ChronoUnit.DAYS.between(effectiveStart, SIM_TODAY));
        int targetProgress = (int) Math.min(100, Math.round(today * 100.0 / effTarget));

        List<BomItem> bom = buildBomForProduct(product);

        CustomerOrder order = new CustomerOrder(
                code, product.trim(), buyer, "Ekspor · custom desain", qty, product.trim(),
                effectiveStart, today, effTarget, effTarget, 0, targetProgress,
                Status.AMAN, "Order baru, belum ada progres.",
                createDefaultStages(new int[]{0, 0, 0, 0, 0}, qty, effTarget),
                bom
        );
        recompute(order);
        return repository.save(order);
    }

    @Transactional
    public boolean deleteOrder(String code) {
        if (!repository.existsById(code)) {
            return false;
        }
        repository.deleteById(code);
        return true;
    }

    private List<BomItem> buildBomForProduct(String product) {
        String lower = product != null ? product.toLowerCase() : "";
        List<BomItem> list = new ArrayList<>();
        if (lower.contains("plant") || lower.contains("hanger")) {
            list.add(new BomItem("Tali gantung utama", "Spiral + square knot", "Tali katun 5 mm", 4.5, "m"));
            list.add(new BomItem("Keranjang pot", "Gathering knot", "Benang katun (tassel)", 2.0, "m"));
            list.add(new BomItem("Ring gantungan", "Lark's head", "Kayu penggantung 50 cm", 1.0, "pcs"));
            return list;
        }
        if (lower.contains("keychain") || lower.contains("tassel")) {
            list.add(new BomItem("Rumbai tassel utama", "Wrapping knot", "Benang katun (tassel)", 1.5, "m"));
            list.add(new BomItem("Tali gantungan", "Square knot", "Benang fiber daur ulang", 0.8, "m"));
            return list;
        }
        if (lower.contains("bag") || lower.contains("tas")) {
            list.add(new BomItem("Badan tas makrame", "Alternating square knot", "Tali katun 5 mm", 8.0, "m"));
            list.add(new BomItem("Handle & aksen", "Half hitch", "Benang fiber daur ulang", 2.5, "m"));
            return list;
        }
        CustomerOrder ref = getDetail("ORD-024");
        if (ref != null && ref.getBom() != null && !ref.getBom().isEmpty()) {
            for (BomItem b : ref.getBom()) {
                list.add(new BomItem(b.getPart(), b.getKnot(), b.getMaterial(), b.getPerPcs(), b.getUnit()));
            }
        } else {
            list.add(new BomItem("Panel makrame utama", "Square knot + spiral", "Tali katun 5 mm", 6.5, "m"));
            list.add(new BomItem("Tassel (2 per pcs)", "Wrapping knot", "Benang katun (tassel)", 1.2, "m"));
            list.add(new BomItem("Aksen fringe", "Lark's head", "Benang fiber daur ulang", 2.0, "m"));
            list.add(new BomItem("Batang penggantung", "Ikat & jahit", "Kayu penggantung 50 cm", 1.0, "pcs"));
        }
        return list;
    }

    public void recompute(CustomerOrder order) {
        double sum = 0;
        boolean prodDone = true;
        boolean shippingLag = false;

        List<StageBar> stages = order.getStages();
        if (stages != null) {
            for (int i = 0; i < stages.size(); i++) {
                StageBar s = stages.get(i);
                sum += s.getWeight() * s.getPercent() / 100.0;
                if (i < stages.size() - 1 && s.getPercent() < 100) {
                    prodDone = false;
                }
                if (i == stages.size() - 1 && order.getTodayDay() >= s.getStart() && s.getPercent() < 100) {
                    shippingLag = true;
                }
            }
        }

        int progress = (int) Math.round(sum);
        order.setProgress(progress);

        int estimate;
        if (progress >= 100) {
            estimate = order.getTodayDay();
        } else if (progress <= 0) {
            estimate = order.getTargetDays() + Math.max(1, order.getTodayDay());
        } else {
            double pace = (double) progress / Math.max(1, order.getTodayDay()) * OVERLAP;
            estimate = (int) Math.round(order.getTodayDay() + (100 - progress) / pace);
        }
        if (shippingLag && estimate <= order.getTargetDays()) {
            estimate = order.getTargetDays() + CUSTOMS_BUFFER_DAYS;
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

        int delayDays = Math.max(0, estimate - order.getTargetDays());
        if (status == Status.AMAN) {
            order.setCause("Progres produksi & jadwal kepabeanan ekspor sesuai target (" + order.getTargetDays() + " hari).");
        } else if (prodDone || shippingLag) {
            order.setCause("Keterlambatan pasca-produksi (+" + delayDays + " hari): hambatan pengiriman ke buyer / proses kepabeanan & bea cukai ekspor.");
        } else {
            order.setCause("Progres produksi tertinggal (+" + delayDays + " hari) sehingga berisiko memangkas waktu pengiriman & kepabeanan ekspor.");
        }
    }

    public static List<StageBar> createDefaultStages(int[] pct, int qty) {
        return createDefaultStages(pct, qty, 40);
    }

    public static List<StageBar> createDefaultStages(int[] pct, int qty, int targetDays) {
        int d1 = Math.max(1, (int) Math.round(targetDays * 0.35));
        int d2Start = Math.max(1, (int) Math.round(targetDays * 0.25));
        int d2End = Math.max(d2Start + 1, (int) Math.round(targetDays * 0.72));
        int d3Start = Math.max(1, (int) Math.round(targetDays * 0.62));
        int d3End = Math.max(d3Start + 1, (int) Math.round(targetDays * 0.85));
        int d4Start = Math.max(1, (int) Math.round(targetDays * 0.80));
        int d4End = Math.max(d4Start + 1, (int) Math.round(targetDays * 0.90));
        int d5Start = Math.max(1, (int) Math.round(targetDays * 0.90));

        List<StageBar> s = new ArrayList<>();
        s.add(new StageBar("Batch 1 · Tassel", "Kelompok Tassel", 0, d1, pct[0], 21, 0));
        s.add(new StageBar("Batch 2 · Aksen", "Kelompok Aksen", d2Start, d2End, pct[1], 60, qty));
        s.add(new StageBar("Rakit & Finishing", "Kantor Bogor", d3Start, d3End, pct[2], 10, 0));
        s.add(new StageBar("QC & Packing", "Kantor Bogor", d4Start, d4End, pct[3], 5, 0));
        s.add(new StageBar("Kirim & Kepabeanan", "Ekspedisi & Bea Cukai", d5Start, targetDays, pct[4], 4, 0));
        return s;
    }

    private String generateNextCode() {
        int max = 27;
        for (CustomerOrder o : repository.findAll()) {
            if (o.getCode() != null && o.getCode().startsWith("ORD-")) {
                try {
                    int num = Integer.parseInt(o.getCode().substring(4));
                    if (num > max) {
                        max = num;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("ORD-%03d", max + 1);
    }
}