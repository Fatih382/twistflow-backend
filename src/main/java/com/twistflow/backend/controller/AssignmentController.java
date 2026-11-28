package com.twistflow.backend.controller;

import com.twistflow.backend.model.AssignmentJob;
import com.twistflow.backend.model.PlanLine;
import com.twistflow.backend.model.Recommendation;
import com.twistflow.backend.service.AssignmentService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assignments")
@CrossOrigin(origins = "*")
public class AssignmentController {

    private final AssignmentService service;

    public AssignmentController(AssignmentService service) {
        this.service = service;
    }

    public record BuildPlanRequest(int totalPcs, List<String> selectedIds) {}

    @GetMapping("/job")
    public AssignmentJob getJob() {
        return service.getJob();
    }

    @GetMapping("/recommendations")
    public List<Recommendation> recommend() {
        return service.recommend();
    }

    @PostMapping("/plan")
    public List<PlanLine> buildPlan(@RequestBody BuildPlanRequest req) {
        return service.buildPlan(req.totalPcs(), req.selectedIds());
    }

    @GetMapping("/estimate")
    public Map<String, Integer> getEstimateInfo() {
        return Map.of(
                "currentEstimateDay", service.getCurrentEstimateDay(),
                "targetDay", service.getTargetDay()
        );
    }

    @GetMapping("/project-estimate")
    public Map<String, Integer> projectEstimateDay(@RequestParam int plannedPcs) {
        return Map.of("projectedEstimateDay", service.projectEstimateDay(plannedPcs));
    }

    @PostMapping("/confirm")
    public AssignmentJob confirm(@RequestBody List<PlanLine> plan) {
        return service.confirm(plan);
    }
}