package com.twistflow.backend.controller;

import com.twistflow.backend.model.QcRecord;
import com.twistflow.backend.model.Slip;
import com.twistflow.backend.service.QcService;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/qc")
@CrossOrigin(origins = "*")
public class QcController {

    private final QcService service;

    public QcController(QcService service) {
        this.service = service;
    }

    public record InputQcRequest(String craftsmanId, int checked, int rejected, String cause) {}
    public record UpdateQcRequest(int checked, int rejected, String cause, boolean paid) {}

    @GetMapping
    public List<QcRecord> getRecords() {
        return service.getRecords();
    }

    @GetMapping("/config")
    public Map<String, Object> getConfig() {
        return service.getConfig();
    }

    @PostMapping
    public QcRecord inputQc(@RequestBody InputQcRequest req) {
        return service.inputQc(req.craftsmanId(), req.checked(), req.rejected(), req.cause());
    }

    @PutMapping("/{craftsmanId}")
    public ResponseEntity<QcRecord> updateQc(
            @PathVariable String craftsmanId,
            @RequestBody UpdateQcRequest req) {
        QcRecord updated = service.updateQc(craftsmanId, req.checked(), req.rejected(), req.cause(), req.paid());
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{craftsmanId}")
    public ResponseEntity<Void> deleteQc(@PathVariable String craftsmanId) {
        return service.deleteQc(craftsmanId) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @GetMapping("/slips")
    public List<Slip> buildAllSlips() {
        return service.buildAllSlips();
    }

    @GetMapping("/slips/{craftsmanId}")
    public ResponseEntity<Slip> buildSlip(@PathVariable String craftsmanId) {
        Slip slip = service.buildSlip(craftsmanId);
        return slip != null ? ResponseEntity.ok(slip) : ResponseEntity.notFound().build();
    }

    @PutMapping("/{craftsmanId}/pay")
    public ResponseEntity<QcRecord> markPaid(@PathVariable String craftsmanId) {
        QcRecord updated = service.markPaid(craftsmanId);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }
}