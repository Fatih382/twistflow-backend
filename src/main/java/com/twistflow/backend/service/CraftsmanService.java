package com.twistflow.backend.service;

import com.twistflow.backend.model.Craftsman;
import com.twistflow.backend.repository.CraftsmanRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CraftsmanService {

    private final CraftsmanRepository repository;

    public CraftsmanService(CraftsmanRepository repository) {
        this.repository = repository;
    }

    public List<Craftsman> getAll() {
        return repository.findAll();
    }

    public Craftsman findById(String id) {
        return repository.findById(id).orElse(null);
    }

    public int getTotalRegistered() {
        long count = repository.count();
        return count <= 8 ? 100 : (int) (92 + count);
    }

    public List<String> getKecamatan() {
        return List.of("Bogor Barat", "Tanah Sareal", "Bogor Selatan", "Bogor Timur", "Bogor Utara");
    }

    @Transactional
    public Craftsman add(String name, String kecamatan, List<String> skills, int capacity) {
        String newId = generateNextId();
        List<Boolean> allDays = new ArrayList<>(List.of(true, true, true, true, true, true));
        List<Integer> emptyWeekly = new ArrayList<>(List.of(0, 0, 0, 0, 0, 0));

        Craftsman c = new Craftsman(
                newId,
                name,
                kecamatan,
                2026,
                skills != null ? new ArrayList<>(skills) : new ArrayList<>(),
                capacity,
                0,
                0.0,
                true,
                0,
                0.0,
                emptyWeekly,
                allDays,
                "",
                new ArrayList<>()
        );
        return repository.save(c);
    }

    @Transactional
    public Craftsman setDayAvailable(String id, int dayIndex, boolean available) {
        Craftsman c = findById(id);
        if (c != null && dayIndex >= 0 && dayIndex < c.getDays().size()) {
            c.getDays().set(dayIndex, available);
            return repository.save(c);
        }
        return null;
    }

    public List<String> getAssignmentHistory(String id) {
        Craftsman c = findById(id);
        return c != null ? c.getAssignmentHistory() : List.of();
    }

    @Transactional
    public List<String> addAssignmentHistory(String id, String text) {
        Craftsman c = findById(id);
        if (c != null) {
            c.getAssignmentHistory().add(0, text);
            repository.save(c);
            return c.getAssignmentHistory();
        }
        return List.of();
    }

    private String generateNextId() {
        int max = 0;
        for (Craftsman c : repository.findAll()) {
            if (c.getId() != null && c.getId().startsWith("P-")) {
                try {
                    int num = Integer.parseInt(c.getId().substring(2));
                    if (num > max) max = num;
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("P-%03d", max + 1);
    }
}