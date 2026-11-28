package com.twistflow.backend.service;

import com.twistflow.backend.model.AssignmentJob;
import com.twistflow.backend.model.Craftsman;
import com.twistflow.backend.model.CustomerOrder;
import com.twistflow.backend.model.PlanLine;
import com.twistflow.backend.model.Recommendation;
import com.twistflow.backend.repository.AssignmentJobRepository;
import com.twistflow.backend.repository.CraftsmanRepository;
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

    public AssignmentJob getJob() {
        return jobRepo.findById(DEFAULT_ORDER)
                .orElseGet(() -> jobRepo.findAll().stream().findFirst().orElse(null));
    }

    /** Menghitung skor rekomendasi pengrajin secara dinamis dari data MySQL. */
    public List<Recommendation> recommend() {
        AssignmentJob job = getJob();
        String requiredSkill = (job != null) ? job.getSkill() : "Aksen";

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
    public List<PlanLine> buildPlan(int totalPcs, List<String> selectedIds) {
        AssignmentJob job = getJob();
        double ropePerPcs = (job != null) ? job.getRopePerPcs() : 2.0;

        List<PlanLine> plan = new ArrayList<>();
        int need = totalPcs;
        for (Recommendation r : recommend()) {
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

    public int getCurrentEstimateDay() {
        CustomerOrder detail = orderService.getDetail(DEFAULT_ORDER);
        return detail != null ? detail.getEstimateDay() : 40;
    }

    public int getTargetDay() {
        CustomerOrder detail = orderService.getDetail(DEFAULT_ORDER);
        return detail != null ? detail.getTargetDays() : 40;
    }

    public int projectEstimateDay(int plannedPcs) {
        AssignmentJob job = getJob();
        int remaining = (job != null) ? job.getRemainingPcs() : 0;
        int current = getCurrentEstimateDay();
        int target = getTargetDay();
        if (current <= target || remaining <= 0) {
            return current;
        }
        double coverage = Math.min(1.0, (double) plannedPcs / remaining);
        return (int) Math.round(current - (current - target) * coverage);
    }

    /** Menyimpan hasil penugasan ke MySQL: kapasitas pengrajin terpakai bertambah & sisa kuota order berkurang. */
    @Transactional
    public AssignmentJob confirm(List<PlanLine> plan) {
        AssignmentJob job = getJob();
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
}