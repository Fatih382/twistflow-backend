package com.twistflow.backend.service;

import com.twistflow.backend.model.AssignmentJob;
import com.twistflow.backend.model.Craftsman;
import com.twistflow.backend.model.QcRecord;
import com.twistflow.backend.model.Slip;
import com.twistflow.backend.model.SlipLine;
import com.twistflow.backend.repository.AssignmentJobRepository;
import com.twistflow.backend.repository.CraftsmanRepository;
import com.twistflow.backend.repository.QcRecordRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QcService {

    private static final long TARIF_AKSEN = 3000;
    private static final long TARIF_TASSEL = 1500;
    private static final long BONUS = 15000;
    private static final double BONUS_MAX_REJECT = 2.0;
    private static final double LIMIT = 5.0;
    private static final double ELIMINATION_LIMIT = 10.0;
    private static final String PERIOD_LABEL = "1 – 15 Nov 2026";

    private final QcRecordRepository qcRepo;
    private final CraftsmanRepository craftsmanRepo;
    private final AssignmentJobRepository jobRepo;

    public QcService(
            QcRecordRepository qcRepo,
            CraftsmanRepository craftsmanRepo,
            AssignmentJobRepository jobRepo) {
        this.qcRepo = qcRepo;
        this.craftsmanRepo = craftsmanRepo;
        this.jobRepo = jobRepo;
    }

    public Map<String, Object> getConfig() {
        return Map.of(
                "orderLabel", "ORD-024 · Batch 2 Aksen fringe · pemeriksaan di kantor Bogor sebelum upah dihitung",
                "rejectLimitPercent", LIMIT,
                "periodLabel", PERIOD_LABEL
        );
    }

    public List<QcRecord> getRecords() {
        return qcRepo.findAll();
    }

    @Transactional
    public QcRecord inputQc(String craftsmanId, int checked, int rejected, String cause) {
        int safeChecked = Math.max(0, checked);
        int safeRejected = Math.max(0, Math.min(safeChecked, rejected));
        String cleanCause = (safeRejected == 0 || cause == null || cause.isBlank()) ? "-" : cause.trim();

        QcRecord existing = qcRepo.findById(craftsmanId).orElse(null);
        int prevRejected = (existing != null) ? existing.getRejected() : 0;

        QcRecord saved;
        if (existing != null) {
            existing.setChecked(safeChecked);
            existing.setRejected(safeRejected);
            existing.setCause(cleanCause);
            saved = qcRepo.save(existing);
        } else {
            Craftsman c = craftsmanRepo.findById(craftsmanId).orElse(null);
            String name = (c != null) ? c.getName() : craftsmanId;
            QcRecord created = new QcRecord(craftsmanId, name, safeChecked, safeRejected, cleanCause, 0, false);
            saved = qcRepo.save(created);
        }

        // Tindak lanjut 1 & 2: kembalikan kuota rework ke Penugasan & sinkronkan rejectRate pengrajin
        syncReworkQuota(safeRejected - prevRejected);
        syncCraftsmanPerformance(craftsmanId, safeChecked, safeRejected, cleanCause);
        return saved;
    }

    @Transactional
    public QcRecord updateQc(String craftsmanId, int checked, int rejected, String cause, boolean paid) {
        QcRecord existing = qcRepo.findById(craftsmanId).orElse(null);
        if (existing == null) {
            return null;
        }
        int prevRejected = existing.getRejected();
        int safeChecked = Math.max(0, checked);
        int safeRejected = Math.max(0, Math.min(safeChecked, rejected));
        String cleanCause = (safeRejected == 0 || cause == null || cause.isBlank()) ? "-" : cause.trim();

        existing.setChecked(safeChecked);
        existing.setRejected(safeRejected);
        existing.setCause(cleanCause);
        existing.setPaid(paid);
        QcRecord saved = qcRepo.save(existing);

        syncReworkQuota(safeRejected - prevRejected);
        syncCraftsmanPerformance(craftsmanId, safeChecked, safeRejected, cleanCause);
        return saved;
    }

    @Transactional
    public boolean deleteQc(String craftsmanId) {
        QcRecord existing = qcRepo.findById(craftsmanId).orElse(null);
        if (existing == null) {
            return false;
        }
        syncReworkQuota(-existing.getRejected());
        qcRepo.deleteById(craftsmanId);
        return true;
    }

    /** Mengembalikan unit reject QC ke sisa target batch di Penugasan agar ditugaskan ulang (rework). */
    private void syncReworkQuota(int deltaRejected) {
        if (deltaRejected == 0) {
            return;
        }
        AssignmentJob job = jobRepo.findById("ORD-024")
                .orElseGet(() -> jobRepo.findAll().stream().findFirst().orElse(null));
        if (job != null) {
            job.setRemainingPcs(Math.max(0, job.getRemainingPcs() + deltaRejected));
            jobRepo.save(job);
        }
    }

    /**
     * Memperbarui rejectRate & totalOutput pada master pengrajin serta menerapkan skema:
     * - Reward (reject <= 2%): catatan apresiasi & bonus upah
     * - Punishment / Pembinaan (reject > 5%): peringatan penurunan skor rekomendasi
     * - Eliminasi / Evaluasi Ketat (reject > 10%): catatan rekomendasi nonaktif sementara
     */
    private void syncCraftsmanPerformance(String craftsmanId, int checked, int rejected, String cause) {
        Craftsman c = craftsmanRepo.findById(craftsmanId).orElse(null);
        if (c == null || checked <= 0) {
            return;
        }
        double newRate = Math.round((rejected * 1000.0 / checked)) / 10.0;
        int passed = Math.max(0, checked - rejected);
        c.setRejectRate(newRate);
        c.setTotalOutput(Math.max(c.getTotalOutput(), passed));

        String evalNote;
        if (newRate <= BONUS_MAX_REJECT) {
            evalNote = "[REWARD QC] Reject " + newRate + "% (≤2%): berhak bonus kualitas Rp 15.000.";
        } else if (newRate > ELIMINATION_LIMIT) {
            evalNote = "[ELIMINASI / EVALUASI] Reject " + newRate + "% (>10% · " + cause + "): disarankan nonaktif sementara untuk pembinaan ulang.";
        } else if (newRate > LIMIT) {
            evalNote = "[PUNISHMENT QC] Reject " + newRate + "% (>5% · " + cause + "): penalti skor penugasan & pembinaan simpul.";
        } else {
            evalNote = "[QC NORMAL] Reject " + newRate + "% (dalam batas toleransi 5%).";
        }
        c.setNote(evalNote);
        craftsmanRepo.save(c);
    }

    public Slip buildSlip(String craftsmanId) {
        List<QcRecord> all = qcRepo.findAll();
        int index = 0;
        QcRecord rec = null;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getCraftsmanId().equals(craftsmanId)) {
                rec = all.get(i);
                index = i;
                break;
            }
        }
        if (rec == null) {
            return null;
        }

        Craftsman c = craftsmanRepo.findById(craftsmanId).orElse(null);
        int passed = Math.max(0, rec.getChecked() - rec.getRejected());
        double rate = rec.getChecked() == 0 ? 0 : rec.getRejected() * 100.0 / rec.getChecked();

        List<SlipLine> lines = new ArrayList<>();
        long total = 0;

        long aksen = passed * TARIF_AKSEN;
        lines.add(new SlipLine("Aksen fringe", passed + " pcs lolos × " + formatRupiah(TARIF_AKSEN), aksen));
        total += aksen;

        if (rec.getTasselPcs() > 0) {
            long tassel = rec.getTasselPcs() * TARIF_TASSEL;
            lines.add(new SlipLine("Tassel (batch 1)", rec.getTasselPcs() + " pcs × " + formatRupiah(TARIF_TASSEL), tassel));
            total += tassel;
        }

        if (rec.getChecked() > 0 && rate <= BONUS_MAX_REJECT) {
            lines.add(new SlipLine("Reward kualitas", "reject ≤ 2% (+bonus)", BONUS));
            total += BONUS;
        }

        String craftsmanName = (c != null) ? c.getName() : rec.getName();
        String subtitle = (c != null && c.getSkills() != null)
                ? c.getKecamatan() + " · " + String.join(" & ", c.getSkills())
                : "Pengrajin Bogor";

        return new Slip(
                String.format("SU-2611-%03d", 14 + index),
                PERIOD_LABEL,
                craftsmanName,
                subtitle,
                lines,
                total,
                rec.getRejected(),
                rec.isPaid()
        );
    }

    public List<Slip> buildAllSlips() {
        List<Slip> all = new ArrayList<>();
        for (QcRecord r : qcRepo.findAll()) {
            Slip s = buildSlip(r.getCraftsmanId());
            if (s != null) {
                all.add(s);
            }
        }
        return all;
    }

    @Transactional
    public QcRecord markPaid(String craftsmanId) {
        QcRecord rec = qcRepo.findById(craftsmanId).orElse(null);
        if (rec != null) {
            rec.setPaid(true);
            return qcRepo.save(rec);
        }
        return null;
    }

    private String formatRupiah(long amount) {
        return "Rp " + String.format("%,d", amount).replace(',', '.');
    }
}