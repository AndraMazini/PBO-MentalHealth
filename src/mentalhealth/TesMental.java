package mentalhealth;

import java.util.Date;

/**
 * Kelas TesMental
 * -------------------------------------------------------
 * Relasi:
 *   [KOMPOSISI]  TesMental *--◆-- 1 Mahasiswa
 *   → TesMental tidak bisa berdiri sendiri tanpa Mahasiswa
 *   Kardinalitas: MANY-TO-ONE (banyak tes milik 1 mahasiswa)
 * -------------------------------------------------------
 */
public class TesMental {

    // === ATRIBUT ===
    private String idTes;
    private Date   tanggalTes;
    private int    skor;
    private String kategoriKondisi;
    private int    idMahasiswa;    // foreign key ke Mahasiswa (komposisi)

    // === CONSTRUCTOR ===
    public TesMental(String idTes, Date tanggalTes, int skor, int idMahasiswa) {
        this.idTes          = idTes;
        this.tanggalTes     = tanggalTes;
        this.skor           = skor;
        this.idMahasiswa    = idMahasiswa;
        this.kategoriKondisi = hitungKategori(skor);   // dihitung otomatis saat dibuat
    }

    // === METHOD ===

    /**
     * Menghitung kategori kondisi berdasarkan skor
     * 80-100 = Normal | 60-79 = Ringan | 40-59 = Sedang | 0-39 = Berat
     */
    public String hitungKategori(int skor) {
        if (skor >= 80)       return "Normal";
        else if (skor >= 60)  return "Ringan";
        else if (skor >= 40)  return "Sedang";
        else                  return "Berat";
    }

    /** Tampilkan hasil tes dalam 1 baris */
    public String getHasil() {
        return "ID: " + idTes
                + " | Tgl: " + tanggalTes
                + " | Skor: " + skor
                + " | Kondisi: " + kategoriKondisi;
    }

    /** Cek apakah kondisi mahasiswa perlu ditindaklanjuti dengan konseling */
    public boolean perluKonseling() {
        return skor < 60;   // Sedang atau Berat → butuh konseling
    }

    // === GETTER & SETTER ===
    public String getIdTes()                        { return idTes; }
    public Date   getTanggalTes()                   { return tanggalTes; }
    public void   setTanggalTes(Date tanggalTes)    { this.tanggalTes = tanggalTes; }
    public int    getSkor()                         { return skor; }
    public void   setSkor(int skor) {
        this.skor = skor;
        this.kategoriKondisi = hitungKategori(skor);  // update otomatis
    }
    public String getKategoriKondisi()              { return kategoriKondisi; }
    public int    getIdMahasiswa()                  { return idMahasiswa; }

    @Override
    public String toString() {
        return "TesMental { id=" + idTes + ", skor=" + skor
                + ", kondisi=" + kategoriKondisi + " }";
    }
}
