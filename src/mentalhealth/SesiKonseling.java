package mentalhealth;

import java.util.Date;

/**
 * Kelas SesiKonseling
 * -------------------------------------------------------
 * Relasi:
 *   [ASOSIASI]  SesiKonseling *----> 1 Mahasiswa
 *   [ASOSIASI]  SesiKonseling *----> 1 Konselor
 *   Kardinalitas: MANY-TO-ONE dari SesiKonseling ke Mahasiswa
 *                 MANY-TO-ONE dari SesiKonseling ke Konselor
 * -------------------------------------------------------
 */
public class SesiKonseling {

    // === ATRIBUT ===
    private String idKonseling;
    private Date   tanggal;
    private String catatan;
    private String rekomendasi;
    private int    idMahasiswa;   // FK ke Mahasiswa (asosiasi)
    private int    idKonselor;    // FK ke Konselor  (asosiasi)

    // === CONSTRUCTOR ===
    public SesiKonseling(String idKonseling, Date tanggal,
                         String catatan, int idMahasiswa, int idKonselor) {
        this.idKonseling  = idKonseling;
        this.tanggal      = tanggal;
        this.catatan      = catatan;
        this.rekomendasi  = "-";           // default kosong, diisi konselor nanti
        this.idMahasiswa  = idMahasiswa;
        this.idKonselor   = idKonselor;
    }

    // === METHOD ===

    /** Tampilkan detail lengkap sesi konseling */
    public void tampilDetail() {
        System.out.println("\n  ┌─ Detail Sesi Konseling ─────────────────────");
        System.out.println("  │  ID Sesi      : " + idKonseling);
        System.out.println("  │  Tanggal      : " + tanggal);
        System.out.println("  │  Mahasiswa ID : " + idMahasiswa);
        System.out.println("  │  Konselor  ID : " + idKonselor);
        System.out.println("  │  Catatan      : " + catatan);
        System.out.println("  │  Rekomendasi  : " + rekomendasi);
        System.out.println("  └─────────────────────────────────────────────");
    }

    /** Update catatan sesi */
    public void updateCatatan(String catatanBaru) {
        this.catatan = catatanBaru;
        System.out.println("[✓] Catatan sesi " + idKonseling + " diperbarui.");
    }

    // === GETTER & SETTER ===
    public String getIdKonseling()                  { return idKonseling; }
    public Date   getTanggal()                      { return tanggal; }
    public void   setTanggal(Date tanggal)          { this.tanggal = tanggal; }
    public String getCatatan()                      { return catatan; }
    public void   setCatatan(String catatan)        { this.catatan = catatan; }
    public String getRekomendasi()                  { return rekomendasi; }
    public void   setRekomendasi(String r)          { this.rekomendasi = r; }
    public int    getIdMahasiswa()                  { return idMahasiswa; }
    public int    getIdKonselor()                   { return idKonselor; }

    @Override
    public String toString() {
        return "SesiKonseling { id=" + idKonseling
                + ", mahasiswaId=" + idMahasiswa
                + ", konselorId=" + idKonselor + " }";
    }
}
