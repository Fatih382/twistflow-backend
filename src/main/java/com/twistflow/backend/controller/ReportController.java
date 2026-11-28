package com.twistflow.backend.controller;

import com.twistflow.backend.model.ReportData;
import com.twistflow.backend.service.ReportService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    @GetMapping("/periods")
    public List<String> getPeriods() {
        return service.getPeriods();
    }

    @GetMapping
    public ResponseEntity<ReportData> getReport(
            @RequestParam(defaultValue = "Jan – Nov 2026") String period) {
        ReportData report = service.getReport(period);
        return report != null ? ResponseEntity.ok(report) : ResponseEntity.notFound().build();
    }
}