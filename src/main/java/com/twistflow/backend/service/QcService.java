package com.twistflow.backend.service;

import com.twistflow.backend.model.Craftsman;
import com.twistflow.backend.model.QcRecord;
import com.twistflow.backend.model.Slip;
import com.twistflow.backend.model.SlipLine;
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
    private static final String PERIOD_LABEL = "1 – 15 Nov 2026";

    private final QcRecordRepository qcRepo;
    private final CraftsmanRepository craftsmanRepo;

    public QcService(QcRecordRepository qcRepo, CraftsmanRepository craftsmanRepo) {
        this.qcRepo = qcRepo;
        this.craftsmanRepo = craftsmanRepo;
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
        QcRecord existing = qcRepo.findById(craftsmanId).orElse(null);
        if (existing != null) {
            existing.setChecked(Math.max(0, checked));
            existing.setRejected(Math.max(0, Math.min(checked, rejected)));
            existing.setCause(cause);
            return qcRepo.save(existing);
        }

        Craftsman c = craftsmanRepo.findById(craftsmanId).orElse(null);
        String name = (c != null) ? c.getName() : craftsmanId;
        QcRecord created = new QcRecord(craftsmanId, name, Math.max(0, checked),
                Math.max(0, Math.min(checked, rejected)), cause, 0, false);
        return qcRepo.save(created);
    }

    @Transactional
    public QcRecord updateQc(String craftsmanId, int checked, int rejected, String cause, boolean paid) {
        QcRecord existing = qcRepo.findById(craftsmanId).orElse(null);
        if (existing == null) {
            return null;
        }
        int safeChecked = Math.max(0, checked);
        int safeRejected = Math.max(0, Math.min(safeChecked, rejected));
        existing.setChecked(safeChecked);
        existing.setRejected(safeRejected);
        existing.setCause(safeRejected == 0 ? "-" : cause);
        existing.setPaid(paid);
        return qcRepo.save(existing);
    }

    @Transactional
    public boolean deleteQc(String craftsmanId) {
        if (!qcRepo.existsById(craftsmanId)) {
            return false;
        }
        qcRepo.deleteById(craftsmanId);
        return true;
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
            lines.add(new SlipLine("Bonus kualitas", "reject ≤ 2%", BONUS));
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