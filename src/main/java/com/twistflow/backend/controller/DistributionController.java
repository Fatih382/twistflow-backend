package com.twistflow.backend.controller;

import com.twistflow.backend.model.MaterialLedger;
import com.twistflow.backend.service.DistributionService;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/distributions")
@CrossOrigin(origins = "*")
public class DistributionController {

    private final DistributionService service;

    public DistributionController(DistributionService service) {
        this.service = service;
    }

    public record MaterialOutRequest(double meters) {}
    public record DepositRequest(int pcs, double backMeters) {}
    public record NoteRequest(String note) {}

    @GetMapping
    public List<MaterialLedger> getLedger() {
        return service.getLedger();
    }

    @GetMapping("/config")
    public Map<String, Object> getConfig() {
        return service.getConfig();
    }

    @PostMapping("/{craftsmanId}/out")
    public MaterialLedger addMaterialOut(
            @PathVariable String craftsmanId,
            @RequestBody MaterialOutRequest req) {
        return service.addMaterialOut(craftsmanId, req.meters());
    }

    @PostMapping("/{craftsmanId}/deposit")
    public MaterialLedger addDeposit(
            @PathVariable String craftsmanId,
            @RequestBody DepositRequest req) {
        return service.addDeposit(craftsmanId, req.pcs(), req.backMeters());
    }

    @PutMapping("/{craftsmanId}/mark-fair")
    public ResponseEntity<MaterialLedger> markFair(@PathVariable String craftsmanId) {
        MaterialLedger updated = service.markFair(craftsmanId);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @PutMapping("/{craftsmanId}/note")
    public ResponseEntity<MaterialLedger> saveNote(
            @PathVariable String craftsmanId,
            @RequestBody NoteRequest req) {
        MaterialLedger updated = service.saveNote(craftsmanId, req.note());
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }
}