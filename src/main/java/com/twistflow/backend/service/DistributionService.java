package com.twistflow.backend.service;

import com.twistflow.backend.model.Craftsman;
import com.twistflow.backend.model.MaterialLedger;
import com.twistflow.backend.repository.CraftsmanRepository;
import com.twistflow.backend.repository.MaterialLedgerRepository;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DistributionService {

    private static final double ROPE_PER_PCS = 2.0;
    private static final double TOLERANCE = 3.0;
    private static final int TARGET_PCS = 500;

    private final MaterialLedgerRepository ledgerRepo;
    private final CraftsmanRepository craftsmanRepo;

    public DistributionService(MaterialLedgerRepository ledgerRepo, CraftsmanRepository craftsmanRepo) {
        this.ledgerRepo = ledgerRepo;
        this.craftsmanRepo = craftsmanRepo;
    }

    public Map<String, Object> getConfig() {
        return Map.of(
                "orderLabel", "ORD-024 · Batch 2 Aksen fringe · kebutuhan 2,0 m tali fiber per pcs",
                "ropePerPcs", ROPE_PER_PCS,
                "targetPcs", TARGET_PCS,
                "tolerancePercent", TOLERANCE
        );
    }

    public List<MaterialLedger> getLedger() {
        return ledgerRepo.findAll();
    }

    private MaterialLedger findOrCreate(String craftsmanId) {
        return ledgerRepo.findById(craftsmanId).orElseGet(() -> {
            Craftsman c = craftsmanRepo.findById(craftsmanId).orElse(null);
            String name = (c != null) ? c.getName() : craftsmanId;
            String kec = (c != null) ? c.getKecamatan() : "-";
            return new MaterialLedger(craftsmanId, name, kec, 0, 0, 0, false, "");
        });
    }

    @Transactional
    public MaterialLedger addMaterialOut(String craftsmanId, double meters) {
        MaterialLedger l = findOrCreate(craftsmanId);
        l.setOut(Math.max(0, l.getOut() + meters));
        return ledgerRepo.save(l);
    }

    @Transactional
    public MaterialLedger addDeposit(String craftsmanId, int pcs, double backMeters) {
        MaterialLedger l = findOrCreate(craftsmanId);
        l.setPcs(Math.max(0, l.getPcs() + pcs));
        l.setBack(Math.max(0, l.getBack() + backMeters));
        return ledgerRepo.save(l);
    }

    @Transactional
    public MaterialLedger updateLedger(String craftsmanId, double outMeters, int pcs, double backMeters, boolean cleared) {
        MaterialLedger l = ledgerRepo.findById(craftsmanId).orElse(null);
        if (l == null) {
            return null;
        }
        l.setOut(Math.max(0, outMeters));
        l.setPcs(Math.max(0, pcs));
        l.setBack(Math.max(0, backMeters));
        l.setCleared(cleared);
        return ledgerRepo.save(l);
    }

    @Transactional
    public MaterialLedger markFair(String craftsmanId) {
        MaterialLedger l = ledgerRepo.findById(craftsmanId).orElse(null);
        if (l != null) {
            l.setCleared(true);
            return ledgerRepo.save(l);
        }
        return null;
    }

    @Transactional
    public MaterialLedger saveNote(String craftsmanId, String note) {
        MaterialLedger l = ledgerRepo.findById(craftsmanId).orElse(null);
        if (l != null) {
            l.setNote(note);
            return ledgerRepo.save(l);
        }
        return null;
    }

    @Transactional
    public boolean deleteLedger(String craftsmanId) {
        if (!ledgerRepo.existsById(craftsmanId)) {
            return false;
        }
        ledgerRepo.deleteById(craftsmanId);
        return true;
    }
}