package com.twistflow.backend.service;

import com.twistflow.backend.model.ReportData;
import com.twistflow.backend.repository.ReportDataRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

    private final ReportDataRepository reportRepo;

    public ReportService(ReportDataRepository reportRepo) {
        this.reportRepo = reportRepo;
    }

    public List<String> getPeriods() {
        List<String> periods = new ArrayList<>();
        for (ReportData r : reportRepo.findAll()) {
            periods.add(r.getPeriod());
        }
        return periods;
    }

    public ReportData getReport(String period) {
        return reportRepo.findById(period)
                .orElseGet(() -> reportRepo.findById("Jan – Nov 2026")
                        .orElseGet(() -> reportRepo.findAll().stream().findFirst().orElse(null)));
    }
}