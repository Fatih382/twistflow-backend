package com.twistflow.backend.controller;

import com.twistflow.backend.model.Craftsman;
import com.twistflow.backend.repository.CraftsmanRepository;
import com.twistflow.backend.service.CraftsmanService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/craftsmen")
@CrossOrigin(origins = "*")
public class CraftsmanController {

    private final CraftsmanService service;
    private final CraftsmanRepository repo;

    public CraftsmanController(CraftsmanService service, CraftsmanRepository repo) {
        this.service = service;
        this.repo = repo;
    }

    public record CreateCraftsmanRequest(String name, String kecamatan, List<String> skills, int capacity) {}
    public record HistoryRequest(String text) {}

    @GetMapping
    public List<Craftsman> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Craftsman> getById(@PathVariable String id) {
        Craftsman c = service.findById(id);
        return c != null ? ResponseEntity.ok(c) : ResponseEntity.notFound().build();
    }

    @GetMapping("/total-registered")
    public int getTotalRegistered() {
        return service.getTotalRegistered();
    }

    @GetMapping("/kecamatan")
    public List<String> getKecamatan() {
        return service.getKecamatan();
    }

    @PostMapping
    public Craftsman add(@RequestBody CreateCraftsmanRequest req) {
        return service.add(req.name(), req.kecamatan(), req.skills(), req.capacity());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Craftsman> update(@PathVariable String id, @RequestBody Craftsman req) {
        Craftsman existing = service.findById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        if (req.getName() != null && !req.getName().isBlank()) {
            existing.setName(req.getName().trim());
        }
        if (req.getKecamatan() != null && !req.getKecamatan().isBlank()) {
            existing.setKecamatan(req.getKecamatan().trim());
        }
        if (req.getSkills() != null && !req.getSkills().isEmpty()) {
            existing.setSkills(req.getSkills());
        }
        if (req.getCapacity() > 0) {
            existing.setCapacity(req.getCapacity());
        }
        existing.setActive(req.isActive());
        if (req.getNote() != null) {
            existing.setNote(req.getNote());
        }
        if (req.getDays() != null && !req.getDays().isEmpty()) {
            existing.setDays(req.getDays());
        }
        if (req.getAssignmentHistory() != null) {
            existing.setAssignmentHistory(req.getAssignmentHistory());
        }
        return ResponseEntity.ok(repo.save(existing));
    }

    @PutMapping("/{id}/days/{dayIndex}")
    public ResponseEntity<Craftsman> setDayAvailable(
            @PathVariable String id,
            @PathVariable int dayIndex,
            @RequestParam boolean available) {
        Craftsman updated = service.setDayAvailable(id, dayIndex, available);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}/history")
    public List<String> getAssignmentHistory(@PathVariable String id) {
        return service.getAssignmentHistory(id);
    }

    @PostMapping("/{id}/history")
    public List<String> addAssignmentHistory(@PathVariable String id, @RequestBody HistoryRequest req) {
        return service.addAssignmentHistory(id, req.text());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}