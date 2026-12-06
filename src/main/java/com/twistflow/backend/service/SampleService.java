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
        return addSample(name, buyer, "Sampel baru dibuat di kantor Bogor.");
    }

    @Transactional
    public Sample addSample(String name, String buyer, String note) {
        String code = generateNextCode();
        String todayStr = formatShortDate(OrderService.SIM_TODAY);
        String cleanNote = (note == null || note.isBlank()) ? "Sampel baru dibuat di kantor Bogor." : note.trim();

        List<Revision> revisions = new ArrayList<>();
        revisions.add(new Revision("v1", todayStr, "Menunggu", cleanNote));

        Sample sample = new Sample(
                code,
                name.trim(),
                "v1",
                buyer,
                1,
                SampleStatus.DALAM_PENGERJAAN,
                revisions
        );
        return sampleRepo.save(sample);
    }

    @Transactional
    public Sample updateSampleRevision(String code, String action, String note, int addDays) {
        Sample sample = sampleRepo.findById(code).orElse(null);
        if (sample == null) {
            return null;
        }

        String todayStr = formatShortDate(OrderService.SIM_TODAY);
        List<Revision> revs = sample.getRevisions();
        if (revs == null) {
            revs = new ArrayList<>();
            sample.setRevisions(revs);
        }

        int extraDays = Math.max(0, addDays);
        sample.setWorkDays(sample.getWorkDays() + extraDays);

        if ("APPROVE".equalsIgnoreCase(action)) {
            String cleanNote = (note == null || note.isBlank())
                    ? "Disetujui buyer. Siap masuk jalur produksi massal."
                    : note.trim();
            if (!revs.isEmpty()) {
                Revision last = revs.get(revs.size() - 1);
                last.setStatus("Disetujui");
                last.setDate(todayStr);
                last.setNote(cleanNote);
            } else {
                revs.add(new Revision(sample.getVersion(), todayStr, "Disetujui", cleanNote));
            }
            sample.setStatus(SampleStatus.DISETUJUI);
        } else if ("SEND_BUYER".equalsIgnoreCase(action)) {
            String cleanNote = (note == null || note.isBlank())
                    ? "Sampel sudah dikirim ke buyer, menunggu konfirmasi."
                    : note.trim();
            if (!revs.isEmpty()) {
                Revision last = revs.get(revs.size() - 1);
                last.setStatus("Menunggu");
                last.setDate(todayStr);
                last.setNote(cleanNote);
            }
            sample.setStatus(SampleStatus.MENUNGGU_BUYER);
        } else {
            // NEW_REVISION: tandai revisi sebelumnya ditolak jika masih menunggu, lalu buat versi baru (v2, v3, dst.)
            if (!revs.isEmpty()) {
                Revision prev = revs.get(revs.size() - 1);
                if ("Menunggu".equalsIgnoreCase(prev.getStatus())) {
                    prev.setStatus("Ditolak");
                }
            }
            String nextVer = nextVersion(sample.getVersion(), revs.size());
            String cleanNote = (note == null || note.isBlank())
                    ? "Perbaikan sampel " + nextVer + " dikerjakan berdasarkan catatan buyer."
                    : note.trim();
            revs.add(new Revision(nextVer, todayStr, "Menunggu", cleanNote));
            sample.setVersion(nextVer);
            sample.setStatus(SampleStatus.DALAM_PENGERJAAN);
        }

        return sampleRepo.save(sample);
    }

    @Transactional
    public boolean deleteSample(String code) {
        if (!sampleRepo.existsById(code)) {
            return false;
        }
        sampleRepo.deleteById(code);
        return true;
    }

    public List<StockItem> getStock() {
        return stockRepo.findAll();
    }

    @Transactional
    public StockItem addStockItem(String name, int stock, int minimum, String unit) {
        String cleanName = name.trim();
        String cleanUnit = (unit == null || unit.isBlank()) ? "m" : unit.trim();
        StockItem item = new StockItem(cleanName, Math.max(0, stock), Math.max(1, minimum), cleanUnit, false);
        return stockRepo.save(item);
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

    @Transactional
    public StockItem receiveStock(String name, int qty) {
        StockItem item = stockRepo.findById(name).orElse(null);
        if (item != null) {
            item.setStock(item.getStock() + Math.max(1, qty));
            item.setOrdered(false);
            return stockRepo.save(item);
        }
        return null;
    }

    @Transactional
    public StockItem adjustStock(String name, int stock, int minimum) {
        StockItem item = stockRepo.findById(name).orElse(null);
        if (item != null) {
            item.setStock(Math.max(0, stock));
            item.setMinimum(Math.max(1, minimum));
            if (item.getStock() >= item.getMinimum()) {
                item.setOrdered(false);
            }
            return stockRepo.save(item);
        }
        return null;
    }

    @Transactional
    public boolean deleteStockItem(String name) {
        if (!stockRepo.existsById(name)) {
            return false;
        }
        stockRepo.deleteById(name);
        return true;
    }

    private String nextVersion(String currentVer, int count) {
        if (currentVer != null && currentVer.toLowerCase().startsWith("v")) {
            try {
                int num = Integer.parseInt(currentVer.substring(1));
                return "v" + (num + 1);
            } catch (NumberFormatException ignored) {
            }
        }
        return "v" + (count + 1);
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