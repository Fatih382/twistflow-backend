package com.twistflow.backend.controller;

import com.twistflow.backend.model.Sample;
import com.twistflow.backend.model.StockItem;
import com.twistflow.backend.service.SampleService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/samples")
@CrossOrigin(origins = "*")
public class SampleController {

    private final SampleService service;

    public SampleController(SampleService service) {
        this.service = service;
    }

    public record CreateSampleRequest(String name, String buyer, String note) {}
    public record UpdateRevisionRequest(String action, String note, int addDays) {}
    public record CreateStockRequest(String name, int stock, int minimum, String unit) {}

    @GetMapping
    public List<Sample> getSamples() {
        return service.getSamples();
    }

    @PostMapping
    public Sample addSample(@RequestBody CreateSampleRequest req) {
        return service.addSample(req.name(), req.buyer(), req.note());
    }

    @PutMapping("/{code}/revisions")
    public ResponseEntity<Sample> updateRevision(@PathVariable String code, @RequestBody UpdateRevisionRequest req) {
        Sample updated = service.updateSampleRevision(code, req.action(), req.note(), req.addDays());
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<Void> deleteSample(@PathVariable String code) {
        return service.deleteSample(code) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @GetMapping("/stock")
    public List<StockItem> getStock() {
        return service.getStock();
    }

    @PostMapping("/stock")
    public StockItem addStockItem(@RequestBody CreateStockRequest req) {
        return service.addStockItem(req.name(), req.stock(), req.minimum(), req.unit());
    }

    @PutMapping("/stock/order")
    public ResponseEntity<StockItem> orderStock(@RequestParam String name) {
        StockItem updated = service.orderStock(name);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @PutMapping("/stock/receive")
    public ResponseEntity<StockItem> receiveStock(@RequestParam String name, @RequestParam int qty) {
        StockItem updated = service.receiveStock(name, qty);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @PutMapping("/stock/adjust")
    public ResponseEntity<StockItem> adjustStock(
            @RequestParam String name,
            @RequestParam int stock,
            @RequestParam int minimum) {
        StockItem updated = service.adjustStock(name, stock, minimum);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/stock")
    public ResponseEntity<Void> deleteStockItem(@RequestParam String name) {
        return service.deleteStockItem(name) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}