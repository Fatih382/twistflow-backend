package com.twistflow.backend.config;

import com.twistflow.backend.model.Craftsman;
import com.twistflow.backend.repository.CraftsmanRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initCraftsmenData(CraftsmanRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                List<Boolean> allDays = List.of(true, true, true, true, true, true);

                List<Craftsman> initialData = List.of(
                        new Craftsman("P-001", "Ibu Sari", "Bogor Timur", 2019,
                                new ArrayList<>(List.of("Tassel", "Aksen")), 60, 15, 2.0, true, 1240, 1.1,
                                new ArrayList<>(List.of(52, 48, 60, 44, 58, 55)),
                                new ArrayList<>(List.of(true, true, true, true, false, true)),
                                "Tidak tersedia Jumat (kegiatan keluarga). Kapasitas 60 pcs/minggu.",
                                new ArrayList<>(List.of(
                                        "ORD-024 · Batch 2 Aksen fringe · 60 pcs · 4 Nov",
                                        "ORD-021 · Tassel Keychain · 80 pcs · 20 Okt",
                                        "ORD-019 · Wall Decor Small · 55 pcs · 2 Okt"))),
                        new Craftsman("P-002", "Ibu Dewi", "Tanah Sareal", 2020,
                                new ArrayList<>(List.of("Aksen")), 50, 10, 3.0, true, 980, 1.7,
                                new ArrayList<>(List.of(40, 45, 50, 42, 48, 46)),
                                new ArrayList<>(allDays), "", new ArrayList<>()),
                        new Craftsman("P-003", "Ibu Lilis", "Bogor Selatan", 2020,
                                new ArrayList<>(List.of("Aksen")), 50, 15, 4.0, true, 860, 2.0,
                                new ArrayList<>(List.of(38, 40, 44, 36, 41, 43)),
                                new ArrayList<>(allDays), "", new ArrayList<>()),
                        new Craftsman("P-004", "Ibu Mira", "Bogor Utara", 2021,
                                new ArrayList<>(List.of("Aksen", "Rakit")), 40, 5, 5.0, true, 540, 2.2,
                                new ArrayList<>(List.of(30, 32, 35, 28, 34, 33)),
                                new ArrayList<>(allDays), "", new ArrayList<>()),
                        new Craftsman("P-005", "Ibu Nur", "Bogor Barat", 2021,
                                new ArrayList<>(List.of("Aksen")), 50, 15, 3.0, true, 760, 3.3,
                                new ArrayList<>(List.of(42, 40, 45, 38, 44, 41)),
                                new ArrayList<>(allDays), "", new ArrayList<>()),
                        new Craftsman("P-006", "Ibu Rina", "Bogor Barat", 2022,
                                new ArrayList<>(List.of("Aksen")), 50, 45, 8.0, true, 1120, 6.4,
                                new ArrayList<>(List.of(48, 50, 50, 47, 49, 50)),
                                new ArrayList<>(allDays), "Selisih tali di atas batas wajar; perlu dikonfirmasi.", new ArrayList<>()),
                        new Craftsman("P-007", "Ibu Tika", "Bogor Utara", 2022,
                                new ArrayList<>(List.of("Tassel")), 40, 28, 4.0, true, 690, 1.2,
                                new ArrayList<>(List.of(35, 34, 38, 33, 36, 37)),
                                new ArrayList<>(allDays), "", new ArrayList<>()),
                        new Craftsman("P-008", "Ibu Wati", "Tanah Sareal", 2023,
                                new ArrayList<>(List.of("Rakit")), 30, 0, 2.0, false, 410, 0.9,
                                new ArrayList<>(List.of(22, 24, 25, 20, 0, 0)),
                                new ArrayList<>(List.of(false, false, false, false, false, false)),
                                "Sedang cuti.", new ArrayList<>())
                );

                repo.saveAll(initialData);
                System.out.println(">>> [SEEDER] 8 Data Pengrajin awal berhasil dimasukkan ke MySQL!");
            }
        };
    }
}