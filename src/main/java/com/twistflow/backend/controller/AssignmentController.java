package com.twistflow.backend.controller;

import com.twistflow.backend.model.AssignmentJob;
import com.twistflow.backend.model.PlanLine;
import com.twistflow.backend.model.Recommendation;
import com.twistflow.backend.service.AssignmentService;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assignments")
@CrossOrigin(origins = "*")
public class AssignmentController {

    private final AssignmentService service;

    public AssignmentController(AssignmentService service) {
        this.service = service;
    }

    public record BuildPlanRequest(String orderCode, int totalPcs, List<String> selectedIds) {}
    public record ConfirmRequest(String orderCode, List<PlanLine> plan) {}

    @GetMapping("/jobs")
    public List<AssignmentJob> getAllJobs() {
        return service.getAllJobs();
    }

    @GetMapping("/job")
    public AssignmentJob getJob(@RequestParam(required = false) String orderCode) {
        return service.getJob(orderCode);
    }

    @PostMapping("/jobs")
    public AssignmentJob saveJob(@RequestBody AssignmentJob req) {
        return service.saveJob(req);
    }

    @DeleteMapping("/jobs/{orderCode}")
    public ResponseEntity<Void> deleteJob(@PathVariable String orderCode) {
        return service.deleteJob(orderCode) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @GetMapping("/recommendations")
    public List<Recommendation> recommend(@RequestParam(required = false) String orderCode) {
        return service.recommend(orderCode);
    }

    @PostMapping("/plan")
    public List<PlanLine> buildPlan(@RequestBody BuildPlanRequest req) {
        return service.buildPlan(req.orderCode(), req.totalPcs(), req.selectedIds());
    }

    @GetMapping("/estimate")
    public Map<String, Integer> getEstimateInfo(@RequestParam(required = false) String orderCode) {
        return Map.of(
                "currentEstimateDay", service.getCurrentEstimateDay(orderCode),
                "targetDay", service.getTargetDay(orderCode)
        );
    }

    @GetMapping("/project-estimate")
    public Map<String, Integer> projectEstimateDay(
            @RequestParam(required = false) String orderCode,
            @RequestParam int plannedPcs) {
        return Map.of("projectedEstimateDay", service.projectEstimateDay(orderCode, plannedPcs));
    }

    @PostMapping("/confirm")
    public AssignmentJob confirm(@RequestBody ConfirmRequest req) {
        return service.confirm(req.orderCode(), req.plan());
    }
}