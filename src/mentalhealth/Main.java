package mentalhealth;

import java.util.Date;


public class Main {

    public static void main(String[] args) {

        printHeader();

        // ════════════════════════════════════════════════════════
        //  STEP 1 — Buat objek Mahasiswa
        //  (nantinya masing-masing punya list tes, sesi, laporan)
        // ════════════════════════════════════════════════════════
        System.out.println("\n[ STEP 1 ] Membuat data Mahasiswa...");
        Mahasiswa mhs1 = new Mahasiswa(1, "Aliandra Nadlar",  "Informatika", "08111001");
        Mahasiswa mhs2 = new Mahasiswa(2, "Fadhlan Baihaki",  "Informatika", "08222002");
        Mahasiswa mhs3 = new Mahasiswa(3, "Viqry Chaikal",    "Informatika", "08333003");
        Mahasiswa mhs4 = new Mahasiswa(4, "Farrel Gavin",     "Informatika", "08444004");

        System.out.println("  → " + mhs1);
        System.out.println("  → " + mhs2);
        System.out.println("  → " + mhs3);
        System.out.println("  → " + mhs4);

        // ════════════════════════════════════════════════════════
        //  STEP 2 — Buat objek Konselor
        // ════════════════════════════════════════════════════════
        System.out.println("\n[ STEP 2 ] Membuat data Konselor...");
        Konselor k1 = new Konselor(101, "Dr. Rina Kartika",  "Psikologi Klinis",   "021-1234");
        Konselor k2 = new Konselor(102, "Dr. Budi Santoso",  "Konseling Akademik", "021-5678");

        System.out.println("  → " + k1);
        System.out.println("  → " + k2);

        // ════════════════════════════════════════════════════════
        //  STEP 3 — Buat TesMental & hubungkan ke Mahasiswa
        //  RELASI: Komposisi ONE-TO-MANY (Mahasiswa ◆→ TesMental)
        //  Satu Mahasiswa bisa ikut BANYAK tes
        // ════════════════════════════════════════════════════════
        System.out.println("\n[ STEP 3 ] Tes Mental (Komposisi ONE-TO-MANY)...");

        // mhs1 ikut 2 tes (kondisi berubah dari waktu ke waktu)
        TesMental t1 = new TesMental("T001", new Date(), 72, mhs1.getIdMahasiswa());
        TesMental t2 = new TesMental("T002", new Date(), 45, mhs1.getIdMahasiswa());

        // mhs2 ikut 1 tes → kondisi normal
        TesMental t3 = new TesMental("T003", new Date(), 88, mhs2.getIdMahasiswa());

        // mhs3 ikut 1 tes → kondisi berat
        TesMental t4 = new TesMental("T004", new Date(), 28, mhs3.getIdMahasiswa());

        // mhs4 ikut 1 tes → kondisi sedang
        TesMental t5 = new TesMental("T005", new Date(), 55, mhs4.getIdMahasiswa());

        mhs1.ikutTesMental(t1);
        mhs1.ikutTesMental(t2);
        mhs2.ikutTesMental(t3);
        mhs3.ikutTesMental(t4);
        mhs4.ikutTesMental(t5);

        System.out.println("\n  Cek kebutuhan konseling:");
        System.out.println("  " + mhs1.getNama() + " (T002, skor 45) perlu konseling? → " + t2.perluKonseling());
        System.out.println("  " + mhs2.getNama() + " (T003, skor 88) perlu konseling? → " + t3.perluKonseling());
        System.out.println("  " + mhs3.getNama() + " (T004, skor 28) perlu konseling? → " + t4.perluKonseling());

        // ════════════════════════════════════════════════════════
        //  STEP 4 — Buat SesiKonseling
        //  RELASI: Asosiasi MANY-TO-ONE
        //  (Mahasiswa * ----> 1 SesiKonseling, Konselor * ----> 1 SesiKonseling)
        // ════════════════════════════════════════════════════════
        System.out.println("\n[ STEP 4 ] Sesi Konseling (Asosiasi MANY-TO-ONE)...");

        // mhs1 konseling dengan k1
        SesiKonseling s1 = new SesiKonseling("S001", new Date(),
                "Mahasiswa mengeluhkan stres akademik dan insomnia.",
                mhs1.getIdMahasiswa(), k1.getIdKonselor());

        // mhs3 konseling dengan k1 (kondisi berat)
        SesiKonseling s2 = new SesiKonseling("S002", new Date(),
                "Mahasiswa merasa putus asa, sulit konsentrasi.",
                mhs3.getIdMahasiswa(), k1.getIdKonselor());

        // mhs4 konseling dengan k2
        SesiKonseling s3 = new SesiKonseling("S003", new Date(),
                "Mahasiswa kesulitan membagi waktu kuliah dan organisasi.",
                mhs4.getIdMahasiswa(), k2.getIdKonselor());

        // mhs1 juga konseling dengan k2 (many-to-many terbukti)
        SesiKonseling s4 = new SesiKonseling("S004", new Date(),
                "Konsultasi manajemen waktu belajar.",
                mhs1.getIdMahasiswa(), k2.getIdKonselor());

        // Daftarkan ke mahasiswa
        mhs1.daftarKonseling(s1);
        mhs3.daftarKonseling(s2);
        mhs4.daftarKonseling(s3);
        mhs1.daftarKonseling(s4);   // mhs1 ikut 2 sesi (many)

        // Daftarkan ke konselor
        k1.tambahSesiKonseling(s1);
        k1.tambahSesiKonseling(s2);  // k1 tangani 2 mahasiswa (many)
        k2.tambahSesiKonseling(s3);
        k2.tambahSesiKonseling(s4);  // k2 tangani 2 mahasiswa (many)

        // Konselor catat rekomendasi
        k1.catatRekomendasi(s1, "Latihan pernapasan & atur jadwal tidur rutin.");
        k1.catatRekomendasi(s2, "Sesi lanjutan 2x/minggu + journaling harian.");
        k2.catatRekomendasi(s3, "Buat time-blocking schedule setiap minggu.");
        k2.catatRekomendasi(s4, "Teknik Pomodoro untuk belajar lebih fokus.");

        // ════════════════════════════════════════════════════════
        //  STEP 5 — Buat LaporanMental & hubungkan ke Mahasiswa
        //  RELASI: Komposisi ONE-TO-MANY (Mahasiswa ◆→ Laporan)
        //  Laporan tidak bisa ada tanpa Mahasiswa
        // ════════════════════════════════════════════════════════
        System.out.println("\n[ STEP 5 ] Laporan Mental (Komposisi ONE-TO-MANY)...");

        LaporanMental l1 = new LaporanMental(
                "L001", new Date(), new Date(),
                "Kondisi Aliandra naik dari Ringan ke Normal setelah 2 sesi konseling.",
                mhs1.getIdMahasiswa());

        LaporanMental l2 = new LaporanMental(
                "L002", new Date(), new Date(),
                "Kondisi Viqry masih Berat. Direkomendasikan penanganan intensif.",
                mhs3.getIdMahasiswa());

        LaporanMental l3 = new LaporanMental(
                "L003", new Date(), new Date(),
                "Kondisi Farrel Sedang, ada perbaikan setelah konseling manajemen waktu.",
                mhs4.getIdMahasiswa());

        mhs1.lihatLaporan(l1);
        mhs3.lihatLaporan(l2);
        mhs4.lihatLaporan(l3);

        // ════════════════════════════════════════════════════════
        //  STEP 6 — Tampilkan ringkasan lengkap
        // ════════════════════════════════════════════════════════
        System.out.println("\n\n══════════════════════════════════════════════════");
        System.out.println("               RINGKASAN SISTEM");
        System.out.println("══════════════════════════════════════════════════");

        mhs1.lihatRiwayatTes();
        mhs1.lihatRiwayatKonseling();

        mhs3.lihatRiwayatTes();
        mhs3.lihatRiwayatKonseling();

        k1.lihatJadwalSesi();
        k2.lihatJadwalSesi();

        System.out.println("\n-- Detail Sesi Konseling --");
        s1.tampilDetail();
        s2.tampilDetail();

        System.out.println("\n-- Laporan Mental --");
        l1.generateLaporan();
        l2.generateLaporan();
        l3.generateLaporan();

        printFooter();
    }

    // ── Helper: cetak header & footer ──────────────────────────
    private static void printHeader() {
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║   SISTEM MANAJEMEN KESEHATAN MENTAL MAHASISWA    ║");
        System.out.println("║   Tugas Minggu-3 PBO | Kelompok 4 | ITENAS 2026  ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
    }

    private static void printFooter() {
        System.out.println("\n══════════════════════════════════════════════════");
        System.out.println("  STATISTIK:");
        System.out.println("  • Total Mahasiswa    : 4");
        System.out.println("  • Total Konselor     : 2");
        System.out.println("  • Total Tes Mental   : 5");
        System.out.println("  • Total Sesi Konseling: 4");
        System.out.println("  • Total Laporan      : 3");
        System.out.println("══════════════════════════════════════════════════");
        System.out.println("  Program selesai.");
        System.out.println("══════════════════════════════════════════════════");
    }
}
