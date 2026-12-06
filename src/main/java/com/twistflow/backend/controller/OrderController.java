package com.twistflow.backend.controller;

import com.twistflow.backend.model.CustomerOrder;
import com.twistflow.backend.service.OrderService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    public record UpdateStageRequest(String stageName, int percent) {}
    public record CreateOrderRequest(String product, String buyer, int qty, LocalDate startDate, Integer targetDays) {}

    @GetMapping
    public List<CustomerOrder> getAll() {
        return service.getAll();
    }

    @GetMapping("/today")
    public LocalDate getToday() {
        return service.getToday();
    }

    @GetMapping("/codes")
    public List<String> getOrderCodes() {
        return service.getOrderCodes();
    }

    @GetMapping("/{code}")
    public ResponseEntity<CustomerOrder> getDetail(@PathVariable String code) {
        CustomerOrder detail = service.getDetail(code);
        return detail != null ? ResponseEntity.ok(detail) : ResponseEntity.notFound().build();
    }

    @PutMapping("/{code}/stages")
    public ResponseEntity<CustomerOrder> updateStageProgress(
            @PathVariable String code,
            @RequestBody UpdateStageRequest req) {
        CustomerOrder updated = service.updateStageProgress(code, req.stageName(), req.percent());
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public CustomerOrder createOrder(@RequestBody CreateOrderRequest req) {
        int days = (req.targetDays() != null && req.targetDays() > 0) ? req.targetDays() : 40;
        return service.createOrder(req.product(), req.buyer(), req.qty(), req.startDate(), days);
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<Void> deleteOrder(@PathVariable String code) {
        return service.deleteOrder(code) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}