package mentalhealth;

import java.util.ArrayList;
import java.util.List;


public class Konselor {

    // === ATRIBUT ===
    private int    idKonselor;
    private String nama;
    private String spesialisasi;
    private String kontak;

    // Asosiasi ONE-TO-MANY -> 1 konselor menangani banyak sesi
    private List<SesiKonseling> daftarSesiKonseling;

    // === CONSTRUCTOR ===
    public Konselor(int idKonselor, String nama, String spesialisasi, String kontak) {
        this.idKonselor          = idKonselor;
        this.nama                = nama;
        this.spesialisasi        = spesialisasi;
        this.kontak              = kontak;
        this.daftarSesiKonseling = new ArrayList<>();
    }

    
    public void tambahSesiKonseling(SesiKonseling sesi) {
        daftarSesiKonseling.add(sesi);
        System.out.println("[✓] Konselor " + nama + " menangani sesi ID: " + sesi.getIdKonseling());
    }

    /** Konselor mencatat rekomendasi pada sesi tertentu */
    public void catatRekomendasi(SesiKonseling sesi, String rekomendasi) {
        sesi.setRekomendasi(rekomendasi);
        System.out.println("[✓] Rekomendasi dicatat oleh " + nama
                + " untuk sesi: " + sesi.getIdKonseling());
    }

    /** Lihat seluruh jadwal sesi yang ditangani */
    public void lihatJadwalSesi() {
        System.out.println("\n┌─ Jadwal Sesi Konseling: Konselor " + nama + " ─────");
        if (daftarSesiKonseling.isEmpty()) {
            System.out.println("│  Belum ada sesi terjadwal.");
        } else {
            for (SesiKonseling s : daftarSesiKonseling) {
                System.out.println("│  • Sesi ID: " + s.getIdKonseling()
                        + " | Tanggal: " + s.getTanggal()
                        + " | Mahasiswa ID: " + s.getIdMahasiswa());
            }
        }
        System.out.println("└──────────────────────────────────────────────");
    }

    // === GETTER & SETTER ===
    public int    getIdKonselor()                  { return idKonselor; }
    public String getNama()                        { return nama; }
    public void   setNama(String nama)             { this.nama = nama; }
    public String getSpesialisasi()                { return spesialisasi; }
    public void   setSpesialisasi(String s)        { this.spesialisasi = s; }
    public String getKontak()                      { return kontak; }
    public void   setKontak(String kontak)         { this.kontak = kontak; }
    public List<SesiKonseling> getDaftarSesiKonseling() { return daftarSesiKonseling; }

    @Override
    public String toString() {
        return "Konselor { id=" + idKonselor + ", nama=" + nama
                + ", spesialisasi=" + spesialisasi + " }";
    }
}
