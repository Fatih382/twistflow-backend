package com.twistflow.backend.config;

import com.twistflow.backend.model.*;
import com.twistflow.backend.repository.*;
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
    CommandLineRunner initDatabase(
            UserRepository userRepo,
            CraftsmanRepository craftsmanRepo,
            OrderRepository orderRepo,
            OrderService orderService,
            SampleRepository sampleRepo,
            StockItemRepository stockRepo,
            AssignmentJobRepository assignmentJobRepo,
            MaterialLedgerRepository ledgerRepo,
            QcRecordRepository qcRepo,
            ReportDataRepository reportRepo) {
        return args -> {
            // 0. Seed Data Akun Login (1 User Admin)
            if (userRepo.count() == 0) {
                userRepo.save(new User(
                        "admin",
                        "admin123",
                        "Admin Produksi",
                        "ADMIN",
                        "Kantor Bogor"
                ));
                System.out.println(">>> [SEEDER] 1 Akun Admin awal berhasil dimasukkan ke tabel users!");
            }

            // 1. Seed Data Pengrajin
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

            // 2. Seed Data Pesanan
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

            // 3. Seed Data Sampel
            if (sampleRepo.count() == 0) {
                List<Sample> initialSamples = List.of(
                        new Sample("SMP-012", "Wall Decor Medium", "v3", "Brand California", 11,
                                SampleStatus.DISETUJUI, new ArrayList<>(List.of(
                                        new Revision("v1", "3 Okt", "Ditolak", "Catatan buyer: fringe kurang panjang dan simpul terlalu rapat."),
                                        new Revision("v2", "9 Okt", "Ditolak", "Catatan buyer: warna benang daur ulang lebih gelap dari gambar referensi."),
                                        new Revision("v3", "15 Okt", "Disetujui", "Disetujui. Lanjut produksi massal 500 pcs; sampel jadi acuan master untuk semua pengrajin.")))),
                        new Sample("SMP-013", "Plant Hanger Cotton", "v2", "Brand New York", 6,
                                SampleStatus.MENUNGGU_BUYER, new ArrayList<>(List.of(
                                        new Revision("v1", "28 Okt", "Ditolak", "Catatan buyer: panjang tali gantung kurang 10 cm."),
                                        new Revision("v2", "4 Nov", "Menunggu", "Sudah dikirim ke buyer, menunggu persetujuan.")))),
                        new Sample("SMP-014", "Chunky Bag Aksen", "v1", "Brand California", 3,
                                SampleStatus.DALAM_PENGERJAAN, new ArrayList<>(List.of(
                                        new Revision("v1", "12 Nov", "Menunggu", "Sampel pertama sedang dikerjakan di kantor Bogor.")))),
                        new Sample("SMP-011", "Tassel Keychain", "v2", "Brand New York", 8,
                                SampleStatus.DISETUJUI, new ArrayList<>(List.of(
                                        new Revision("v1", "20 Sep", "Ditolak", "Catatan buyer: ukuran tassel terlalu kecil."),
                                        new Revision("v2", "28 Sep", "Disetujui", "Disetujui untuk produksi massal."))))
                );

                sampleRepo.saveAll(initialSamples);
                System.out.println(">>> [SEEDER] 4 Data Sampel awal berhasil dimasukkan ke MySQL!");
            }

            // 4. Seed Data Stok Bahan
            if (stockRepo.count() == 0) {
                List<StockItem> initialStock = List.of(
                        new StockItem("Tali katun 5 mm", 4200, 2000, "m", false),
                        new StockItem("Benang katun (tassel)", 1800, 1000, "m", false),
                        new StockItem("Benang fiber daur ulang", 1100, 1500, "m", false),
                        new StockItem("Kayu penggantung 50 cm", 620, 500, "pcs", false)
                );

                stockRepo.saveAll(initialStock);
                System.out.println(">>> [SEEDER] 4 Data Stok Bahan awal berhasil dimasukkan ke MySQL!");
            }

            // 5. Seed Data Penugasan Aktif (AssignmentJob)
            if (assignmentJobRepo.count() == 0) {
                assignmentJobRepo.save(new AssignmentJob(
                        "ORD-024", "Batch 2 · Aksen fringe", "Wall Decor Medium 50×50",
                        "28 Nov 2026", 190, "Aksen", 2.0
                ));
                System.out.println(">>> [SEEDER] Data Penugasan Aktif (ORD-024) berhasil dimasukkan ke MySQL!");
            }

            // 6. Seed Data Buku Distribusi Bahan (MaterialLedger)
            if (ledgerRepo.count() == 0) {
                List<MaterialLedger> initialLedger = List.of(
                        new MaterialLedger("P-001", "Ibu Sari", "Bogor Timur", 130, 60, 8, false, ""),
                        new MaterialLedger("P-002", "Ibu Dewi", "Tanah Sareal", 120, 55, 8, false, ""),
                        new MaterialLedger("P-003", "Ibu Lilis", "Bogor Selatan", 100, 48, 2, false, ""),
                        new MaterialLedger("P-004", "Ibu Mira", "Bogor Utara", 90, 42, 4, false, ""),
                        new MaterialLedger("P-005", "Ibu Nur", "Bogor Barat", 90, 43, 1, false, ""),
                        new MaterialLedger("P-006", "Ibu Rina", "Bogor Barat", 140, 62, 7, false,
                                "Konfirmasi ke pengrajin: apakah ada potongan tali yang rusak?")
                );

                ledgerRepo.saveAll(initialLedger);
                System.out.println(">>> [SEEDER] 6 Data Buku Distribusi Bahan awal berhasil dimasukkan ke MySQL!");
            }

            // 7. Seed Data Hasil QC & Upah Borongan (QcRecord)
            if (qcRepo.count() == 0) {
                List<QcRecord> initialQc = List.of(
                        new QcRecord("P-001", "Ibu Sari", 60, 1, "Simpul longgar", 80, false),
                        new QcRecord("P-002", "Ibu Dewi", 55, 2, "Ukuran tidak sesuai", 0, false),
                        new QcRecord("P-003", "Ibu Lilis", 48, 2, "Simpul longgar", 0, false),
                        new QcRecord("P-004", "Ibu Mira", 42, 2, "Ukuran tidak sesuai", 0, false),
                        new QcRecord("P-005", "Ibu Nur", 43, 1, "Warna berbeda", 0, false),
                        new QcRecord("P-006", "Ibu Rina", 62, 5, "Simpul · ukuran", 0, false)
                );

                qcRepo.saveAll(initialQc);
                System.out.println(">>> [SEEDER] 6 Data Hasil QC & Upah Borongan awal berhasil dimasukkan ke MySQL!");
            }

            // 8. Seed Data Laporan Pemberdayaan (ReportData)
            if (reportRepo.count() == 0) {
                ReportData r2026 = new ReportData(
                        "Jan – Nov 2026", 100, 84, 38400, 98.2,
                        new ArrayList<>(List.of(
                                new LabelValue("Jan", 6.2), new LabelValue("Feb", 7.5), new LabelValue("Mar", 8.1),
                                new LabelValue("Apr", 9.4), new LabelValue("Mei", 8.8), new LabelValue("Jun", 10.2),
                                new LabelValue("Jul", 9.6), new LabelValue("Agu", 11.0), new LabelValue("Sep", 10.4),
                                new LabelValue("Okt", 9.3), new LabelValue("Nov", 7.7)
                        )),
                        new ArrayList<>(List.of(
                                new LabelValue("Bogor Barat", 24), new LabelValue("Tanah Sareal", 22),
                                new LabelValue("Bogor Selatan", 20), new LabelValue("Bogor Timur", 18),
                                new LabelValue("Bogor Utara", 16)
                        )),
                        new ArrayList<>(List.of(
                                new ImpactItem("14", "pengrajin baru bergabung tahun ini"),
                                new ImpactItem("2 sesi", "pelatihan keterampilan makrame"),
                                new ImpactItem("1.850 kg", "benang daur ulang terpakai")
                        ))
                );

                ReportData r2025 = new ReportData(
                        "Tahun 2025", 86, 71, 31200, 81.5,
                        new ArrayList<>(List.of(
                                new LabelValue("Jan", 5.1), new LabelValue("Feb", 5.9), new LabelValue("Mar", 6.4),
                                new LabelValue("Apr", 7.2), new LabelValue("Mei", 6.8), new LabelValue("Jun", 7.9),
                                new LabelValue("Jul", 7.5), new LabelValue("Agu", 8.3), new LabelValue("Sep", 7.8),
                                new LabelValue("Okt", 7.1), new LabelValue("Nov", 6.2), new LabelValue("Des", 5.3)
                        )),
                        new ArrayList<>(List.of(
                                new LabelValue("Bogor Barat", 20), new LabelValue("Tanah Sareal", 19),
                                new LabelValue("Bogor Selatan", 17), new LabelValue("Bogor Timur", 16),
                                new LabelValue("Bogor Utara", 14)
                        )),
                        new ArrayList<>(List.of(
                                new ImpactItem("9", "pengrajin baru bergabung tahun ini"),
                                new ImpactItem("1 sesi", "pelatihan keterampilan makrame"),
                                new ImpactItem("1.320 kg", "benang daur ulang terpakai")
                        ))
                );

                reportRepo.saveAll(List.of(r2026, r2025));
                System.out.println(">>> [SEEDER] 2 Periode Laporan Pemberdayaan awal berhasil dimasukkan ke MySQL!");
            }
        };
    }
}