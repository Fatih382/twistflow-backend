package com.twistflow.backend.controller;

import com.twistflow.backend.model.Craftsman;
import com.twistflow.backend.service.CraftsmanService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/craftsmen")
@CrossOrigin(origins = "*")
public class CraftsmanController {

    private final CraftsmanService service;

    public CraftsmanController(CraftsmanService service) {
        this.service = service;
    }

    // DTO (wadah penerima JSON saat tambah pengrajin baru)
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
}