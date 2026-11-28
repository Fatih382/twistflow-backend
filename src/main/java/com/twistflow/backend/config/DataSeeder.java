package com.twistflow.backend.config;

import com.twistflow.backend.model.BomItem;
import com.twistflow.backend.model.Craftsman;
import com.twistflow.backend.model.CustomerOrder;
import com.twistflow.backend.model.Status;
import com.twistflow.backend.repository.CraftsmanRepository;
import com.twistflow.backend.repository.OrderRepository;
import com.twistflow.backend.service.OrderService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initDatabase(CraftsmanRepository craftsmanRepo, OrderRepository orderRepo, OrderService orderService) {
        return args -> {
            // 1. Seed Data Pengrajin (jika tabel masih kosong)
            if (craftsmanRepo.count() == 0) {
                List<Boolean> allDays = List.of(true, true, true, true, true, true);

                List<Craftsman> initialCraftsmen = List.of(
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

                craftsmanRepo.saveAll(initialCraftsmen);
                System.out.println(">>> [SEEDER] 8 Data Pengrajin awal berhasil dimasukkan ke MySQL!");
            }

            // 2. Seed Data Pesanan (jika tabel masih kosong)
            if (orderRepo.count() == 0) {
                List<BomItem> bom24 = new ArrayList<>(List.of(
                        new BomItem("Panel makrame utama", "Square knot + spiral", "Tali katun 5 mm", 6.5, "m"),
                        new BomItem("Tassel (2 per pcs)", "Wrapping knot", "Benang katun", 1.2, "m"),
                        new BomItem("Aksen fringe", "Lark's head", "Benang fiber daur ulang", 2.0, "m"),
                        new BomItem("Batang penggantung", "Ikat & jahit", "Kayu 50 cm", 1, "pcs")));
                List<BomItem> bom25 = new ArrayList<>(List.of(
                        new BomItem("Tali utama", "Spiral knot", "Tali katun 4 mm", 3.0, "m"),
                        new BomItem("Tassel ujung", "Wrapping knot", "Benang katun", 0.6, "m"),
                        new BomItem("Cincin penggantung", "Ikat", "Cincin kayu", 1, "pcs")));
                List<BomItem> bom26 = new ArrayList<>(List.of(
                        new BomItem("Badan tas", "Square knot", "Tali katun 6 mm", 9.0, "m"),
                        new BomItem("Aksen makrame", "Lark's head", "Benang fiber daur ulang", 2.5, "m"),
                        new BomItem("Tali bahu", "Kepang", "Tali katun 6 mm", 1.2, "m")));
                List<BomItem> bom27 = new ArrayList<>(List.of(
                        new BomItem("Tassel", "Wrapping knot", "Benang katun", 0.4, "m"),
                        new BomItem("Pengait kunci", "Pasang", "Besi nikel", 1, "pcs")));

                List<CustomerOrder> initialOrders = List.of(
                        new CustomerOrder("ORD-024", "Wall Decor Medium 50×50", "Brand California", "Ekspor · custom desain",
                                500, "Wall decor 50×50 cm", LocalDate.of(2026, 10, 22), 27, 40, 40, 0, 68, Status.AMAN,
                                "Penyebab utama: kapasitas kelompok Aksen terpakai 92% dan 3 pengrajin belum menyetor.",
                                OrderService.createDefaultStages(new int[]{100, 62, 0, 0, 0}, 500), bom24),
                        new CustomerOrder("ORD-025", "Plant Hanger Cotton", "Brand New York", "Domestik · desain katalog",
                                1200, "Plant hanger cotton", LocalDate.of(2026, 11, 2), 16, 40, 40, 0, 41, Status.AMAN,
                                "Penyebab utama: setoran Batch 2 sedikit tertinggal dari rencana.",
                                OrderService.createDefaultStages(new int[]{100, 23, 0, 0, 0}, 1200), bom25),
                        new CustomerOrder("ORD-026", "Chunky Bag Aksen Makrame", "Brand California", "Ekspor · custom desain",
                                300, "Tas makrame chunky", LocalDate.of(2026, 10, 18), 31, 40, 40, 0, 78, Status.AMAN,
                                "Progres sesuai atau lebih cepat dari target.",
                                OrderService.createDefaultStages(new int[]{100, 90, 50, 0, 0}, 300), bom26),
                        new CustomerOrder("ORD-027", "Tassel Keychain", "Brand New York", "Domestik · desain katalog",
                                4000, "Gantungan kunci tassel", LocalDate.of(2026, 11, 13), 5, 40, 40, 0, 12, Status.AMAN,
                                "Progres sesuai atau lebih cepat dari target.",
                                OrderService.createDefaultStages(new int[]{57, 0, 0, 0, 0}, 4000), bom27)
                );

                for (CustomerOrder o : initialOrders) {
                    orderService.recompute(o);
                }

                orderRepo.saveAll(initialOrders);
                System.out.println(">>> [SEEDER] 4 Data Pesanan (Order) awal berhasil dimasukkan ke MySQL!");
            }
        };
    }
}