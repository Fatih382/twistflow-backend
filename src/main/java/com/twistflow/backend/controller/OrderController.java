package com.twistflow.backend.controller;

import com.twistflow.backend.model.CustomerOrder;
import com.twistflow.backend.service.OrderService;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @GetMapping
    public List<CustomerOrder> getAll() {
        return service.getAll();
    }

    @GetMapping("/codes")
    public List<String> getOrderCodes() {
        return service.getOrderCodes();
    }

    @GetMapping("/today")
    public LocalDate getToday() {
        return service.getToday();
    }

    @GetMapping("/{code}")
    public ResponseEntity<CustomerOrder> getDetail(@PathVariable String code) {
        CustomerOrder detail = service.getDetail(code);
        return detail != null ? ResponseEntity.ok(detail) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public CustomerOrder createOrder(@RequestBody Map<String, Object> body) {
        String product = (String) body.getOrDefault("product", "Wall Decor Boho 60×80");
        String buyer = (String) body.getOrDefault("buyer", "Brand California");
        int qty = ((Number) body.getOrDefault("qty", 100)).intValue();
        int targetDays = ((Number) body.getOrDefault("targetDays", 40)).intValue();
        LocalDate startDate = body.get("startDate") != null
                ? LocalDate.parse(body.get("startDate").toString())
                : service.getToday();
        return service.createOrder(product, buyer, qty, startDate, targetDays);
    }

    @PutMapping("/{code}/stages")
    public ResponseEntity<CustomerOrder> updateProgress(
            @PathVariable String code,
            @RequestBody Map<String, Object> body) {
        String stageName = (String) body.get("stageName");
        int percent = ((Number) body.getOrDefault("percent", 0)).intValue();
        String delayNote = body.get("delayNote") != null ? body.get("delayNote").toString() : null;
        CustomerOrder updated = service.updateStageProgress(code, stageName, percent, delayNote);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @PutMapping("/{code}/extend")
    public ResponseEntity<CustomerOrder> extendOrder(
            @PathVariable String code,
            @RequestBody Map<String, Object> body) {
        int extraDays = ((Number) body.getOrDefault("extraDays", 3)).intValue();
        String reason = (String) body.getOrDefault("reason", "Penyesuaian kepabeanan & pengiriman");
        CustomerOrder updated = service.extendTargetDays(code, extraDays, reason);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<Void> deleteOrder(@PathVariable String code) {
        return service.deleteOrder(code)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}