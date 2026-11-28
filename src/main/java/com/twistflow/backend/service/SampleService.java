package com.twistflow.backend.service;

import com.twistflow.backend.model.Revision;
import com.twistflow.backend.model.Sample;
import com.twistflow.backend.model.SampleStatus;
import com.twistflow.backend.model.StockItem;
import com.twistflow.backend.repository.SampleRepository;
import com.twistflow.backend.repository.StockItemRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class SampleService {

    private static final String[] BULAN_ID = {
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    };

    private final SampleRepository sampleRepo;
    private final StockItemRepository stockRepo;

    public SampleService(SampleRepository sampleRepo, StockItemRepository stockRepo) {
        this.sampleRepo = sampleRepo;
        this.stockRepo = stockRepo;
    }

    public List<Sample> getSamples() {
        return sampleRepo.findAll();
    }

    @Transactional
    public Sample addSample(String name, String buyer) {
        String code = generateNextCode();
        String todayStr = formatShortDate(OrderService.SIM_TODAY);
        List<Revision> revisions = new ArrayList<>();
        revisions.add(new Revision("v1", todayStr, "Menunggu", "Sampel baru dibuat."));

        Sample sample = new Sample(
                code,
                name,
                "v1",
                buyer,
                0,
                SampleStatus.DALAM_PENGERJAAN,
                revisions
        );
        return sampleRepo.save(sample);
    }   

    public List<StockItem> getStock() {
        return stockRepo.findAll();
    }

    @Transactional
    public StockItem orderStock(String name) {
        StockItem item = stockRepo.findById(name).orElse(null);
        if (item != null) {
            item.setOrdered(true);
            return stockRepo.save(item);
        }
        return null;
    }

    private String generateNextCode() {
        int max = 14;
        for (Sample s : sampleRepo.findAll()) {
            if (s.getCode() != null && s.getCode().startsWith("SMP-")) {
                try {
                    int num = Integer.parseInt(s.getCode().substring(4));
                    if (num > max) {
                        max = num;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("SMP-%03d", max + 1);
    }

    private String formatShortDate(LocalDate date) {
        return date.getDayOfMonth() + " " + BULAN_ID[date.getMonthValue() - 1];
    }
}