package com.twistflow.backend.controller;

import com.twistflow.backend.model.*;
import com.twistflow.backend.service.DashboardService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping("/kpis")
    public List<Kpi> getKpis() {
        return service.getKpis();
    }

    @GetMapping("/orders")
    public List<OrderSummary> getActiveOrders() {
        return service.getActiveOrders();
    }

    @GetMapping("/alerts")
    public List<AlertItem> getAlerts() {
        return service.getAlerts();
    }

    @GetMapping("/capacities")
    public List<CapacityItem> getCapacities() {
        return service.getCapacities();
    }
}