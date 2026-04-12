package mentalhealth;

import java.util.Date;


public class LaporanMental {

    // === ATRIBUT ===
    private String idLaporan;
    private Date   periodeMulai;
    private Date   periodeSelesai;
    private String ringkasanKondisi;
    private int    idMahasiswa;   // FK ke Mahasiswa (komposisi)

    // === CONSTRUCTOR ===
    public LaporanMental(String idLaporan, Date periodeMulai,
                         Date periodeSelesai, String ringkasanKondisi, int idMahasiswa) {
        this.idLaporan        = idLaporan;
        this.periodeMulai     = periodeMulai;
        this.periodeSelesai   = periodeSelesai;
        this.ringkasanKondisi = ringkasanKondisi;
        this.idMahasiswa      = idMahasiswa;
    }

   
    public void generateLaporan() {
        System.out.println("\n  ╔══════════════════════════════════════════════╗");
        System.out.println("  ║     LAPORAN KESEHATAN MENTAL MAHASISWA       ║");
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.println("  ║  ID Laporan   : " + padRight(idLaporan, 29) + "║");
        System.out.println("  ║  Mahasiswa ID : " + padRight(String.valueOf(idMahasiswa), 29) + "║");
        System.out.println("  ║  Periode      : " + padRight(periodeMulai + " s/d", 29) + "║");
        System.out.println("  ║               : " + padRight(String.valueOf(periodeSelesai), 29) + "║");
        System.out.println("  ║  Ringkasan    :                              ║");
        System.out.println("  ║  " + padRight(ringkasanKondisi, 44) + "║");
        System.out.println("  ╚══════════════════════════════════════════════╝");
    }

    /** Tampilkan ringkasan 1 baris */
    public void tampilRingkasan() {
        System.out.println("  Laporan [" + idLaporan + "]: " + ringkasanKondisi);
    }

    /** Helper: padding string supaya tabel rapi */
    private String padRight(String s, int n) {
        if (s == null) s = "";
        if (s.length() >= n) return s.substring(0, n);
        return s + " ".repeat(n - s.length());
    }

    // === GETTER & SETTER ===
    public String getIdLaporan()                        { return idLaporan; }
    public Date   getPeriodeMulai()                     { return periodeMulai; }
    public void   setPeriodeMulai(Date periodeMulai)    { this.periodeMulai = periodeMulai; }
    public Date   getPeriodeSelesai()                   { return periodeSelesai; }
    public void   setPeriodeSelesai(Date p)             { this.periodeSelesai = p; }
    public String getRingkasanKondisi()                 { return ringkasanKondisi; }
    public void   setRingkasanKondisi(String r)         { this.ringkasanKondisi = r; }
    public int    getIdMahasiswa()                      { return idMahasiswa; }

    @Override
    public String toString() {
        return "LaporanMental { id=" + idLaporan
                + ", mahasiswaId=" + idMahasiswa
                + ", ringkasan=" + ringkasanKondisi + " }";
    }
}
