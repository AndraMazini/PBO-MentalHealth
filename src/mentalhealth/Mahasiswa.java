package mentalhealth;

import java.util.ArrayList;
import java.util.List;


public class Mahasiswa {

    // === ATRIBUT ===
    private int    idMahasiswa;
    private String nama;
    private String jurusan;
    private String kontak;

    // Komposisi -> TesMental tidak bisa hidup tanpa Mahasiswa
    private List<TesMental>      daftarTesMental;

    // Komposisi -> LaporanMental tidak bisa hidup tanpa Mahasiswa
    private List<LaporanMental>  daftarLaporan;

    // Asosiasi -> SesiKonseling dimiliki bersama Mahasiswa & Konselor
    private List<SesiKonseling>  daftarSesiKonseling;

    // === CONSTRUCTOR ===
    public Mahasiswa(int idMahasiswa, String nama, String jurusan, String kontak) {
        this.idMahasiswa         = idMahasiswa;
        this.nama                = nama;
        this.jurusan             = jurusan;
        this.kontak              = kontak;
        this.daftarTesMental     = new ArrayList<>();
        this.daftarLaporan       = new ArrayList<>();
        this.daftarSesiKonseling = new ArrayList<>();
    }

    // === METHOD ===

    /** Mahasiswa mengikuti 1 sesi tes mental (ONE-TO-MANY) */
    public void ikutTesMental(TesMental tes) {
        daftarTesMental.add(tes);
        System.out.println("[✓] " + nama + " mengikuti tes mental ID: " + tes.getIdTes()
                + " → Skor: " + tes.getSkor()
                + " | Kondisi: " + tes.getKategoriKondisi());
    }

    /** Mahasiswa mendaftar ke 1 sesi konseling (ONE-TO-MANY) */
    public void daftarKonseling(SesiKonseling sesi) {
        daftarSesiKonseling.add(sesi);
        System.out.println("[✓] " + nama + " terdaftar di sesi konseling ID: " + sesi.getIdKonseling());
    }

    /** Tampilkan laporan mental mahasiswa */
    public void lihatLaporan(LaporanMental laporan) {
        System.out.println("[✓] Menampilkan laporan [" + laporan.getIdLaporan() + "] untuk: " + nama);
        laporan.generateLaporan();
    }

    /** Tampilkan seluruh riwayat tes mental */
    public void lihatRiwayatTes() {
        System.out.println("\n┌─ Riwayat Tes Mental: " + nama + " ──────────────");
        if (daftarTesMental.isEmpty()) {
            System.out.println("│  Belum ada riwayat tes.");
        } else {
            for (TesMental t : daftarTesMental) {
                System.out.println("│  • " + t.getTanggalTes()
                        + " | Skor: " + t.getSkor()
                        + " | Kondisi: " + t.getKategoriKondisi()
                        + (t.perluKonseling() ? " ⚠ Perlu Konseling" : ""));
            }
        }
        System.out.println("└──────────────────────────────────────────────");
    }

    /** Tampilkan seluruh riwayat sesi konseling */
    public void lihatRiwayatKonseling() {
        System.out.println("\n┌─ Riwayat Konseling: " + nama + " ─────────────");
        if (daftarSesiKonseling.isEmpty()) {
            System.out.println("│  Belum ada riwayat konseling.");
        } else {
            for (SesiKonseling s : daftarSesiKonseling) {
                System.out.println("│  • " + s.getTanggal()
                        + " | Catatan: " + s.getCatatan());
                System.out.println("│    Rekomendasi: " + s.getRekomendasi());
            }
        }
        System.out.println("└──────────────────────────────────────────────");
    }

    // === GETTER & SETTER ===
    public int    getIdMahasiswa()               { return idMahasiswa; }
    public String getNama()                      { return nama; }
    public void   setNama(String nama)           { this.nama = nama; }
    public String getJurusan()                   { return jurusan; }
    public void   setJurusan(String jurusan)     { this.jurusan = jurusan; }
    public String getKontak()                    { return kontak; }
    public void   setKontak(String kontak)       { this.kontak = kontak; }
    public List<TesMental>     getDaftarTesMental()        { return daftarTesMental; }
    public List<SesiKonseling> getDaftarSesiKonseling()    { return daftarSesiKonseling; }
    public List<LaporanMental> getDaftarLaporan()          { return daftarLaporan; }

    @Override
    public String toString() {
        return "Mahasiswa { id=" + idMahasiswa + ", nama=" + nama + ", jurusan=" + jurusan + " }";
    }
}
