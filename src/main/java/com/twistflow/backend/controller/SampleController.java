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

    public record CreateSampleRequest(String name, String buyer) {}

    @GetMapping
    public List<Sample> getSamples() {
        return service.getSamples();
    }

    @PostMapping
    public Sample addSample(@RequestBody CreateSampleRequest req) {
        return service.addSample(req.name(), req.buyer());
    }

    @GetMapping("/stock")
    public List<StockItem> getStock() {
        return service.getStock();
    }

    @PutMapping("/stock/order")
    public ResponseEntity<StockItem> orderStock(@RequestParam String name) {
        StockItem updated = service.orderStock(name);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }
}