package mentalhealth;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * DatabaseHelper — MySQL integration untuk MentalCare
 * ─────────────────────────────────────────────────────
 * Requirement:
 *   - MySQL Server berjalan (XAMPP / standalone)
 *   - mysql-connector-j-9.6.0.jar sudah di-add ke Build Path Eclipse
 *   - Database "mentalhealth_db" sudah dibuat di MySQL
 *
 * Cara setup awal:
 *   1. Buka phpMyAdmin / MySQL Workbench
 *   2. Jalankan: CREATE DATABASE mentalhealth_db;
 *   3. Sesuaikan DB_USER & DB_PASS di bawah
 *   4. Jalankan aplikasi → tabel otomatis dibuat
 */
public class DatabaseHelper {

    // ── Konfigurasi koneksi — SESUAIKAN INI ─────────────────────
    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "3306";
    private static final String DB_NAME = "mentalhealth_db";
    private static final String DB_USER = "root";       // ganti jika perlu
    private static final String DB_PASS = "";           // ganti jika perlu

    private static final String DB_URL  =
        "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME
        + "?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";

    // ── Singleton ────────────────────────────────────────────────
    private static DatabaseHelper instance;
    private Connection conn;

    private DatabaseHelper() {
        connect();
        createTables();
    }

    public static DatabaseHelper getInstance() {
        if (instance == null) {
            instance = new DatabaseHelper();
        }
        return instance;
    }

    // ════════════════════════════════════════════════════════════
    //  KONEKSI
    // ════════════════════════════════════════════════════════════
    private void connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            System.out.println("[DB] Koneksi MySQL berhasil → " + DB_NAME);
        } catch (ClassNotFoundException e) {
            System.err.println("[DB ERROR] Driver tidak ditemukan. Pastikan JAR sudah di Build Path.");
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Gagal koneksi MySQL: " + e.getMessage());
            System.err.println("  → Pastikan MySQL server menyala dan kredensial benar.");
        }
    }

    /** Auto-reconnect jika koneksi terputus */
    private void ensureConnected() {
        try {
            if (conn == null || conn.isClosed() || !conn.isValid(2)) {
                System.out.println("[DB] Reconnecting...");
                connect();
            }
        } catch (SQLException e) {
            connect();
        }
    }

    public void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("[DB] Koneksi ditutup.");
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] closeConnection: " + e.getMessage());
        }
    }

    // ════════════════════════════════════════════════════════════
    //  CREATE TABLES
    // ════════════════════════════════════════════════════════════
    private void createTables() {
        String[] sqls = {
            // Mahasiswa
            "CREATE TABLE IF NOT EXISTS mahasiswa ("
            + "id_mahasiswa  INT          NOT NULL AUTO_INCREMENT,"
            + "nama          VARCHAR(100) NOT NULL,"
            + "jurusan       VARCHAR(100),"
            + "kontak        VARCHAR(50),"
            + "PRIMARY KEY (id_mahasiswa)"
            + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",

            // Konselor
            "CREATE TABLE IF NOT EXISTS konselor ("
            + "id_konselor   INT          NOT NULL AUTO_INCREMENT,"
            + "nama          VARCHAR(100) NOT NULL,"
            + "spesialisasi  VARCHAR(100),"
            + "kontak        VARCHAR(50),"
            + "PRIMARY KEY (id_konselor)"
            + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",

            // Tes Mental
            "CREATE TABLE IF NOT EXISTS tes_mental ("
            + "id_tes        VARCHAR(20)  NOT NULL,"
            + "tanggal_tes   DATETIME     NOT NULL,"
            + "skor          INT          NOT NULL,"
            + "kondisi       VARCHAR(20)  NOT NULL,"
            + "id_mahasiswa  INT          NOT NULL,"
            + "PRIMARY KEY (id_tes),"
            + "FOREIGN KEY (id_mahasiswa) REFERENCES mahasiswa(id_mahasiswa) ON DELETE CASCADE"
            + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",

            // Sesi Konseling
            "CREATE TABLE IF NOT EXISTS sesi_konseling ("
            + "id_sesi       VARCHAR(20)  NOT NULL,"
            + "tanggal       DATETIME     NOT NULL,"
            + "catatan       TEXT,"
            + "rekomendasi   TEXT,"
            + "status        VARCHAR(20)  DEFAULT 'Menunggu',"
            + "id_mahasiswa  INT          NOT NULL,"
            + "id_konselor   INT          NOT NULL,"
            + "PRIMARY KEY (id_sesi),"
            + "FOREIGN KEY (id_mahasiswa) REFERENCES mahasiswa(id_mahasiswa) ON DELETE CASCADE,"
            + "FOREIGN KEY (id_konselor)  REFERENCES konselor(id_konselor) ON DELETE CASCADE"
            + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",

            // Laporan Mental
            "CREATE TABLE IF NOT EXISTS laporan_mental ("
            + "id_laporan        VARCHAR(20)  NOT NULL,"
            + "periode_mulai     DATETIME     NOT NULL,"
            + "periode_selesai   DATETIME     NOT NULL,"
            + "ringkasan_kondisi TEXT,"
            + "id_mahasiswa      INT          NOT NULL,"
            + "PRIMARY KEY (id_laporan),"
            + "FOREIGN KEY (id_mahasiswa) REFERENCES mahasiswa(id_mahasiswa) ON DELETE CASCADE"
            + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
        };

        try (Statement st = conn.createStatement()) {
            for (String sql : sqls) {
                st.execute(sql);
            }
            System.out.println("[DB] Semua tabel siap.");
        } catch (SQLException e) {
            System.err.println("[DB ERROR] createTables: " + e.getMessage());
        }
    }

    // ════════════════════════════════════════════════════════════
    //  MAHASISWA — CRUD
    // ════════════════════════════════════════════════════════════

    /** Tambah mahasiswa baru, return id yang di-generate (-1 jika gagal) */
    public int insertMahasiswa(String nama, String jurusan, String kontak) {
        ensureConnected();
        String sql = "INSERT INTO mahasiswa (nama, jurusan, kontak) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nama);
            ps.setString(2, jurusan);
            ps.setString(3, kontak);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[DB ERROR] insertMahasiswa: " + e.getMessage());
        }
        return -1;
    }

    public List<Mahasiswa> getAllMahasiswa() {
        ensureConnected();
        List<Mahasiswa> list = new ArrayList<>();
        String sql = "SELECT * FROM mahasiswa ORDER BY id_mahasiswa";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Mahasiswa(
                    rs.getInt("id_mahasiswa"),
                    rs.getString("nama"),
                    rs.getString("jurusan"),
                    rs.getString("kontak")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] getAllMahasiswa: " + e.getMessage());
        }
        return list;
    }

    public boolean updateMahasiswa(int id, String nama, String jurusan, String kontak) {
        ensureConnected();
        String sql = "UPDATE mahasiswa SET nama=?, jurusan=?, kontak=? WHERE id_mahasiswa=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, jurusan);
            ps.setString(3, kontak);
            ps.setInt(4, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DB ERROR] updateMahasiswa: " + e.getMessage());
        }
        return false;
    }

    public boolean deleteMahasiswa(int id) {
        ensureConnected();
        String sql = "DELETE FROM mahasiswa WHERE id_mahasiswa=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DB ERROR] deleteMahasiswa: " + e.getMessage());
        }
        return false;
    }

    // ════════════════════════════════════════════════════════════
    //  KONSELOR — CRUD
    // ════════════════════════════════════════════════════════════

    public int insertKonselor(String nama, String spesialisasi, String kontak) {
        ensureConnected();
        String sql = "INSERT INTO konselor (nama, spesialisasi, kontak) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nama);
            ps.setString(2, spesialisasi);
            ps.setString(3, kontak);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[DB ERROR] insertKonselor: " + e.getMessage());
        }
        return -1;
    }

    public List<Konselor> getAllKonselor() {
        ensureConnected();
        List<Konselor> list = new ArrayList<>();
        String sql = "SELECT * FROM konselor ORDER BY id_konselor";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Konselor(
                    rs.getInt("id_konselor"),
                    rs.getString("nama"),
                    rs.getString("spesialisasi"),
                    rs.getString("kontak")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] getAllKonselor: " + e.getMessage());
        }
        return list;
    }

    public boolean updateKonselor(int id, String nama, String spesialisasi, String kontak) {
        ensureConnected();
        String sql = "UPDATE konselor SET nama=?, spesialisasi=?, kontak=? WHERE id_konselor=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, spesialisasi);
            ps.setString(3, kontak);
            ps.setInt(4, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DB ERROR] updateKonselor: " + e.getMessage());
        }
        return false;
    }

    public boolean deleteKonselor(int id) {
        ensureConnected();
        String sql = "DELETE FROM konselor WHERE id_konselor=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DB ERROR] deleteKonselor: " + e.getMessage());
        }
        return false;
    }

    // ════════════════════════════════════════════════════════════
    //  TES MENTAL — CRUD
    // ════════════════════════════════════════════════════════════

    public boolean insertTesMental(TesMental tes) {
        ensureConnected();
        String sql = "INSERT INTO tes_mental (id_tes, tanggal_tes, skor, kondisi, id_mahasiswa) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tes.getIdTes());
            ps.setTimestamp(2, new Timestamp(tes.getTanggalTes().getTime()));
            ps.setInt(3, tes.getSkor());
            ps.setString(4, tes.getKategoriKondisi());
            ps.setInt(5, tes.getIdMahasiswa());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DB ERROR] insertTesMental: " + e.getMessage());
        }
        return false;
    }

    public List<TesMental> getAllTesMental() {
        ensureConnected();
        List<TesMental> list = new ArrayList<>();
        String sql = "SELECT * FROM tes_mental ORDER BY tanggal_tes DESC";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new TesMental(
                    rs.getString("id_tes"),
                    new Date(rs.getTimestamp("tanggal_tes").getTime()),
                    rs.getInt("skor"),
                    rs.getInt("id_mahasiswa")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] getAllTesMental: " + e.getMessage());
        }
        return list;
    }

    /** Ambil tes mental milik 1 mahasiswa */
    public List<TesMental> getTesByMahasiswa(int idMahasiswa) {
        ensureConnected();
        List<TesMental> list = new ArrayList<>();
        String sql = "SELECT * FROM tes_mental WHERE id_mahasiswa=? ORDER BY tanggal_tes DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMahasiswa);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new TesMental(
                    rs.getString("id_tes"),
                    new Date(rs.getTimestamp("tanggal_tes").getTime()),
                    rs.getInt("skor"),
                    rs.getInt("id_mahasiswa")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] getTesByMahasiswa: " + e.getMessage());
        }
        return list;
    }

    public boolean deleteTesMental(String idTes) {
        ensureConnected();
        String sql = "DELETE FROM tes_mental WHERE id_tes=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idTes);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DB ERROR] deleteTesMental: " + e.getMessage());
        }
        return false;
    }

    // ════════════════════════════════════════════════════════════
    //  SESI KONSELING — CRUD
    // ════════════════════════════════════════════════════════════

    public boolean insertSesiKonseling(SesiKonseling sesi) {
        ensureConnected();
        String sql = "INSERT INTO sesi_konseling (id_sesi, tanggal, catatan, rekomendasi, status, id_mahasiswa, id_konselor) "
                   + "VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sesi.getIdKonseling());
            ps.setTimestamp(2, new Timestamp(sesi.getTanggal().getTime()));
            ps.setString(3, sesi.getCatatan());
            ps.setString(4, sesi.getRekomendasi());
            ps.setString(5, "Menunggu");
            ps.setInt(6, sesi.getIdMahasiswa());
            ps.setInt(7, sesi.getIdKonselor());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DB ERROR] insertSesiKonseling: " + e.getMessage());
        }
        return false;
    }

    public List<SesiKonseling> getAllSesiKonseling() {
        ensureConnected();
        List<SesiKonseling> list = new ArrayList<>();
        String sql = "SELECT * FROM sesi_konseling ORDER BY tanggal DESC";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                SesiKonseling s = new SesiKonseling(
                    rs.getString("id_sesi"),
                    new Date(rs.getTimestamp("tanggal").getTime()),
                    rs.getString("catatan"),
                    rs.getInt("id_mahasiswa"),
                    rs.getInt("id_konselor")
                );
                s.setRekomendasi(rs.getString("rekomendasi"));
                list.add(s);
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] getAllSesiKonseling: " + e.getMessage());
        }
        return list;
    }

    public boolean updateRekomendasi(String idSesi, String rekomendasi) {
        ensureConnected();
        String sql = "UPDATE sesi_konseling SET rekomendasi=? WHERE id_sesi=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rekomendasi);
            ps.setString(2, idSesi);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DB ERROR] updateRekomendasi: " + e.getMessage());
        }
        return false;
    }

    public boolean updateStatusSesi(String idSesi, String status) {
        ensureConnected();
        String sql = "UPDATE sesi_konseling SET status=? WHERE id_sesi=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, idSesi);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DB ERROR] updateStatusSesi: " + e.getMessage());
        }
        return false;
    }

    public boolean deleteSesiKonseling(String idSesi) {
        ensureConnected();
        String sql = "DELETE FROM sesi_konseling WHERE id_sesi=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idSesi);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DB ERROR] deleteSesiKonseling: " + e.getMessage());
        }
        return false;
    }

    // ════════════════════════════════════════════════════════════
    //  LAPORAN MENTAL — CRUD
    // ════════════════════════════════════════════════════════════

    public boolean insertLaporan(LaporanMental laporan) {
        ensureConnected();
        String sql = "INSERT INTO laporan_mental (id_laporan, periode_mulai, periode_selesai, ringkasan_kondisi, id_mahasiswa) "
                   + "VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, laporan.getIdLaporan());
            ps.setTimestamp(2, new Timestamp(laporan.getPeriodeMulai().getTime()));
            ps.setTimestamp(3, new Timestamp(laporan.getPeriodeSelesai().getTime()));
            ps.setString(4, laporan.getRingkasanKondisi());
            ps.setInt(5, laporan.getIdMahasiswa());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DB ERROR] insertLaporan: " + e.getMessage());
        }
        return false;
    }

    public List<LaporanMental> getAllLaporan() {
        ensureConnected();
        List<LaporanMental> list = new ArrayList<>();
        String sql = "SELECT * FROM laporan_mental ORDER BY periode_mulai DESC";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new LaporanMental(
                    rs.getString("id_laporan"),
                    new Date(rs.getTimestamp("periode_mulai").getTime()),
                    new Date(rs.getTimestamp("periode_selesai").getTime()),
                    rs.getString("ringkasan_kondisi"),
                    rs.getInt("id_mahasiswa")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] getAllLaporan: " + e.getMessage());
        }
        return list;
    }

    public boolean deleteLaporan(String idLaporan) {
        ensureConnected();
        String sql = "DELETE FROM laporan_mental WHERE id_laporan=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idLaporan);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DB ERROR] deleteLaporan: " + e.getMessage());
        }
        return false;
    }

    // ════════════════════════════════════════════════════════════
    //  UTILITY
    // ════════════════════════════════════════════════════════════

    public boolean tesMentalExists(String idTes) {
        ensureConnected();
        String sql = "SELECT 1 FROM tes_mental WHERE id_tes=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idTes);
            return ps.executeQuery().next();
        } catch (SQLException e) { return false; }
    }

    public boolean sesiExists(String idSesi) {
        ensureConnected();
        String sql = "SELECT 1 FROM sesi_konseling WHERE id_sesi=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idSesi);
            return ps.executeQuery().next();
        } catch (SQLException e) { return false; }
    }

    /** Hitung jumlah baris tabel (untuk statistik di footer) */
    public int countRows(String tableName) {
        ensureConnected();
        String sql = "SELECT COUNT(*) FROM " + tableName;
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[DB ERROR] countRows: " + e.getMessage());
        }
        return 0;
    }
}
