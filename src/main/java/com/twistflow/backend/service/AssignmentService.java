package com.twistflow.backend.service;

import com.twistflow.backend.model.AssignmentJob;
import com.twistflow.backend.model.Craftsman;
import com.twistflow.backend.model.CustomerOrder;
import com.twistflow.backend.model.PlanLine;
import com.twistflow.backend.model.Recommendation;
import com.twistflow.backend.repository.AssignmentJobRepository;
import com.twistflow.backend.repository.CraftsmanRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssignmentService {

    private static final String DEFAULT_ORDER = "ORD-024";
    private static final double W_SKILL = 50;
    private static final double W_CAPACITY = 30;
    private static final double W_QUALITY = 20;
    private static final double REJECT_PENALTY = 15;

    private static final String[] BULAN_ID = {
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    };

    private final AssignmentJobRepository jobRepo;
    private final CraftsmanRepository craftsmanRepo;
    private final OrderService orderService;

    public AssignmentService(
            AssignmentJobRepository jobRepo,
            CraftsmanRepository craftsmanRepo,
            OrderService orderService) {
        this.jobRepo = jobRepo;
        this.craftsmanRepo = craftsmanRepo;
        this.orderService = orderService;
    }

    public List<AssignmentJob> getAllJobs() {
        return jobRepo.findAll();
    }

    public AssignmentJob getJob(String orderCode) {
        if (orderCode != null && !orderCode.isBlank()) {
            AssignmentJob found = jobRepo.findById(orderCode).orElse(null);
            if (found != null) {
                return found;
            }
        }
        return jobRepo.findById(DEFAULT_ORDER)
                .orElseGet(() -> jobRepo.findAll().stream().findFirst().orElse(null));
    }

    @Transactional
    public AssignmentJob saveJob(AssignmentJob req) {
        String code = req.getOrderCode() != null ? req.getOrderCode().trim() : "";
        CustomerOrder order = orderService.getDetail(code);

        String product = (req.getProduct() != null && !req.getProduct().isBlank())
                ? req.getProduct().trim()
                : (order != null ? order.getProduct() : "Produk Makrame");

        String dueDate = req.getDueDate();
        if (dueDate == null || dueDate.isBlank()) {
            if (order != null && order.getStartDate() != null) {
                LocalDate due = order.getStartDate().plusDays(Math.max(1, order.getTargetDays() - 3));
                dueDate = formatDate(due);
            } else {
                dueDate = formatDate(OrderService.SIM_TODAY.plusDays(10));
            }
        }

        String skill = (req.getSkill() != null && !req.getSkill().isBlank()) ? req.getSkill().trim() : "Aksen";
        String batchName = (req.getBatchName() != null && !req.getBatchName().isBlank())
                ? req.getBatchName().trim()
                : "Batch · " + skill;
        int remaining = Math.max(0, req.getRemainingPcs());
        double rope = req.getRopePerPcs() > 0 ? req.getRopePerPcs() : 2.0;

        AssignmentJob entity = new AssignmentJob(code, batchName, product, dueDate, remaining, skill, rope);
        return jobRepo.save(entity);
    }

    @Transactional
    public boolean deleteJob(String orderCode) {
        if (orderCode == null || !jobRepo.existsById(orderCode)) {
            return false;
        }
        jobRepo.deleteById(orderCode);
        return true;
    }

    /** Menghitung skor rekomendasi pengrajin secara dinamis dari data MySQL sesuai keahlian batch. */
    public List<Recommendation> recommend(String orderCode) {
        AssignmentJob job = getJob(orderCode);
        String requiredSkill = (job != null && job.getSkill() != null) ? job.getSkill() : "Aksen";

        List<Recommendation> result = new ArrayList<>();
        for (Craftsman c : craftsmanRepo.findAll()) {
            if (!c.isActive() || c.getSkills() == null || !c.getSkills().contains(requiredSkill)) {
                continue;
            }
            int sisa = Math.max(0, c.getCapacity() - c.getUsed());
            double capacityScore = c.getCapacity() == 0 ? 0 : (double) sisa / c.getCapacity();
            double quality = Math.max(0, 100 - c.getRejectRate() * REJECT_PENALTY) / 100.0;
            int score = (int) Math.round(W_SKILL + W_CAPACITY * capacityScore + W_QUALITY * quality);

            result.add(new Recommendation(
                    c.getId(), 0, c.getName(), c.getKecamatan(),
                    sisa, c.getCapacity(), c.getRejectRate(), score
            ));
        }

        result.sort(Comparator.comparingInt(Recommendation::getScore).reversed());

        List<Recommendation> ranked = new ArrayList<>();
        for (int i = 0; i < result.size(); i++) {
            Recommendation r = result.get(i);
            ranked.add(new Recommendation(
                    r.getCraftsmanId(), i + 1, r.getName(), r.getKecamatan(),
                    r.getRemaining(), r.getCapacity(), r.getRejectRate(), r.getScore()
            ));
        }
        return ranked;
    }

    /** Membagi totalPcs ke pengrajin terpilih berdasarkan urutan skor dan sisa kapasitas. */
    public List<PlanLine> buildPlan(String orderCode, int totalPcs, List<String> selectedIds) {
        AssignmentJob job = getJob(orderCode);
        double ropePerPcs = (job != null && job.getRopePerPcs() > 0) ? job.getRopePerPcs() : 2.0;

        List<PlanLine> plan = new ArrayList<>();
        int need = totalPcs;
        for (Recommendation r : recommend(orderCode)) {
            if (need <= 0) {
                break;
            }
            if (selectedIds == null || !selectedIds.contains(r.getCraftsmanId())) {
                continue;
            }
            int pcs = Math.min(r.getRemaining(), need);
            if (pcs > 0) {
                plan.add(new PlanLine(r.getCraftsmanId(), r.getName(), pcs, pcs * ropePerPcs));
                need -= pcs;
            }
        }
        return plan;
    }

    public int getCurrentEstimateDay(String orderCode) {
        String code = resolveOrderCode(orderCode);
        CustomerOrder detail = code != null ? orderService.getDetail(code) : null;
        return detail != null ? detail.getEstimateDay() : 40;
    }

    public int getTargetDay(String orderCode) {
        String code = resolveOrderCode(orderCode);
        CustomerOrder detail = code != null ? orderService.getDetail(code) : null;
        return detail != null ? detail.getTargetDays() : 40;
    }

    public int projectEstimateDay(String orderCode, int plannedPcs) {
        AssignmentJob job = getJob(orderCode);
        int remaining = (job != null) ? job.getRemainingPcs() : 0;
        int current = getCurrentEstimateDay(orderCode);
        int target = getTargetDay(orderCode);
        if (current <= target || remaining <= 0) {
            return current;
        }
        double coverage = Math.min(1.0, (double) plannedPcs / remaining);
        return (int) Math.round(current - (current - target) * coverage);
    }

    /** Menyimpan hasil penugasan ke MySQL: kapasitas pengrajin terpakai bertambah & sisa kuota batch berkurang. */
    @Transactional
    public AssignmentJob confirm(String orderCode, List<PlanLine> plan) {
        AssignmentJob job = getJob(orderCode);
        if (job == null || plan == null) {
            return job;
        }

        int total = 0;
        for (PlanLine line : plan) {
            Craftsman c = craftsmanRepo.findById(line.getCraftsmanId()).orElse(null);
            if (c != null) {
                c.setUsed(c.getUsed() + line.getPcs());
                if (c.getAssignmentHistory() == null) {
                    c.setAssignmentHistory(new ArrayList<>());
                }
                c.getAssignmentHistory().add(0,
                        job.getOrderCode() + " · " + job.getBatchName() + " · " + line.getPcs() + " pcs · baru saja");
                craftsmanRepo.save(c);
            }
            total += line.getPcs();
        }

        job.setRemainingPcs(Math.max(0, job.getRemainingPcs() - total));
        return jobRepo.save(job);
    }

    private String resolveOrderCode(String orderCode) {
        if (orderCode != null && !orderCode.isBlank()) {
            return orderCode;
        }
        AssignmentJob job = getJob(null);
        return job != null ? job.getOrderCode() : DEFAULT_ORDER;
    }

    private String formatDate(LocalDate d) {
        return d.getDayOfMonth() + " " + BULAN_ID[d.getMonthValue() - 1] + " " + d.getYear();
    }
}