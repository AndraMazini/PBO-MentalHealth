package mentalhealth;

import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;

/**
 * AppGUI v5 — MentalCare UPGRADED
 *
 *  ✅ Login & Role-based access (Admin / Psikolog / Mahasiswa)
 *  ✅ Psikolog daftar → harus disetujui Admin dahulu
 *  ✅ Mahasiswa mengajukan tes mental → Psikolog yang menginput skor
 *  ✅ Mahasiswa ajukan sesi konseling → Psikolog approve/reject
 *  ✅ Tab Konselor: daftar psikolog TIDAK ditampilkan ke mahasiswa
 *  ✅ UI upgrade: warm earthy palette, rounded cards, animated header
 *
 * Akun Demo:
 *   Admin     → admin / admin123
 *   Psikolog  → psikolog / psikolog123
 *   Mahasiswa → (nama depan lowercase) / mhs123  mis: aliandra / mhs123
 */
public class AppGUI extends JFrame {

    // ── Enum Role ──────────────────────────────────────────────
    private enum Role { ADMIN, PSIKOLOG, MAHASISWA }

    // ── Session ────────────────────────────────────────────────
    private Role      currentRole;
    private Mahasiswa currentMhs;

 // ── Data ──────────────────────────────────────────────────
    private final List<Mahasiswa>      daftarMahasiswa = new ArrayList<>();
    private final List<Konselor>       daftarKonselor  = new ArrayList<>();
    private final List<TesMental>      daftarTes       = new ArrayList<>();
    private final List<SesiKonseling>  daftarSesi      = new ArrayList<>();
    private final List<LaporanMental>  daftarLaporan   = new ArrayList<>();
    private final DatabaseHelper db = DatabaseHelper.getInstance();
    private int idMhsCounter  = 1;
    private int idTesCounter  = 1;
    private int idSesiCounter = 1;
    private int idLapCounter  = 1;

    // ── Tambahan Data Baru untuk Alur Klinis Terstruktur ──
    private static final String[] INSTRUMEN_TES = {
        "BDI (Beck Depression Inventory)", 
        "BAI (Beck Anxiety Inventory)", 
        "MMPI (Minnesota Multiphasic Personality Inventory)", 
        "SRQ-20 (Self-Reporting Questionnaire)"
    };

    // Format Baru pendingTes: 
    // [0:idMhs, 1:keluhan, 2:durasi, 3:riwayat, 4:alatTes, 5:skor, 6:idRequest, 7:status, 8:treatmentPlan]
    // Status transisi: "Menunggu Approval" -> "Sedang Diproses" -> "Selesai" / "Ditolak"
    private final List<String[]> pendingTes1 = new ArrayList<>();
    
    // ── Credentials ────────────────────────────────────────────
    private static final String ADMIN_USER    = "admin";
    private static final String ADMIN_PASS    = "admin123";
    private static final String PSIKOLOG_USER = "psikolog";
    private static final String PSIKOLOG_PASS = "psikolog123";
    private static final String MHS_PASS      = "mhs123";

    // ── Pending psikolog (menunggu admin) ──────────────────────
    // Format: [nama, spesialisasi, kontak, username, password, linkSertifikat]
    private final List<String[]>       pendingPsikolog = new ArrayList<>();

    // ── Link sertifikat psikolog yang sudah di-approve ─────────
    // Format: [username, linkSertifikat]
    private final Map<String, String>  sertifikatPsikolog = new HashMap<>();

    // ── Psikolog yang sudah di-approve admin ───────────────────
    // Format: [username, password, nama]
    private final List<String[]>       approvedPsikologCredentials = new ArrayList<>();

    // ── Pending sesi konseling (menunggu psikolog) ─────────────
    private final List<SesiKonseling>  pendingSesi  = new ArrayList<>();
    private final Map<String, String>  sesiStatus   = new HashMap<>();

    // ── Pending permintaan tes mental dari mahasiswa ────────────
    // Format: [idMhs, namaKeluhan, idRequest]
    private final List<String[]>       pendingTes   = new ArrayList<>();
    private int idReqCounter = 1;

    // ══════════════════════════════════════════════════════════
    //  UPGRADED PALETTE — Warm Earthy (terinspirasi pijarpsikologi)
    // ══════════════════════════════════════════════════════════
    private static final Color BG           = new Color(0xFAF7F4);   // warm off-white
    private static final Color BG2          = new Color(0xF3EDE6);   // slightly warmer
    private static final Color SURFACE      = new Color(0xFFFFFF);
    private static final Color SURFACE2     = new Color(0xFDF9F6);
    private static final Color BORDER_CLR   = new Color(0xE8DDD4);
    private static final Color BORDER2      = new Color(0xD4C5B8);

    private static final Color TEXT_PRI     = new Color(0x2C1810);   // deep warm brown
    private static final Color TEXT_SEC     = new Color(0x7D6B60);   // muted warm brown
    private static final Color TEXT_HINT    = new Color(0xA8978C);

    // Primary accent: terracotta/brick red seperti pijarpsikologi
    private static final Color ACCENT       = new Color(0xC0392B);   // deep terracotta
    private static final Color ACCENT_SOFT  = new Color(0xE8705C);   // lighter terracotta
    private static final Color ACCENT_LT    = new Color(0xFDF0EE);   // very light accent bg
    private static final Color ACCENT_MID   = new Color(0xF9D5CF);

    // Secondary: sage green (calm/nature)
    private static final Color SAGE         = new Color(0x4A7C59);
    private static final Color SAGE_LT      = new Color(0xE8F3EC);
    private static final Color SAGE_MID     = new Color(0xB8D9C3);

    // Tertiary: warm navy
    private static final Color NAVY         = new Color(0x2D4A6B);
    private static final Color NAVY_LT      = new Color(0xE8EFF6);
    private static final Color NAVY_MID     = new Color(0xB0C6DC);

    // Admin purple
    private static final Color PLUM         = new Color(0x6B3FA0);
    private static final Color PLUM_LT      = new Color(0xF2ECF9);

    // Warning/danger
    private static final Color DANGER       = new Color(0xC0392B);
    private static final Color DANGER_LT    = new Color(0xFEF0EE);
    private static final Color WARN         = new Color(0xD68910);
    private static final Color WARN_LT      = new Color(0xFEF9E7);

    // Header
    private static final Color HEADER_BG    = new Color(0x1E0E07);   // very dark warm brown
    private static final Color HEADER_ACCENT= new Color(0xE8705C);

    // Badge colors
    private static final Color BADGE_NORM   = new Color(0x1D7A3A);	
    private static final Color BADGE_RING   = new Color(0x1A5C9E);
    private static final Color BADGE_SED    = new Color(0xC17D11);
    private static final Color BADGE_BERAT  = new Color(0xB03020);

    // Role accent
    private static final Color PSIKOLOG_ACCENT = SAGE;
    private static final Color MHS_ACCENT      = NAVY;
    private static final Color ADMIN_ACCENT    = PLUM;

    // ── Fonts ──────────────────────────────────────────────────
    private static final Font FNT_TITLE  = new Font("Georgia",   Font.BOLD,  22);
    private static final Font FNT_H2     = new Font("Georgia",   Font.BOLD,  16);
    private static final Font FNT_SUB    = new Font("Segoe UI",  Font.PLAIN, 11);
    private static final Font FNT_LABEL  = new Font("Segoe UI",  Font.BOLD,  12);
    private static final Font FNT_BODY   = new Font("Segoe UI",  Font.PLAIN, 12);
    private static final Font FNT_SMALL  = new Font("Segoe UI",  Font.PLAIN, 11);
    private static final Font FNT_BTN    = new Font("Segoe UI",  Font.BOLD,  12);
    private static final Font FNT_TH     = new Font("Segoe UI",  Font.BOLD,  11);
    private static final Font FNT_MONO   = new Font("Consolas",  Font.PLAIN, 12);
    private static final Font FNT_BRAND  = new Font("Georgia",   Font.BOLD,  28);
    private static final Font FNT_BADGE  = new Font("Segoe UI",  Font.BOLD,  10);

    // ── Tab State fields ───────────────────────────────────────
    private JTextField tfNama, tfJurusan, tfKontak;
    private JButton    btnTambahMhs, btnSimpanEdit, btnBatalEdit;
    private JLabel     lblFormMhs;
    private int        editingMhsId = -1;
    private DefaultTableModel modelMhs;
    private JTable     tableMhs;
    private JTextField tfCariMhs;
    private TableRowSorter<DefaultTableModel> sorterMhs;

    private JTextField tfNamaK, tfSpesialisasi, tfKontakK;
    private DefaultTableModel modelKonselor;
    private JTable     tableKonselor;
    private JTextField tfCariK;
    private TableRowSorter<DefaultTableModel> sorterK;

    private JComboBox<String> cbMhsTes;
    private JSpinner spinnerSkor;
    private DefaultTableModel modelTes;
    private JTextField tfCariTes;
    private TableRowSorter<DefaultTableModel> sorterTes;

    private JComboBox<String> cbMhsSesi, cbKonselorSesi, cbSesiRek;
    private JTextArea  taCatatan, taRekomendasi;
    private DefaultTableModel modelSesi;
    private JTextField tfCariSesi;
    private TableRowSorter<DefaultTableModel> sorterSesi;

    private JComboBox<String> cbMhsLaporan;
    private JTextArea  taRingkasan, taOutputLaporan;

    private DefaultTableModel modelMyTes, modelMySesi;

    private DefaultTableModel modelPendingPsikolog;
    private JTable tablePendingPsikolog;

    private DefaultTableModel modelPendingSesi;
    private JTable tablePendingSesi;

    // Ajukan sesi (mahasiswa)
    private JTextArea taAjukanCatatan;
    private JComboBox<String> cbAjukanKonselor;
    private DefaultTableModel modelAjukanSesi;

    // Permintaan tes mental (mahasiswa)
    private JTextArea taKeluhanTes;
    private DefaultTableModel modelReqTes;

    // Approval permintaan tes mental (psikolog)
    private DefaultTableModel modelPendingTes;
    private JTable tablePendingTes;

    // ── ANAMNESA — Wawancara Klinis Terstruktur ────────────────
    // Format: [idMhs, tanggal, idAnamnesa, keluhan, durasi, sebelumnya, tidur, makan,
    //          aktivitas, sosial, keluarga, riwayatMental, obat, tujuanKonseling, statusAnamnesa]
    // statusAnamnesa: "Draft" | "Selesai"
    private final List<String[]> daftarAnamnesa = new ArrayList<>();
    private int idAnamnesaCounter = 1;
    // Apakah mahasiswa sudah punya anamnesa aktif (Selesai)?
    private boolean anamnesa_selesai = false;

    // Tabel sertifikat psikolog (semua role)
    private DefaultTableModel modelSertifikat;

    // ═══════════════════════════════════════════════════════════
    public AppGUI() {
        setTitle("MentalCare — Sistem Kesehatan Mental Mahasiswa");
        setSize(460, 640);
        setMinimumSize(new Dimension(400, 460));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);

        seedData();
        showLoginScreen();
    }

    // ══════════════════════════════════════════════════════════
    //  LOGIN SCREEN
    // ══════════════════════════════════════════════════════════
    private void showLoginScreen() {
        setContentPane(buildLoginPanel());
        revalidate();
        repaint();
    }

    private JPanel buildLoginPanel() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);

        // ── Hero header ─────────────────────────────────────────
        JPanel hero = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // gradient background
                GradientPaint gp = new GradientPaint(0, 0, HEADER_BG, getWidth(), getHeight(), new Color(0x3D1A10));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // decorative circle
                g2.setColor(new Color(0xE8705C, true));
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.08f));
                g2.fillOval(-60, -60, 280, 280);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.05f));
                g2.fillOval(getWidth()-100, getHeight()-80, 200, 200);
                g2.dispose();
            }
        };
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        hero.setBorder(new EmptyBorder(44, 40, 40, 40));

        JLabel logoIcon = new JLabel("✦");
        logoIcon.setFont(new Font("Segoe UI", Font.PLAIN, 32));
        logoIcon.setForeground(HEADER_ACCENT);
        logoIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel brandLbl = new JLabel("MentalCare");
        brandLbl.setFont(FNT_BRAND);
        brandLbl.setForeground(Color.WHITE);
        brandLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel taglineLbl = new JLabel("Sistem Manajemen Kesehatan Mental Mahasiswa");
        taglineLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        taglineLbl.setForeground(new Color(0xB8A09A));
        taglineLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtagline = new JLabel("Kelompok 4 · PBO ITENAS 2026");
        subtagline.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        subtagline.setForeground(new Color(0x7A6060));
        subtagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        hero.add(logoIcon);
        hero.add(Box.createVerticalStrut(8));
        hero.add(brandLbl);
        hero.add(Box.createVerticalStrut(6));
        hero.add(taglineLbl);
        hero.add(Box.createVerticalStrut(3));
        hero.add(subtagline);

        // ── Form panel ──────────────────────────────────────────
        JPanel form = new JPanel();
        form.setBackground(SURFACE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(28, 36, 28, 36));

        JLabel loginTitle = lbl("Masuk ke Akun Anda", FNT_H2, TEXT_PRI);
        loginTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel loginSub = lbl("Gunakan username dan password yang terdaftar", FNT_SMALL, TEXT_SEC);
        loginSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField tfUser = modernField("Username");
        JPasswordField tfPass = new JPasswordField();
        styleField(tfPass);
        tfUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tfPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tfUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        tfPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel errLbl = lbl("", FNT_SMALL, DANGER);
        errLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnLogin = buildBtn("Masuk →", ACCENT, Color.WHITE);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Divider
        JSeparator div = new JSeparator();
        div.setForeground(BORDER_CLR);
        div.setAlignmentX(Component.LEFT_ALIGNMENT);
        div.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        // Register buttons
        JLabel regLabel = lbl("Belum punya akun?", FNT_SMALL, TEXT_SEC);
        regLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel regRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        regRow.setOpaque(false);
        regRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnDaftar = linkButton("Daftar sebagai Psikolog", PLUM);
        JButton btnDaftarMhs = linkButton("Daftar sebagai Mahasiswa", NAVY);
        btnDaftar.addActionListener(e -> showRegisterPsikologDialog());
        btnDaftarMhs.addActionListener(e -> showRegisterMahasiswaDialog());

        regRow.add(btnDaftar);
        regRow.add(lbl("·", FNT_SMALL, TEXT_HINT));
        regRow.add(btnDaftarMhs);


        Runnable doLogin = () -> {
            String user = tfUser.getText().trim().toLowerCase();
            String pass = new String(tfPass.getPassword());
            errLbl.setText("");

            if (user.equals(ADMIN_USER) && pass.equals(ADMIN_PASS)) {
                currentRole = Role.ADMIN; currentMhs = null; showMainApp();
            } else if (user.equals(PSIKOLOG_USER) && pass.equals(PSIKOLOG_PASS)) {
                currentRole = Role.PSIKOLOG; currentMhs = null; showMainApp();
            } else {
                // Cek psikolog yang sudah di-approve admin
                boolean foundApproved = false;
                for (String[] pk : approvedPsikologCredentials) {
                    if (pk[0].toLowerCase().equals(user) && pk[1].equals(pass)) {
                        currentRole = Role.PSIKOLOG; currentMhs = null; showMainApp();
                        foundApproved = true; break;
                    }
                }
                if (!foundApproved) {
                    // Cek mahasiswa
                    Mahasiswa found = null;
                    for (Mahasiswa m : daftarMahasiswa) {
                        String uname = m.getNama().split(" ")[0].toLowerCase();
                        if (uname.equals(user) && pass.equals(MHS_PASS)) { found = m; break; }
                    }
                    if (found != null) {
                        currentRole = Role.MAHASISWA; currentMhs = found; showMainApp();
                    } else {
                        errLbl.setText("✗  Username atau password salah.");
                        tfPass.setText("");
                    }
                }
            }
        };

        btnLogin.addActionListener(e -> doLogin.run());
        tfPass.addActionListener(e -> doLogin.run());
        tfUser.addActionListener(e -> tfPass.requestFocus());

        form.add(loginTitle);
        form.add(Box.createVerticalStrut(4));
        form.add(loginSub);
        form.add(Box.createVerticalStrut(22));
        form.add(fieldLabel("Username")); form.add(Box.createVerticalStrut(4));
        form.add(tfUser);
        form.add(Box.createVerticalStrut(14));
        form.add(fieldLabel("Password")); form.add(Box.createVerticalStrut(4));
        form.add(tfPass);
        form.add(Box.createVerticalStrut(6));
        form.add(errLbl);
        form.add(Box.createVerticalStrut(18));
        form.add(btnLogin);
        form.add(Box.createVerticalStrut(20));
        form.add(div);
        form.add(Box.createVerticalStrut(14));
        form.add(regLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(regRow);
        form.add(Box.createVerticalStrut(18));
       

        root.add(hero, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(form);
        sp.setBorder(null);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUnitIncrement(12);
        sp.getViewport().setBackground(SURFACE);
        root.add(sp, BorderLayout.CENTER);
        return root;
    }

    // ══════════════════════════════════════════════════════════
    //  MAIN APP
    // ══════════════════════════════════════════════════════════
    private void showMainApp() {
        String titleSuffix = currentRole == Role.ADMIN ? "Dashboard Admin"
            : currentRole == Role.PSIKOLOG ? "Dashboard Psikolog"
            : "Dashboard Mahasiswa · " + currentMhs.getNama();
        setTitle("MentalCare — " + titleSuffix);
        setSize(1020, 720);
        setMinimumSize(new Dimension(880, 600));
        setResizable(true);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildAppHeader(), BorderLayout.NORTH);
        root.add(buildTabs(),      BorderLayout.CENTER);
        root.add(buildFooter(),    BorderLayout.SOUTH);

        setContentPane(root);
        revalidate();
        repaint();
        refreshAll();
    }

    // ── Header ─────────────────────────────────────────────────
    private JPanel buildAppHeader() {
        JPanel h = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, HEADER_BG, getWidth(), 0, new Color(0x2D1008));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // subtle decoration
                g2.setColor(new Color(0xE8705C, true));
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.06f));
                g2.fillOval(getWidth() - 150, -40, 200, 120);
                g2.dispose();
            }
        };
        h.setOpaque(false);
        h.setBorder(new EmptyBorder(14, 24, 14, 24));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);

        JLabel logo = new JLabel("✦");
        logo.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        logo.setForeground(HEADER_ACCENT);

        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 2));
        titles.setOpaque(false);
        titles.add(lbl("MentalCare", new Font("Georgia", Font.BOLD, 18), Color.WHITE));
        titles.add(lbl("Kesehatan Mental Mahasiswa · ITENAS 2026", FNT_SMALL, new Color(0x8A7070)));

        left.add(logo);
        left.add(titles);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);

        // Role badge
        Color roleClr; String roleText; Color roleBg;
        if (currentRole == Role.ADMIN) {
            roleClr = new Color(0xC084FC); roleText = "✦ Admin"; roleBg = new Color(0x3D1F6B);
        } else if (currentRole == Role.PSIKOLOG) {
            roleClr = new Color(0x6FCFA0); roleText = "✦ Psikolog"; roleBg = new Color(0x1A3D2B);
        } else {
            roleClr = new Color(0x7BAED4); roleText = "✦ " + currentMhs.getNama(); roleBg = new Color(0x1A2D4A);
        }

        JLabel roleBadge = new JLabel(roleText);
        roleBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        roleBadge.setForeground(roleClr);
        roleBadge.setOpaque(true);
        roleBadge.setBackground(roleBg);
        roleBadge.setBorder(new EmptyBorder(5, 12, 5, 12));

        JButton btnLogout = new JButton("Keluar");
        btnLogout.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btnLogout.setForeground(new Color(0x9C8A84));
        btnLogout.setBackground(new Color(0x2D1A14));
        btnLogout.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x3D2820), 1, true),
            new EmptyBorder(5, 12, 5, 12)));
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogout.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnLogout.setBackground(new Color(0x4D2A20)); }
            public void mouseExited(MouseEvent e) { btnLogout.setBackground(new Color(0x2D1A14)); }
        });
        btnLogout.addActionListener(e -> {
            currentRole = null; currentMhs = null;
            anamnesa_selesai = false;
            setSize(460, 640);
            setMinimumSize(new Dimension(400, 460));
            setLocationRelativeTo(null);
            // Reset models
            modelMhs = null; modelKonselor = null; modelTes = null;
            modelSesi = null; modelMyTes = null; modelMySesi = null;
            modelPendingPsikolog = null; tablePendingPsikolog = null;
            modelPendingSesi = null; tablePendingSesi = null;
            modelAjukanSesi = null; modelReqTes = null;
            modelPendingTes = null; tablePendingTes = null;
            taOutputLaporan = null; cbAjukanKonselor = null;
            cbMhsTes = null; cbMhsLaporan = null; cbSesiRek = null;
            laporanContentPanel = null; riwayatAnamnesaPanel = null;
            showLoginScreen();
        });

        right.add(roleBadge);
        right.add(btnLogout);
        h.add(left,  BorderLayout.WEST);
        h.add(right, BorderLayout.EAST);
        return h;
    }

    // ── Tabs by Role ───────────────────────────────────────────
    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(FNT_LABEL);
        tabs.setBackground(BG);

        // Custom tab styling
        UIManager.put("TabbedPane.selected", SURFACE);
        UIManager.put("TabbedPane.background", BG2);
        UIManager.put("TabbedPane.contentAreaColor", SURFACE);
        UIManager.put("TabbedPane.tabAreaBackground", BG2);

        if (currentRole == Role.ADMIN) {
            tabs.addTab("  ✦ Approval Psikolog  ", buildTabApprovalPsikolog());
            tabs.addTab("  ⊕ Data Mahasiswa  ",    buildTabMahasiswa());
            tabs.addTab("  📜 Sertifikat Psikolog  ", buildTabSertifikat());
        } else if (currentRole == Role.PSIKOLOG) {
            tabs.addTab("  ⊕ Mahasiswa  ",       buildTabMahasiswa());
            tabs.addTab("  ✎ Tes Mental  ",      buildTabTes_Psikolog());
            tabs.addTab("  ◎ Konseling  ",       buildTabSesi());
            tabs.addTab("  ☰ Laporan  ",         buildTabLaporan());
            tabs.addTab("  📜 Sertifikat  ",     buildTabSertifikat());
        } else {
            // Mahasiswa
            tabs.addTab("  📋 Anamnesa  ",            buildTabAnamnesa());
            tabs.addTab("  ✎ Ajukan Tes Mental  ",   buildTabTes_Mahasiswa());
            tabs.addTab("  ◎ Ajukan Konseling  ",    buildTabAjukanKonseling());
            tabs.addTab("  ◑ Riwayat Konseling  ",   buildTabSesi_Mahasiswa());
            tabs.addTab("  ☰ Laporan Saya  ",        buildTabLaporan_Mahasiswa());
            tabs.addTab("  📜 Sertifikat Psikolog  ", buildTabSertifikat());
        }
        return tabs;
    }

    private JPanel buildFooter() {
        JPanel f = new JPanel(new BorderLayout());
        f.setBackground(BG2);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR),
            new EmptyBorder(7, 20, 7, 20)));
        f.add(lbl("Data tersimpan ke MySQL — mentalhealth_db", FNT_SMALL, TEXT_HINT), BorderLayout.WEST);
        f.add(lbl("MentalCare v5.0 — PBO ITENAS 2026", FNT_SMALL, TEXT_HINT), BorderLayout.EAST);
        return f;
    }

    // ══════════════════════════════════════════════════════════
    //  TAB — Mahasiswa CRUD (Psikolog/Admin)
    // ══════════════════════════════════════════════════════════
    private JPanel buildTabMahasiswa() {
        JPanel panel = new JPanel(new BorderLayout(16, 0));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel card = card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(272, 0));

        lblFormMhs = lbl("Tambah Mahasiswa Baru", FNT_LABEL, PSIKOLOG_ACCENT);
        lblFormMhs.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblFormMhs.setBorder(new EmptyBorder(0, 0, 14, 0));

        tfNama    = modernField("Nama lengkap");
        tfJurusan = modernField("Jurusan / Program studi");
        tfKontak  = modernField("No. HP / Email");

        btnTambahMhs  = buildBtn("+ Tambah",            PSIKOLOG_ACCENT, Color.WHITE);
        btnSimpanEdit = buildBtn("✔ Simpan Perubahan",  new Color(0x1A6B35), Color.WHITE);
        btnBatalEdit  = buildBtn("Batal",                SURFACE, TEXT_SEC);
        JButton btnHapus = buildBtn("✕ Hapus Terpilih", DANGER, Color.WHITE);
        btnBatalEdit.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true), new EmptyBorder(7, 14, 7, 14)));

        btnSimpanEdit.setVisible(false); btnBatalEdit.setVisible(false);
        btnTambahMhs .addActionListener(e -> tambahMahasiswa());
        btnSimpanEdit.addActionListener(e -> simpanEditMahasiswa());
        btnBatalEdit .addActionListener(e -> batalEditMahasiswa());
        btnHapus     .addActionListener(e -> hapusMahasiswa());

        card.add(lblFormMhs);
        card.add(fieldGroup("Nama",    tfNama));    card.add(Box.createVerticalStrut(10));
        card.add(fieldGroup("Jurusan", tfJurusan)); card.add(Box.createVerticalStrut(10));
        card.add(fieldGroup("Kontak",  tfKontak));  card.add(Box.createVerticalStrut(16));
        card.add(fullW(btnTambahMhs));  card.add(Box.createVerticalStrut(6));
        card.add(fullW(btnSimpanEdit)); card.add(Box.createVerticalStrut(6));
        card.add(fullW(btnBatalEdit));  card.add(Box.createVerticalStrut(16));
        card.add(separator());          card.add(Box.createVerticalStrut(12));
        card.add(fullW(btnHapus));      card.add(Box.createVerticalGlue());

        JPanel right = new JPanel(new BorderLayout(0, 10));
        right.setOpaque(false);

        tfCariMhs = searchBar("Cari nama atau jurusan...");
        right.add(tfCariMhs, BorderLayout.NORTH);

        modelMhs  = noEditModel("ID", "Nama", "Jurusan", "Kontak");
        tableMhs  = mkTable(modelMhs);
        sorterMhs = new TableRowSorter<>(modelMhs);
        tableMhs.setRowSorter(sorterMhs);
        tableMhs.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadMhsKeForm();
        });
        tfCariMhs.getDocument().addDocumentListener(docL(() -> {
            String t = tfCariMhs.getText();
            sorterMhs.setRowFilter(t.equals("Cari nama atau jurusan...") || t.isEmpty()
                ? null : RowFilter.regexFilter("(?i)" + t, 1, 2));
        }));

        right.add(tableScroll(tableMhs, "Daftar Mahasiswa  — klik baris untuk edit"), BorderLayout.CENTER);
        panel.add(card,  BorderLayout.WEST);
        panel.add(right, BorderLayout.CENTER);
        return panel;
    }

    // ══════════════════════════════════════════════════════════
    //  TAB — Tes Mental (PSIKOLOG: input skor + approve request)
    // ══════════════════════════════════════════════════════════
    private JPanel buildTabTes_Psikolog() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 0));
        wrapper.setBackground(BG);

        // ── Panel atas: Approval permintaan tes dari mahasiswa ──
        JPanel approvalPanel = buildApprovalTesMentalPanel();
     // ── Panel bawah: Input tes langsung Klinis Terstruktur ──
        JPanel panel = new JPanel(new BorderLayout(16, 0));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(10, 20, 20, 20));

        JPanel card = card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(290, 0)); // Diperlebar sedikit agar muat JComboBox baru

        JLabel lbl = lbl("Input Tes Mental Langsung", FNT_LABEL, PSIKOLOG_ACCENT);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(0, 0, 14, 0));

        JLabel subLbl = lbl("Input hasil rekam medis manual untuk mahasiswa secara langsung", FNT_SMALL, TEXT_SEC);
        subLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        subLbl.setBorder(new EmptyBorder(0, 0, 10, 0));

        cbMhsTes    = modernCombo();
        spinnerSkor = new JSpinner(new SpinnerNumberModel(75, 0, 100, 1));
        styleSpinner(spinnerSkor);

        // Tambahan input JComboBox Pilihan Alat Tes untuk pencatatan langsung
        JComboBox<String> cbAlatLangsung = new JComboBox<>(INSTRUMEN_TES);
        cbAlatLangsung.setFont(FNT_BODY);
        cbAlatLangsung.setBackground(SURFACE);

        // Tambahan input JComboBox Rencana Intervensi untuk pencatatan langsung
        JComboBox<String> cbIntervensiLangsung = new JComboBox<>(new String[]{
            "Psikoterapi / Konseling Lanjutan", 
            "Rujuk ke Psikiater (Butuh Farmakoterapi/Obat)"
        });
        cbIntervensiLangsung.setFont(FNT_BODY);
        cbIntervensiLangsung.setBackground(SURFACE);

        JPanel legend = buildLegend();
        legend.setAlignmentX(Component.LEFT_ALIGNMENT);
        legend.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JButton btnTes = buildBtn("+ Catat Tes Mental", PSIKOLOG_ACCENT, Color.WHITE);
        btnTes.addActionListener(e -> {
            if (daftarMahasiswa.isEmpty()) { showErr("Tambahkan data mahasiswa terlebih dahulu!"); return; }
            Mahasiswa mhs = daftarMahasiswa.get(cbMhsTes.getSelectedIndex());
            int skor = (int) spinnerSkor.getValue();
            String idTes = "T" + String.format("%03d", idTesCounter++);
            TesMental tes = new TesMental(idTes, new Date(), skor, mhs.getIdMahasiswa());

            // Simpan ke rekam medis utama database lokal
            boolean ok = db.insertTesMental(tes);
            if (!ok) { showErr("Gagal menyimpan data tes ke database!"); idTesCounter--; return; }

            daftarTes.add(tes); 
            mhs.ikutTesMental(tes);

            // Simpan tiruan log rekam medis langsung ke array pendingTes agar sinkron saat di-refresh
            String reqId = "R" + String.format("%03d", idReqCounter++);
            pendingTes.add(new String[]{
                String.valueOf(mhs.getIdMahasiswa()), 
                "Pencatatan rekam medis langsung oleh Psikolog.", 
                "-", "-", 
                (String) cbAlatLangsung.getSelectedItem(), 
                String.valueOf(skor), 
                reqId, 
                "Selesai", 
                (String) cbIntervensiLangsung.getSelectedItem()
            });

            refreshAll();
            showInfo("Rekam medis langsung berhasil disimpan!\n" + mhs.getNama() + " — Kategori: " + tes.getKategoriKondisi());
        });

        card.add(lbl); card.add(subLbl);
        card.add(fieldGroupCombo("Pilih Mahasiswa", cbMhsTes));  card.add(Box.createVerticalStrut(8));
        card.add(fieldGroupCombo("Pilih Alat Tes", cbAlatLangsung));  card.add(Box.createVerticalStrut(8));
        card.add(fieldGroupSpinner("Skor Pemeriksaan (0–100)", spinnerSkor)); card.add(Box.createVerticalStrut(8));
        card.add(fieldGroupCombo("Rencana Intervensi", cbIntervensiLangsung)); card.add(Box.createVerticalStrut(10));
        card.add(fullW(btnTes)); card.add(Box.createVerticalStrut(14));
        card.add(separator()); card.add(Box.createVerticalStrut(10));
        card.add(legend); card.add(Box.createVerticalGlue());

        JPanel right = new JPanel(new BorderLayout(0, 10));
        right.setOpaque(false);

        tfCariTes = searchBar("Cari nama atau kategori...");
        right.add(tfCariTes, BorderLayout.NORTH);

        modelTes  = noEditModel("ID Tes", "Mahasiswa", "Skor", "Kategori", "Perlu Konseling?");
        JTable tbl = mkTable(modelTes);
        tbl.getColumnModel().getColumn(3).setCellRenderer(kategoriRenderer());
        tbl.getColumnModel().getColumn(4).setCellRenderer(perluRenderer());
        sorterTes  = new TableRowSorter<>(modelTes);
        tbl.setRowSorter(sorterTes);
        tfCariTes.getDocument().addDocumentListener(docL(() -> {
            String t = tfCariTes.getText();
            sorterTes.setRowFilter(t.equals("Cari nama atau kategori...") || t.isEmpty()
                ? null : RowFilter.regexFilter("(?i)" + t, 1, 3));
        }));

        right.add(tableScroll(tbl, "Riwayat Tes Mental — Semua Mahasiswa"), BorderLayout.CENTER);

        panel.add(card,  BorderLayout.WEST);
        panel.add(right, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, approvalPanel, panel);
        split.setDividerLocation(300);
        split.setResizeWeight(0.45);
        split.setDividerSize(6);
        split.setOpaque(false);
        split.setBorder(null);

        wrapper.add(split, BorderLayout.CENTER);
        return wrapper;
    }
    // ── Sub-panel: Approval permintaan tes mental ──────────────
    private JPanel buildApprovalTesMentalPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(20, 20, 10, 20));

        // Header info card
        JPanel infoCard = infoCardPanel("Permintaan Tes Mental dari Mahasiswa",
            "Daftar mahasiswa yang mengajukan permintaan tes mental.",
            WARN_LT, new Color(0xF4D03F), WARN);

        modelPendingTes = noEditModel("ID Req", "Mahasiswa", "Keluhan / Keterangan", "Status");
        tablePendingTes = mkTable(modelPendingTes);
        tablePendingTes.getColumnModel().getColumn(3).setCellRenderer(statusRenderer());

        // ── BARU: Struktur Multi-Tombol untuk Alur Klinis Terstruktur (Urutan No. 3) ──
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);

        // ── BARU: Tombol Lihat Hasil Anamnesa (Paling Kiri) ──
        JButton btnLihatAnamnesa = buildBtn("🔍 Lihat Hasil Anamnesa", NAVY, Color.WHITE);
        btnLihatAnamnesa.addActionListener(e -> {
            int row = tablePendingTes.getSelectedRow();
            if (row < 0) { showErr("Pilih baris pengajuan mahasiswa terlebih dahulu!"); return; }
            int modelRow = tablePendingTes.convertRowIndexToModel(row);
            
            String[] reqData = pendingTes.get(modelRow);
            String idMhsTarget = reqData[0]; // Ambil ID Mahasiswa dari baris terpilih
            
            // Cari kecocokan data anamnesa milik mahasiswa ini di daftarAnamnesa
            String[] anamnesaTerpilih = null;
            for (String[] a : daftarAnamnesa) {
                if (a[0].equals(idMhsTarget)) {
                    anamnesaTerpilih = a;
                    break;
                }
            }
            
            // Panggil pop-up dialog rekam medis yang sudah kita taruh di helper kemarin
            showDetailAnamnesaDialog(nmMhs(Integer.parseInt(idMhsTarget)), anamnesaTerpilih);
        });

        // Tombol A — Assessment Plan (Tahap 2 & 3)
        JButton btnTerima = buildBtn("✔ Setujui & Pilih Alat Tes", SAGE, Color.WHITE);
        btnTerima.addActionListener(e -> {
            int row = tablePendingTes.getSelectedRow();
            if (row < 0) { showErr("Pilih baris pengajuan mahasiswa terlebih dahulu!"); return; }
            int modelRow = tablePendingTes.convertRowIndexToModel(row);
            
            String[] reqData = pendingTes.get(modelRow);
            if (!"Menunggu Approval".equals(reqData[7])) {
                showErr("Pengajuan ini sudah diproses ke tahap selanjutnya!");
                return;
            }

            JComboBox<String> cbAlat = new JComboBox<>(INSTRUMEN_TES);
            int result = JOptionPane.showConfirmDialog(this, cbAlat, 
                    "Assessment Plan - Pilih Alat Tes Psikologi", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                    
            if (result == JOptionPane.OK_OPTION) {
                reqData[4] = (String) cbAlat.getSelectedItem(); 
                reqData[7] = "Sedang Diproses"; 
                refreshAll();
                showInfo("Alat tes ditetapkan. Status diperbarui menjadi 'Sedang Diproses'.");
            }
        });

        // Tombol B — Feedback & Treatment Plan (Tahap 5 & 6)
        JButton btnInputSkor = buildBtn("✎ Input Skor & Rencana Intervensi", WARN, Color.WHITE);
        btnInputSkor.addActionListener(e -> {
            int row = tablePendingTes.getSelectedRow();
            if (row < 0) { showErr("Pilih baris pengajuan!"); return; }
            int modelRow = tablePendingTes.convertRowIndexToModel(row);
            String[] reqData = pendingTes.get(modelRow);
            
            if (!"Sedang Diproses".equals(reqData[7])) {
                showErr("Skor hanya bisa diinput jika mahasiswa sudah melewati psikotes (Status: Sedang Diproses)!");
                return;
            }
            
            JSpinner skorInput = new JSpinner(new SpinnerNumberModel(75, 0, 100, 1));
            styleSpinner(skorInput);
            JComboBox<String> cbIntervensi = new JComboBox<>(new String[]{
                "Psikoterapi / Konseling Lanjutan", 
                "Rujuk ke Psikiater (Butuh Farmakoterapi/Obat)"
            });
            
            JPanel panelDlg = new JPanel(new GridLayout(4, 1, 0, 5));
            panelDlg.add(new JLabel("Masukkan Skor Hasil Tes (0-100):")); 
            panelDlg.add(skorInput);
            panelDlg.add(new JLabel("Rencana Intervensi (Treatment Plan):")); 
            panelDlg.add(cbIntervensi);
            
            int result = JOptionPane.showConfirmDialog(this, panelDlg, 
                    "Tahap 5 & 6: Feedback Session & Treatment Plan", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                    
            if (result == JOptionPane.OK_OPTION) {
                reqData[5] = skorInput.getValue().toString(); 
                reqData[8] = (String) cbIntervensi.getSelectedItem(); 
                reqData[7] = "Selesai"; 
                
                int mhsId = Integer.parseInt(reqData[0]);
                TesMental tes = new TesMental("T" + String.format("%03d", idTesCounter++), new Date(), (int)skorInput.getValue(), mhsId);
                daftarTes.add(tes);
                
                refreshAll();
                showInfo("Diagnosis hasil pemeriksaan dan Treatment Plan berhasil disimpan!");
            }
        });

        // Tombol C — Tolak Permintaan
        JButton btnTolak = buildBtn("✕ Tolak Permintaan", DANGER, Color.WHITE);
        btnTolak.addActionListener(e -> {
            int row = tablePendingTes.getSelectedRow();
            if (row < 0) { showErr("Pilih permintaan yang ingin ditolak!"); return; }
            int modelRow = tablePendingTes.convertRowIndexToModel(row);
            pendingTes.get(modelRow)[7] = "Ditolak";
            refreshAll();
            showInfo("Permintaan tes mental ditolak.");
        });

        // SINKRONISASI BARU: Memasukkan semua tombol ke row agar tampil di UI
        btnRow.add(btnLihatAnamnesa); // Tombol baru masuk paling kiri
        btnRow.add(btnTerima);
        btnRow.add(btnInputSkor);
        btnRow.add(btnTolak);

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setOpaque(false);
        body.add(tableScroll(tablePendingTes, "Daftar Pengajuan Tes Mental"), BorderLayout.CENTER);
        body.add(btnRow, BorderLayout.SOUTH);

        panel.add(infoCard, BorderLayout.NORTH);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }
    // ══════════════════════════════════════════════════════════
    //  TAB — Sesi Konseling (PSIKOLOG)
    // ══════════════════════════════════════════════════════════
    private JPanel buildTabSesi() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG);

        JPanel approvalPanel = buildTabApprovalSesi();

        JPanel panel = new JPanel(new BorderLayout(16, 0));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(10, 20, 20, 20));

        JPanel kiri = new JPanel(new BorderLayout(0, 12));
        kiri.setOpaque(false);
        kiri.setPreferredSize(new Dimension(272, 0));

        JPanel cardRek = card();
        cardRek.setLayout(new BoxLayout(cardRek, BoxLayout.Y_AXIS));
        JLabel lblR = lbl("Catat Rekomendasi Sesi", FNT_LABEL, WARN);
        lblR.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblR.setBorder(new EmptyBorder(0, 0, 10, 0));

        cbSesiRek     = modernCombo();
        taRekomendasi = modernArea(3);
        JButton btnRek = buildBtn("✔ Simpan Rekomendasi", WARN, Color.WHITE);
        btnRek.addActionListener(e -> simpanRekomendasi());

        cardRek.add(lblR);
        cardRek.add(fieldGroupCombo("Pilih Sesi Aktif", cbSesiRek)); cardRek.add(Box.createVerticalStrut(8));
        cardRek.add(fieldGroupArea("Teks Rekomendasi", taRekomendasi)); cardRek.add(Box.createVerticalStrut(10));
        cardRek.add(fullW(btnRek));
        kiri.add(cardRek, BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout(0, 10));
        right.setOpaque(false);

        tfCariSesi = searchBar("Cari mahasiswa atau konselor...");
        right.add(tfCariSesi, BorderLayout.NORTH);

        modelSesi  = noEditModel("ID Sesi", "Mahasiswa", "Konselor", "Catatan", "Rekomendasi", "Status");
        JTable tbl = mkTable(modelSesi);
        tbl.getColumnModel().getColumn(5).setCellRenderer(statusRenderer());
        sorterSesi = new TableRowSorter<>(modelSesi);
        tbl.setRowSorter(sorterSesi);
        tfCariSesi.getDocument().addDocumentListener(docL(() -> {
            String t = tfCariSesi.getText();
            sorterSesi.setRowFilter(t.equals("Cari mahasiswa atau konselor...") || t.isEmpty()
                ? null : RowFilter.regexFilter("(?i)" + t, 1, 2));
        }));

        right.add(tableScroll(tbl, "Daftar Sesi Konseling (Disetujui)"), BorderLayout.CENTER);

        panel.add(kiri,  BorderLayout.WEST);
        panel.add(right, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, approvalPanel, panel);
        split.setDividerLocation(300);
        split.setResizeWeight(0.45);
        split.setDividerSize(6);
        split.setOpaque(false);
        split.setBorder(null);

        wrapper.add(split, BorderLayout.CENTER);
        return wrapper;
    }

    // ── Approval Sesi Konseling ────────────────────────────────
    private JPanel buildTabApprovalSesi() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(20, 20, 10, 20));

        JPanel infoCard = infoCardPanel("Pengajuan Sesi Konseling dari Mahasiswa",
            "Setujui atau tolak pengajuan sesi konseling dari mahasiswa.",
            SAGE_LT, SAGE_MID, SAGE);

        modelPendingSesi = noEditModel("ID Sesi", "Mahasiswa", "Keluhan / Catatan", "Status");
        tablePendingSesi = mkTable(modelPendingSesi);
        tablePendingSesi.getColumnModel().getColumn(3).setCellRenderer(statusRenderer());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setOpaque(false);
        JButton btnAcc  = buildBtn("✔ Setujui Sesi", new Color(0x1A6B35), Color.WHITE);
        JButton btnTolak = buildBtn("✕ Tolak Sesi",  DANGER,              Color.WHITE);
        btnAcc  .addActionListener(e -> approveSesi(true));
        btnTolak.addActionListener(e -> approveSesi(false));
        btnPanel.add(btnAcc); btnPanel.add(btnTolak);

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setOpaque(false);
        body.add(btnPanel, BorderLayout.NORTH);
        body.add(tableScroll(tablePendingSesi, "Pengajuan Sesi Konseling dari Mahasiswa"), BorderLayout.CENTER);

        panel.add(infoCard, BorderLayout.NORTH);
        panel.add(body,     BorderLayout.CENTER);
        return panel;
    }

    // ══════════════════════════════════════════════════════════
    //  TAB — Laporan (PSIKOLOG)
    // ══════════════════════════════════════════════════════════
    private JPanel buildTabLaporan() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel card = card();
        card.setLayout(new BoxLayout(card, BoxLayout.X_AXIS));

        cbMhsLaporan = modernCombo();
        cbMhsLaporan.setMaximumSize(new Dimension(220, 34));
        taRingkasan  = modernArea(2);
        taRingkasan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));

        JButton btnBuat = buildBtn("Generate Laporan →", PSIKOLOG_ACCENT, Color.WHITE);
        btnBuat.addActionListener(e -> generateLaporan());
        btnBuat.setMaximumSize(new Dimension(185, 34));

        card.add(fieldGroupComboH("Pilih Mahasiswa", cbMhsLaporan));
        card.add(Box.createHorizontalStrut(16));
        card.add(fieldGroupAreaH("Ringkasan Kondisi", taRingkasan));
        card.add(Box.createHorizontalStrut(16));
        card.add(alignBottom(btnBuat));

        taOutputLaporan = buildOutputArea();
        JScrollPane scrollOut = darkScroll(taOutputLaporan, "Output Laporan Mental");

        panel.add(card,      BorderLayout.NORTH);
        panel.add(scrollOut, BorderLayout.CENTER);
        return panel;
    }

    // ══════════════════════════════════════════════════════════
    //  TAB — ANAMNESA (MAHASISWA: wawancara klinis terstruktur)
    // ══════════════════════════════════════════════════════════
    /**
     * Anamnesa adalah wawancara klinis terstruktur yang harus diisi mahasiswa
     * SEBELUM dapat mengajukan tes mental. Terdiri dari 3 tahap:
     *   Tahap 1 — Keluhan Utama & Durasi
     *   Tahap 2 — Riwayat & Kebiasaan Sehari-hari
     *   Tahap 3 — Riwayat Mental, Obat, & Tujuan
     */
    private JPanel buildTabAnamnesa() {
        JPanel panel = new JPanel(new BorderLayout(16, 0));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // ── Sisi kiri: form scroll ─────────────────────────────
        JPanel formOuter = card();
        formOuter.setLayout(new BorderLayout());
        // FIX: Diperlebar menjadi 360 agar teks JComboBox tidak kepotong horizontal
        formOuter.setPreferredSize(new Dimension(560, 0)); 

        JPanel formInner = new JPanel();
        formInner.setLayout(new BoxLayout(formInner, BoxLayout.Y_AXIS));
        formInner.setBackground(SURFACE);
        formInner.setBorder(new EmptyBorder(18, 18, 18, 18));

        // Judul
        JLabel titleLbl = lbl("📋  Anamnesa Klinis", FNT_H2, MHS_ACCENT);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subLbl = lbl("Isi wawancara terstruktur ini sebelum mengajukan tes mental.", FNT_SMALL, TEXT_SEC);
        subLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        subLbl.setBorder(new EmptyBorder(4, 0, 16, 0));

        // ── TAHAP 1: Keluhan Utama ─────────────────────────────
        JLabel hdr1 = buildStepHeader("Tahap 1", "Keluhan Utama & Durasi", NAVY, NAVY_LT);
        hdr1.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblKeluhan = fieldLabel("Apa keluhan utama yang kamu rasakan saat ini?");
        JTextArea taKeluhan = modernArea(3);
        taKeluhan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JLabel lblDurasi = fieldLabel("Sudah berapa lama kamu merasakan keluhan ini?");
        JComboBox<String> cbDurasi = modernCombo();
        cbDurasi.addItem("< 1 minggu");
        cbDurasi.addItem("1–2 minggu");
        cbDurasi.addItem("3–4 minggu");
        cbDurasi.addItem("1–3 bulan");
        cbDurasi.addItem("> 3 bulan");
        cbDurasi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cbDurasi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSebelumnya = fieldLabel("Apakah kamu pernah mengalami hal serupa sebelumnya?");
        JComboBox<String> cbSebelumnya = modernCombo();
        cbSebelumnya.addItem("Tidak pernah");
        cbSebelumnya.addItem("Pernah, tapi sudah pulih");
        cbSebelumnya.addItem("Pernah dan masih berlangsung");
        cbSebelumnya.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cbSebelumnya.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ── TAHAP 2: Kebiasaan Sehari-hari ────────────────────
        JLabel hdr2 = buildStepHeader("Tahap 2", "Kondisi & Kebiasaan Sehari-hari", SAGE, SAGE_LT);
        hdr2.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTidur = fieldLabel("Bagaimana kualitas tidurmu belakangan ini?");
        JComboBox<String> cbTidur = modernCombo();
        cbTidur.addItem("Sangat baik (7–9 jam, nyenyak)");
        cbTidur.addItem("Cukup (6–7 jam)");
        cbTidur.addItem("Kurang (< 6 jam atau sering terjaga)");
        cbTidur.addItem("Sangat buruk (sulit tidur / insomnia)");
        cbTidur.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cbTidur.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblMakan = fieldLabel("Bagaimana pola makanmu belakangan ini?");
        JComboBox<String> cbMakan = modernCombo();
        cbMakan.addItem("Normal, teratur 3× sehari");
        cbMakan.addItem("Tidak teratur, kadang skip makan");
        cbMakan.addItem("Nafsu makan berkurang signifikan");
        cbMakan.addItem("Makan berlebihan / emotional eating");
        cbMakan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cbMakan.setAlignmentX(Component.LEFT_ALIGNMENT);

        // FIX BUGS TYPO: Nama variabel disesuaikan agar tidak konflik dengan data summary manual
        JLabel lblAktivitasMhs = fieldLabel("Seberapa aktif kamu dalam kegiatan sehari-hari (kuliah, hobi)?");
        JComboBox<String> cbAktivitasMhs = modernCombo();
        cbAktivitasMhs.addItem("Aktif seperti biasa");
        cbAktivitasMhs.addItem("Sedikit menurun");
        cbAktivitasMhs.addItem("Banyak aktivitas yang terbengkalai");
        cbAktivitasMhs.addItem("Hampir tidak bisa beraktivitas");
        cbAktivitasMhs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cbAktivitasMhs.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSosialMhs = fieldLabel("Bagaimana interaksi sosialmu dengan teman / keluarga?");
        JComboBox<String> cbSosialMhs = modernCombo();
        cbSosialMhs.addItem("Tetap baik dan aktif bersosialisasi");
        cbSosialMhs.addItem("Sedikit menarik diri dari pergaulan");
        cbSosialMhs.addItem("Banyak menghindari interaksi sosial");
        cbSosialMhs.addItem("Hampir tidak berinteraksi dengan siapapun");
        cbSosialMhs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cbSosialMhs.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ── TAHAP 3: Riwayat & Tujuan ─────────────────────────
        JLabel hdr3 = buildStepHeader("Tahap 3", "Riwayat Mental, Obat & Tujuan", ACCENT, ACCENT_LT);
        hdr3.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblKeluarga = fieldLabel("Apakah ada anggota keluarga dengan riwayat gangguan mental?");
        JComboBox<String> cbKeluarga = modernCombo();
        cbKeluarga.addItem("Tidak ada / tidak tahu");
        cbKeluarga.addItem("Ada, tapi tidak didiagnosa resmi");
        cbKeluarga.addItem("Ada, sudah didiagnosa secara klinis");
        cbKeluarga.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cbKeluarga.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblRiwayatMental = fieldLabel("Apakah kamu pernah didiagnosa atau diobati untuk kondisi mental sebelumnya?");
        JComboBox<String> cbRiwayatMental = modernCombo();
        cbRiwayatMental.addItem("Belum pernah");
        cbRiwayatMental.addItem("Pernah konseling, tidak ada diagnosa");
        cbRiwayatMental.addItem("Pernah didiagnosa, sudah selesai pengobatan");
        cbRiwayatMental.addItem("Sedang dalam pengobatan / konseling aktif");
        cbRiwayatMental.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cbRiwayatMental.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblObat = fieldLabel("Apakah kamu sedang mengonsumsi obat-obatan yang mungkin memengaruhi mood / tidur?");
        JComboBox<String> cbObat = modernCombo();
        cbObat.addItem("Tidak");
        cbObat.addItem("Ya — obat resep dokter");
        cbObat.addItem("Ya — suplemen / obat bebas");
        cbObat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cbObat.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTujuan = fieldLabel("Apa yang kamu harapkan dari proses ini? (boleh lebih dari satu kalimat)");
        JTextArea taTujuan = modernArea(3);
        taTujuan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        // ── Tombol Submit ──────────────────────────────────────
        JLabel errAnamnesa = lbl("", FNT_SMALL, DANGER);
        errAnamnesa.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnSubmitAnamnesa = buildBtn("✔  Selesaikan Anamnesa & Buka Tes Mental", MHS_ACCENT, Color.WHITE);
        btnSubmitAnamnesa.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSubmitAnamnesa.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnSubmitAnamnesa.addActionListener(e -> {
            String kel = taKeluhan.getText().trim();
            String tuj = taTujuan.getText().trim();
            if (kel.isEmpty()) { errAnamnesa.setText("⚠  Keluhan utama wajib diisi!"); return; }
            if (tuj.isEmpty()) { errAnamnesa.setText("⚠  Tujuan konseling wajib diisi!"); return; }
            errAnamnesa.setText("");

            String idA = "A" + String.format("%03d", idAnamnesaCounter++);
            String[] row = {
                String.valueOf(currentMhs.getIdMahasiswa()),   
                new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date()), 
                idA, kel, (String) cbDurasi.getSelectedItem(), (String) cbSebelumnya.getSelectedItem(),       
                (String) cbTidur.getSelectedItem(), (String) cbMakan.getSelectedItem(),            
                (String) cbAktivitasMhs.getSelectedItem(), (String) cbSosialMhs.getSelectedItem(),           
                (String) cbKeluarga.getSelectedItem(), (String) cbRiwayatMental.getSelectedItem(),    
                (String) cbObat.getSelectedItem(), tuj, "Selesai"                                      
            };
            daftarAnamnesa.add(row);
            anamnesa_selesai = true;

            taKeluhan.setText(""); taTujuan.setText("");
            cbDurasi.setSelectedIndex(0); cbSebelumnya.setSelectedIndex(0);
            cbTidur.setSelectedIndex(0); cbMakan.setSelectedIndex(0);
            cbAktivitasMhs.setSelectedIndex(0); cbSosialMhs.setSelectedIndex(0);
            cbKeluarga.setSelectedIndex(0); cbRiwayatMental.setSelectedIndex(0);
            cbObat.setSelectedIndex(0);

            refreshRiwayatAnamnesa();
            showInfo("Anamnesa " + idA + " berhasil disimpan!\n\nSekarang kamu dapat mengajukan tes mental melalui tab  ✎ Ajukan Tes Mental.");
        });

        // ── Susun form ─────────────────────────────────────────
        formInner.add(titleLbl);
        formInner.add(subLbl);

        formInner.add(hdr1); formInner.add(Box.createVerticalStrut(8));
        formInner.add(lblKeluhan); formInner.add(Box.createVerticalStrut(3));
        JScrollPane spKeluhan = new JScrollPane(taKeluhan);
        spKeluhan.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
        spKeluhan.setAlignmentX(Component.LEFT_ALIGNMENT);
        spKeluhan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 85));
        formInner.add(spKeluhan); formInner.add(Box.createVerticalStrut(10));

        addAnamnesaRow(formInner, lblDurasi, cbDurasi);
        addAnamnesaRow(formInner, lblSebelumnya, cbSebelumnya);

        formInner.add(Box.createVerticalStrut(14));
        formInner.add(hdr2); formInner.add(Box.createVerticalStrut(8));
        addAnamnesaRow(formInner, lblTidur, cbTidur);
        addAnamnesaRow(formInner, lblMakan, cbMakan);
        addAnamnesaRow(formInner, lblAktivitasMhs, cbAktivitasMhs);
        addAnamnesaRow(formInner, lblSosialMhs, cbSosialMhs);

        formInner.add(Box.createVerticalStrut(14));
        formInner.add(hdr3); formInner.add(Box.createVerticalStrut(8));
        addAnamnesaRow(formInner, lblKeluarga, cbKeluarga);
        addAnamnesaRow(formInner, lblRiwayatMental, cbRiwayatMental);
        addAnamnesaRow(formInner, lblObat, cbObat);

        formInner.add(Box.createVerticalStrut(10));
        formInner.add(lblTujuan); formInner.add(Box.createVerticalStrut(3));
        JScrollPane spTujuan = new JScrollPane(taTujuan);
        spTujuan.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
        spTujuan.setAlignmentX(Component.LEFT_ALIGNMENT);
        spTujuan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 85));
        formInner.add(spTujuan); formInner.add(Box.createVerticalStrut(14));

        formInner.add(errAnamnesa); formInner.add(Box.createVerticalStrut(6));
        formInner.add(btnSubmitAnamnesa);
        formInner.add(Box.createVerticalGlue());

        // FIX JScrollpane: BorderLayout dikunci CENTER agar menghitung komponen vertikal secara dinamis
        JScrollPane scrollForm = new JScrollPane(formInner);
        scrollForm.setBorder(null);
        scrollForm.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollForm.getVerticalScrollBar().setUnitIncrement(16); // Scroll disetel 16 agar cepat & mulus
        scrollForm.getViewport().setBackground(SURFACE);
        formOuter.add(scrollForm, BorderLayout.CENTER);

        // ── Sisi kanan: riwayat anamnesa ───────────────────────
        JPanel right = new JPanel(new BorderLayout(0, 10));
        right.setOpaque(false);
        right.add(buildMhsInfoCard("Riwayat Anamnesa",
            "Anamnesa adalah langkah pertama sebelum tes mental. Setiap entri berisi wawancara klinis lengkap.",
            NAVY_LT, NAVY_MID, NAVY), BorderLayout.NORTH);
        right.add(buildRiwayatAnamnesaPanel(), BorderLayout.CENTER);

        panel.add(formOuter, BorderLayout.WEST);
        panel.add(right,     BorderLayout.CENTER);
        return panel;
    }
    
    // Riwayat anamnesa (panel kanan)
    private JPanel riwayatAnamnesaPanel;

    private JPanel buildRiwayatAnamnesaPanel() {
        riwayatAnamnesaPanel = new JPanel();
        riwayatAnamnesaPanel.setLayout(new BoxLayout(riwayatAnamnesaPanel, BoxLayout.Y_AXIS));
        riwayatAnamnesaPanel.setBackground(BG);
        riwayatAnamnesaPanel.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane sp = new JScrollPane(riwayatAnamnesaPanel);
        sp.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true),
            " Riwayat Anamnesa Saya ", TitledBorder.LEFT, TitledBorder.TOP, FNT_SMALL, TEXT_SEC));
        sp.getViewport().setBackground(BG);
        sp.getVerticalScrollBar().setUnitIncrement(16);

        renderRiwayatAnamnesa();

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(sp, BorderLayout.CENTER);
        return wrapper;
    }

    private void renderRiwayatAnamnesa() {
        if (riwayatAnamnesaPanel == null || currentMhs == null) return;
        riwayatAnamnesaPanel.removeAll();

        int myId = currentMhs.getIdMahasiswa();
        List<String[]> mine = new ArrayList<>();
        for (String[] a : daftarAnamnesa)
            if (a[0].equals(String.valueOf(myId))) mine.add(a);

        if (mine.isEmpty()) {
            JPanel empty = new JPanel();
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            empty.setBackground(BG);
            empty.setBorder(new EmptyBorder(32, 0, 0, 0));
            JLabel ic = new JLabel("📋"); ic.setFont(new Font("Segoe UI", Font.PLAIN, 36));
            ic.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel m1 = lbl("Belum ada anamnesa", FNT_H2, TEXT_SEC);
            m1.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel m2 = lbl("Isi formulir di sebelah kiri untuk memulai.", FNT_SMALL, TEXT_HINT);
            m2.setAlignmentX(Component.CENTER_ALIGNMENT);
            empty.add(ic); empty.add(Box.createVerticalStrut(10)); empty.add(m1);
            empty.add(Box.createVerticalStrut(4)); empty.add(m2);
            riwayatAnamnesaPanel.add(empty);
        } else {
            for (String[] a : mine) {
                riwayatAnamnesaPanel.add(buildAnamnesaCard(a));
                riwayatAnamnesaPanel.add(Box.createVerticalStrut(10));
            }
        }
        riwayatAnamnesaPanel.revalidate();
        riwayatAnamnesaPanel.repaint();
    }

    private JPanel buildAnamnesaCard(String[] a) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(SURFACE);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true),
            new EmptyBorder(14, 16, 14, 16)));

        // Header
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        headerRow.add(lbl("📋  " + a[2], FNT_LABEL, NAVY), BorderLayout.WEST);
        headerRow.add(lbl(a[1], FNT_SMALL, TEXT_HINT), BorderLayout.EAST);
        headerRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_CLR);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Keluhan
        JLabel kLbl = lbl("Keluhan Utama", FNT_SMALL, TEXT_SEC);
        kLbl.setBorder(new EmptyBorder(8, 0, 2, 0));
        kLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextArea kArea = new JTextArea(a[3]);
        kArea.setFont(FNT_BODY); kArea.setForeground(TEXT_PRI);
        kArea.setBackground(SURFACE2); kArea.setEditable(false);
        kArea.setLineWrap(true); kArea.setWrapStyleWord(true);
        kArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true), new EmptyBorder(6, 8, 6, 8)));
        kArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        kArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        // Grid ringkasan
        JPanel grid = new JPanel(new GridLayout(0, 2, 8, 4));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.setBorder(new EmptyBorder(8, 0, 0, 0));
        addAnamnesaChip(grid, "Durasi",    a[4]);
        addAnamnesaChip(grid, "Sebelumnya",a[5]);
        addAnamnesaChip(grid, "Tidur",     a[6]);
        addAnamnesaChip(grid, "Makan",     a[7]);
        addAnamnesaChip(grid, "Aktivitas", a[8]);
        addAnamnesaChip(grid, "Sosial",    a[9]);

        card.add(headerRow);
        card.add(Box.createVerticalStrut(6));
        card.add(sep);
        card.add(kLbl);
        card.add(kArea);
        card.add(grid);
        return card;
    }

    private void addAnamnesaChip(JPanel parent, String label, String value) {
        JPanel chip = new JPanel(new BorderLayout(4, 0));
        chip.setBackground(NAVY_LT);
        chip.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(NAVY_MID, 1, true),
            new EmptyBorder(3, 6, 3, 6)));
        JLabel lKey = lbl(label + ":", new Font("Segoe UI", Font.BOLD, 9), NAVY);
        JLabel lVal = lbl(value,       new Font("Segoe UI", Font.PLAIN, 9), TEXT_PRI);
        lVal.setToolTipText(value);
        chip.add(lKey, BorderLayout.WEST);
        chip.add(lVal, BorderLayout.CENTER);
        parent.add(chip);
    }

    private void refreshRiwayatAnamnesa() {
        renderRiwayatAnamnesa();
    }

    private void addAnamnesaRow(JPanel parent, JLabel lbl, JComponent comp) {
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(lbl);
        parent.add(Box.createVerticalStrut(3));
        parent.add(comp);
        parent.add(Box.createVerticalStrut(10));
    }

    private JLabel buildStepHeader(String step, String title, Color fg, Color bg) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setOpaque(true); p.setBackground(bg);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(fg, 1, true),
            new EmptyBorder(4, 10, 4, 10)));

        JLabel stepLbl = lbl(step, new Font("Segoe UI", Font.BOLD, 10), fg);
        stepLbl.setOpaque(true); stepLbl.setBackground(fg);
        stepLbl.setForeground(Color.WHITE);
        stepLbl.setBorder(new EmptyBorder(1, 5, 1, 5));

        JLabel titleLbl = lbl(title, new Font("Segoe UI", Font.BOLD, 11), fg);

        p.add(stepLbl); p.add(titleLbl);

        // Wrap in JLabel-shaped panel aligned left
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        wrap.setBorder(new EmptyBorder(8, 0, 6, 0));
        wrap.add(p, BorderLayout.WEST);

        // Return as JLabel (cheat: return wrapper JLabel wrapping the panel via custom painting)
        // Actually return a JLabel with HTML for simplicity
        JLabel headerLbl = new JLabel(
            "<html><table style='background:" + toHexStr(bg) + ";border:1px solid " + toHexStr(fg)
            + ";padding:4px 10px;border-radius:4px;'><tr>"
            + "<td style='background:" + toHexStr(fg) + ";color:white;font-weight:bold;font-size:9pt;padding:1px 5px;'>" + step + "</td>"
            + "<td style='color:" + toHexStr(fg) + ";font-weight:bold;font-size:10pt;padding-left:8px;'>" + title + "</td>"
            + "</tr></table></html>");
        headerLbl.setBorder(new EmptyBorder(8, 0, 6, 0));
        return headerLbl;
    }

    private String toHexStr(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }

    // ══════════════════════════════════════════════════════════
    //  TAB — Tes Mental (MAHASISWA: ajukan permintaan)
    // ══════════════════════════════════════════════════════════
    private JPanel buildTabTes_Mahasiswa() {
        JPanel panel = new JPanel(new BorderLayout(16, 0));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // ── BARU: Form Intake & Anamnesa Terstruktur (Urutan No. 2) ──
        JPanel card = card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(290, 0));

        JLabel lbl = lbl("Form Intake & Anamnesa", FNT_LABEL, MHS_ACCENT);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(0, 0, 8, 0));

        JLabel subLbl = lbl("Lengkapi data klinis awal untuk menentukan Assessment Plan.", FNT_SMALL, TEXT_SEC);
        subLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        subLbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        subLbl.setBorder(new EmptyBorder(0, 0, 10, 0));

        taKeluhanTes = modernArea(3);
        
        JComboBox<String> cbDurasi = modernCombo();
        cbDurasi.addItem("< 1 Minggu"); 
        cbDurasi.addItem("1-4 Minggu"); 
        cbDurasi.addItem("> 1 Bulan");

        JComboBox<String> cbRiwayat = modernCombo();
        cbRiwayat.addItem("Tidak Pernah"); 
        cbRiwayat.addItem("Pernah Konseling Sebelumnya");

        JButton btnAjukan = buildBtn("→ Kirim Form Klinis", MHS_ACCENT, Color.WHITE);
        btnAjukan.addActionListener(e -> {
            String keluhan = taKeluhanTes.getText().trim();
            if (keluhan.isEmpty()) { showErr("Keluhan utama wajib diisi!"); return; }
            
            String reqId = "R" + String.format("%03d", idReqCounter++);
            
            // Format data klinis terstruktur masuk ke pendingTes
            pendingTes.add(new String[]{
                String.valueOf(currentMhs.getIdMahasiswa()), 
                keluhan, 
                (String)cbDurasi.getSelectedItem(), 
                (String)cbRiwayat.getSelectedItem(),
                "-", // Alat tes (belum ditentukan)
                "-", // Skor (belum ditentukan)
                reqId, 
                "Menunggu Approval", // Status awal klinis
                "-"  // Treatment plan (belum ditentukan)
            });
            
            taKeluhanTes.setText("");
            refreshAll();
            showInfo("Form Intake terkirim! Menunggu Psikolog menentukan Alat Tes (Assessment Plan).");
        });

        JPanel legend = buildLegend();
        legend.setAlignmentX(Component.LEFT_ALIGNMENT);
        legend.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        card.add(lbl); card.add(subLbl);
        card.add(fieldGroupArea("Keluhan Utama Saat Ini", taKeluhanTes)); card.add(Box.createVerticalStrut(10));
        card.add(fieldGroupCombo("Durasi Gejala", cbDurasi)); card.add(Box.createVerticalStrut(10));
        card.add(fieldGroupCombo("Riwayat Konseling", cbRiwayat)); card.add(Box.createVerticalStrut(14));
        card.add(fullW(btnAjukan)); card.add(Box.createVerticalStrut(16));
        card.add(separator()); card.add(Box.createVerticalStrut(12));
        card.add(lbl("Skala Kondisi Mental:", FNT_SMALL, TEXT_SEC)); card.add(Box.createVerticalStrut(6));
        card.add(legend); card.add(Box.createVerticalGlue());

        // ── Tabel status permintaan & hasil tes (Bawaan Asli Kamu) ──
        JPanel right = new JPanel(new BorderLayout(0, 12));
        right.setOpaque(false);

        JPanel infoCard = buildMhsInfoCard("Status Permintaan Tes Mental",
            "Anamnesa wajib diisi dahulu (tab 📋 Anamnesa). Setelah itu, psikolog akan memproses permintaan dan memasukkan skor hasil tes.",
            new Color(0xFDF8F5), BORDER_CLR, MHS_ACCENT);

        modelReqTes = noEditModel("ID Req", "Tanggal", "Keluhan", "Status");
        JTable tblReq = mkTable(modelReqTes);
        tblReq.getColumnModel().getColumn(3).setCellRenderer(statusRenderer());

        modelMyTes = noEditModel("ID Tes", "Tanggal", "Skor", "Kategori", "Perlu Konseling?");
        JTable tblTes = mkTable(modelMyTes);
        tblTes.getColumnModel().getColumn(3).setCellRenderer(kategoriRenderer());
        tblTes.getColumnModel().getColumn(4).setCellRenderer(perluRenderer());

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            tableScroll(tblReq, "Status Permintaan Tes Saya"),
            tableScroll(tblTes, "Riwayat Hasil Tes Mental Saya"));
        split.setDividerLocation(160);
        split.setOpaque(false);
        split.setBorder(null);

        right.add(infoCard, BorderLayout.NORTH);
        right.add(split,    BorderLayout.CENTER);

        panel.add(card,  BorderLayout.WEST);
        panel.add(right, BorderLayout.CENTER);
        return panel;
    }

    // ══════════════════════════════════════════════════════════
    //  TAB — Ajukan Sesi Konseling (MAHASISWA)
    // ══════════════════════════════════════════════════════════
    private JPanel buildTabAjukanKonseling() {
        JPanel panel = new JPanel(new BorderLayout(16, 0));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel card = card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(272, 0));

        JLabel lbl = lbl("Ajukan Sesi Konseling", FNT_LABEL, MHS_ACCENT);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(0, 0, 8, 0));

        JLabel subLbl = lbl("Pilih psikolog dan ceritakan keluhanmu.", FNT_SMALL, TEXT_SEC);
        subLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        subLbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        subLbl.setBorder(new EmptyBorder(0, 0, 10, 0));

        cbAjukanKonselor = modernCombo();
        taAjukanCatatan  = modernArea(5);

        JButton btnAjukan = buildBtn("→ Ajukan Konseling", MHS_ACCENT, Color.WHITE);
        btnAjukan.addActionListener(e -> ajukanSesiKonseling());

        card.add(lbl); card.add(subLbl);
        card.add(fieldGroupCombo("Pilih Psikolog / Konselor", cbAjukanKonselor)); card.add(Box.createVerticalStrut(10));
        card.add(fieldGroupArea("Keluhan / Catatan Sesi", taAjukanCatatan)); card.add(Box.createVerticalStrut(14));
        card.add(fullW(btnAjukan)); card.add(Box.createVerticalGlue());

        modelAjukanSesi = noEditModel("ID Sesi", "Psikolog", "Catatan", "Status");
        JTable tbl = mkTable(modelAjukanSesi);
        tbl.getColumnModel().getColumn(3).setCellRenderer(statusRenderer());

        JPanel right = new JPanel(new BorderLayout(0, 10));
        right.setOpaque(false);
        right.add(buildMhsInfoCard("Status Pengajuan Konseling",
            "Psikolog akan mereview dan menyetujui pengajuan konseling Anda.",
            SAGE_LT, SAGE_MID, SAGE), BorderLayout.NORTH);
        right.add(tableScroll(tbl, "Riwayat Pengajuan Konseling Saya"), BorderLayout.CENTER);

        panel.add(card,  BorderLayout.WEST);
        panel.add(right, BorderLayout.CENTER);
        return panel;
    }

    // ══════════════════════════════════════════════════════════
    //  TAB — Riwayat Konseling (MAHASISWA)
    // ══════════════════════════════════════════════════════════
    private JPanel buildTabSesi_Mahasiswa() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel infoCard = buildMhsInfoCard("Riwayat Sesi Konseling",
            "Berikut riwayat sesi konseling yang telah disetujui dan rekomendasi psikolog.",
            SAGE_LT, SAGE_MID, SAGE);

        modelMySesi = noEditModel("ID Sesi", "Psikolog / Konselor", "Tanggal", "Catatan", "Rekomendasi");
        JTable tbl = mkTable(modelMySesi);

        panel.add(infoCard, BorderLayout.NORTH);
        panel.add(tableScroll(tbl, "Riwayat Sesi Konseling Saya (Disetujui)"), BorderLayout.CENTER);
        return panel;
    }

    // ══════════════════════════════════════════════════════════
    //  TAB — Laporan Pribadi (MAHASISWA)
    // ══════════════════════════════════════════════════════════
    // Panel konten laporan mahasiswa (di-refresh dinamis)
    private JPanel laporanContentPanel;

    private JPanel buildTabLaporan_Mahasiswa() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel infoCard = buildMhsInfoCard("Laporan Kesehatan Mental Saya",
            "Laporan resmi yang dibuat oleh psikolog berdasarkan data tes dan konseling.",
            WARN_LT, new Color(0xF4D03F), WARN);

        // Panel konten yang bisa di-refresh
        laporanContentPanel = new JPanel();
        laporanContentPanel.setLayout(new BoxLayout(laporanContentPanel, BoxLayout.Y_AXIS));
        laporanContentPanel.setBackground(BG);

        JScrollPane scrollOut = new JScrollPane(laporanContentPanel);
        scrollOut.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true),
            " Laporan Mental Saya ", TitledBorder.LEFT, TitledBorder.TOP, FNT_SMALL, TEXT_SEC));
        scrollOut.getViewport().setBackground(BG);
        scrollOut.getVerticalScrollBar().setUnitIncrement(16);

        // Render laporan awal
        renderLaporanMahasiswa();

        panel.add(infoCard,  BorderLayout.NORTH);
        panel.add(scrollOut, BorderLayout.CENTER);
        return panel;
    }

    private void renderLaporanMahasiswa() {
        if (laporanContentPanel == null || currentMhs == null) return;
        laporanContentPanel.removeAll();
        laporanContentPanel.setBorder(new EmptyBorder(12, 12, 12, 12));

        int myId = currentMhs.getIdMahasiswa();
        List<LaporanMental> myLap = new ArrayList<>();
        for (LaporanMental l : daftarLaporan)
            if (l.getIdMahasiswa() == myId) myLap.add(l);

        if (myLap.isEmpty()) {
            // Tampilan kosong yang lebih informatif
            JPanel emptyPanel = new JPanel();
            emptyPanel.setLayout(new BoxLayout(emptyPanel, BoxLayout.Y_AXIS));
            emptyPanel.setBackground(BG);
            emptyPanel.setBorder(new EmptyBorder(40, 0, 0, 0));

            JLabel icon = new JLabel("📋");
            icon.setFont(new Font("Segoe UI", Font.PLAIN, 40));
            icon.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel msg1 = lbl("Belum ada laporan untukmu", FNT_H2, TEXT_SEC);
            msg1.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel msg2 = lbl("Psikolog akan membuatkan laporan setelah sesi konseling selesai.", FNT_BODY, TEXT_HINT);
            msg2.setAlignmentX(Component.CENTER_ALIGNMENT);

            emptyPanel.add(icon);
            emptyPanel.add(Box.createVerticalStrut(12));
            emptyPanel.add(msg1);
            emptyPanel.add(Box.createVerticalStrut(8));
            emptyPanel.add(msg2);

            laporanContentPanel.add(emptyPanel);
        } else {
            for (LaporanMental l : myLap) {
                laporanContentPanel.add(buildLaporanCard(l));
                laporanContentPanel.add(Box.createVerticalStrut(12));
            }
        }

        laporanContentPanel.revalidate();
        laporanContentPanel.repaint();
    }

    private JPanel buildLaporanCard(LaporanMental l) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(SURFACE);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true),
            new EmptyBorder(16, 20, 16, 20)));

        // Header baris: ID laporan + tanggal
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);

        JLabel idLbl = lbl("📄  " + l.getIdLaporan(), FNT_LABEL, ACCENT);
        idLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        String tglStr = l.getPeriodeMulai() != null
            ? new java.text.SimpleDateFormat("dd MMM yyyy").format(l.getPeriodeMulai()) : "-";
        JLabel tglLbl = lbl(tglStr, FNT_SMALL, TEXT_HINT);

        headerRow.add(idLbl, BorderLayout.WEST);
        headerRow.add(tglLbl, BorderLayout.EAST);
        headerRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        // Divider
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_CLR);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Ringkasan kondisi
        JLabel ringkasanTitle = lbl("Ringkasan Kondisi", FNT_SMALL, TEXT_SEC);
        ringkasanTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        ringkasanTitle.setBorder(new EmptyBorder(10, 0, 4, 0));

        JTextArea ringkasanArea = new JTextArea(l.getRingkasanKondisi());
        ringkasanArea.setFont(FNT_BODY);
        ringkasanArea.setForeground(TEXT_PRI);
        ringkasanArea.setBackground(SURFACE2);
        ringkasanArea.setLineWrap(true);
        ringkasanArea.setWrapStyleWord(true);
        ringkasanArea.setEditable(false);
        ringkasanArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true),
            new EmptyBorder(10, 12, 10, 12)));
        ringkasanArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        ringkasanArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        // Info riwayat tes untuk mahasiswa ini
        long tesCnt = daftarTes.stream().filter(t -> t.getIdMahasiswa() == l.getIdMahasiswa()).count();
        long sesiCnt = daftarSesi.stream().filter(s -> s.getIdMahasiswa() == l.getIdMahasiswa()).count();

        JPanel statsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        statsRow.setOpaque(false);
        statsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsRow.add(buildStatChip("Tes Mental", String.valueOf(tesCnt), NAVY_LT, NAVY));
        statsRow.add(buildStatChip("Sesi Konseling", String.valueOf(sesiCnt), SAGE_LT, SAGE));

        card.add(headerRow);
        card.add(Box.createVerticalStrut(8));
        card.add(sep);
        card.add(ringkasanTitle);
        card.add(ringkasanArea);
        card.add(Box.createVerticalStrut(10));
        card.add(statsRow);

        return card;
    }

    private JPanel buildStatChip(String label, String value, Color bg, Color fg) {
        JPanel chip = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        chip.setBackground(bg);
        chip.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(fg, 1, true),
            new EmptyBorder(2, 8, 2, 8)));
        JLabel valLbl = lbl(value, new Font("Segoe UI", Font.BOLD, 12), fg);
        JLabel nameLbl = lbl(label, FNT_SMALL, fg);
        chip.add(valLbl);
        chip.add(nameLbl);
        return chip;
    }

    // ══════════════════════════════════════════════════════════
    //  TAB — Approval Pendaftaran Psikolog (ADMIN)
    // ══════════════════════════════════════════════════════════
    private JPanel buildTabApprovalPsikolog() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel infoCard = infoCardPanel("Approval Pendaftaran Psikolog",
            "Setujui atau tolak akun psikolog baru yang mendaftar melalui halaman login.",
            PLUM_LT, new Color(0xC4A0E8), PLUM);

        modelPendingPsikolog = noEditModel("Nama", "Spesialisasi", "Kontak", "Username", "Sertifikat", "Status");
        tablePendingPsikolog = mkTable(modelPendingPsikolog);
        tablePendingPsikolog.getColumnModel().getColumn(5).setCellRenderer(statusRenderer());
        // Renderer khusus kolom sertifikat (link berwarna biru)
        tablePendingPsikolog.getColumnModel().getColumn(4).setCellRenderer((tbl, val, sel, foc, row, col) -> {
            String v = val == null ? "" : val.toString();
            JLabel l = new JLabel(v.isEmpty() ? "-" : "🔗 " + trunc(v, 36));
            l.setFont(FNT_SMALL);
            l.setForeground(sel ? TEXT_PRI : NAVY);
            l.setOpaque(true);
            l.setBackground(sel ? ACCENT_MID : (row % 2 == 0 ? SURFACE : SURFACE2));
            l.setBorder(new EmptyBorder(0, 8, 0, 8));
            return l;
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setOpaque(false);
        JButton btnApprove = buildBtn("✔ Approve Psikolog", new Color(0x1A6B35), Color.WHITE);
        JButton btnReject  = buildBtn("✕ Tolak",            DANGER,              Color.WHITE);
        JButton btnLihatSert = buildBtn("🔗 Lihat Sertifikat", NAVY, Color.WHITE);

        btnApprove.addActionListener(e -> {
            int row = tablePendingPsikolog.getSelectedRow();
            if (row < 0) { showErr("Pilih akun yang ingin di-approve!"); return; }
            int modelRow = tablePendingPsikolog.convertRowIndexToModel(row);
            String[] data = pendingPsikolog.get(modelRow);

            // Simpan konselor ke DB — pakai ID generated dari MySQL
            int newKonselorId = db.insertKonselor(data[0], data[1], data[2]);
            if (newKonselorId == -1) { showErr("Gagal menyimpan konselor ke database!"); return; }

            // Tambah ke daftar konselor aktif dengan ID dari DB
            daftarKonselor.add(new Konselor(newKonselorId, data[0], data[1], data[2]));
            // Simpan kredensial agar bisa login
            approvedPsikologCredentials.add(new String[]{data[3], data[4], data[0]});
            // Simpan sertifikat (indeks 5)
            if (data.length > 5 && !data[5].isEmpty()) {
                sertifikatPsikolog.put(data[3], data[5]);
            }
            pendingPsikolog.remove(modelRow);
            refreshAdminTable();
            showInfo("Psikolog \"" + data[0] + "\" berhasil di-approve!\n\nAkun dapat login dengan:\n  Username : " + data[3] + "\n  Password : " + data[4]);
        });

        btnReject.addActionListener(e -> {
            int row = tablePendingPsikolog.getSelectedRow();
            if (row < 0) { showErr("Pilih akun yang ingin ditolak!"); return; }
            int modelRow = tablePendingPsikolog.convertRowIndexToModel(row);
            String nama = pendingPsikolog.get(modelRow)[0];
            pendingPsikolog.remove(modelRow);
            refreshAdminTable();
            showInfo("Pendaftaran psikolog \"" + nama + "\" ditolak.");
        });

        btnLihatSert.addActionListener(e -> {
            int row = tablePendingPsikolog.getSelectedRow();
            if (row < 0) { showErr("Pilih psikolog untuk melihat sertifikatnya!"); return; }
            int modelRow = tablePendingPsikolog.convertRowIndexToModel(row);
            String link = pendingPsikolog.get(modelRow).length > 5 ? pendingPsikolog.get(modelRow)[5] : "";
            showSertifikatDialog(pendingPsikolog.get(modelRow)[0], link);
        });

        btnPanel.add(btnApprove); btnPanel.add(btnReject); btnPanel.add(btnLihatSert);

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);
        body.add(btnPanel, BorderLayout.NORTH);
        body.add(tableScroll(tablePendingPsikolog, "Daftar Pendaftaran Psikolog — Menunggu Approval Admin"), BorderLayout.CENTER);

        panel.add(infoCard, BorderLayout.NORTH);
        panel.add(body,     BorderLayout.CENTER);
        return panel;
    }

    // ══════════════════════════════════════════════════════════
    //  TAB — Sertifikat Psikolog (SEMUA ROLE)
    // ══════════════════════════════════════════════════════════
    private JPanel buildTabSertifikat() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel infoCard = infoCardPanel("Sertifikat Psikolog Terdaftar",
            "Daftar psikolog yang telah terverifikasi beserta link sertifikat resmi mereka.",
            PLUM_LT, new Color(0xC4A0E8), PLUM);

        DefaultTableModel modelSert = noEditModel("Nama Psikolog", "Spesialisasi", "Kontak", "Sertifikat");
        this.modelSertifikat = modelSert;
        JTable tableSert = mkTable(modelSert);

        // Renderer kolom sertifikat — tampil sebagai link biru
        tableSert.getColumnModel().getColumn(3).setCellRenderer((tbl, val, sel, foc, row, col) -> {
            String v = val == null ? "" : val.toString();
            JLabel l = new JLabel(v.isEmpty() ? "—  (tidak tersedia)" : "🔗  " + trunc(v, 55));
            l.setFont(FNT_SMALL);
            l.setForeground(sel ? TEXT_PRI : (v.isEmpty() ? TEXT_HINT : NAVY));
            l.setOpaque(true);
            l.setBackground(sel ? ACCENT_MID : (row % 2 == 0 ? SURFACE : SURFACE2));
            l.setBorder(new EmptyBorder(0, 10, 0, 10));
            l.setCursor(Cursor.getPredefinedCursor(v.isEmpty() ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
            return l;
        });

        // Isi tabel dari daftar konselor yang sudah approved
        for (Konselor k : daftarKonselor) {
            String uname = approvedPsikologCredentials.stream()
                .filter(pk -> pk[2].equals(k.getNama()))
                .map(pk -> pk[0])
                .findFirst().orElse("");
            String link = sertifikatPsikolog.getOrDefault(uname, "");
            modelSert.addRow(new Object[]{k.getNama(), k.getSpesialisasi(), k.getKontak(), link});
        }

        // Double-click baris atau tombol untuk buka link
        JButton btnBuka = buildBtn("🔗 Buka Sertifikat", NAVY, Color.WHITE);
        btnBuka.addActionListener(e -> {
            int row = tableSert.getSelectedRow();
            if (row < 0) { showErr("Pilih psikolog untuk melihat sertifikatnya!"); return; }
            String link = (String) modelSert.getValueAt(tableSert.convertRowIndexToModel(row), 3);
            String nama = (String) modelSert.getValueAt(tableSert.convertRowIndexToModel(row), 0);
            showSertifikatDialog(nama, link);
        });

        tableSert.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = tableSert.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        String link = (String) modelSert.getValueAt(tableSert.convertRowIndexToModel(row), 3);
                        String nama = (String) modelSert.getValueAt(tableSert.convertRowIndexToModel(row), 0);
                        showSertifikatDialog(nama, link);
                    }
                }
            }
        });

        // Jika tabel kosong (psikolog seed belum punya sertifikat), tambah info
        JLabel hintLbl = lbl("Klik dua kali pada baris atau tombol di bawah untuk membuka link sertifikat.",
            new Font("Segoe UI", Font.ITALIC, 10), TEXT_HINT);

        JPanel bottom = new JPanel(new BorderLayout(10, 0));
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(8, 0, 0, 0));
        bottom.add(hintLbl,  BorderLayout.WEST);
        bottom.add(btnBuka,  BorderLayout.EAST);

        panel.add(infoCard, BorderLayout.NORTH);
        panel.add(tableScroll(tableSert, "Sertifikat Psikolog Terverifikasi"), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    /** Dialog menampilkan link sertifikat — bisa di-copy atau dibuka di browser */
    private void showSertifikatDialog(String namaPsikolog, String link) {
        JDialog dlg = new JDialog(this, "Sertifikat — " + namaPsikolog, true);
        dlg.setSize(500, 260);
        dlg.setLocationRelativeTo(this);
        dlg.setResizable(true);

        JPanel root = new JPanel();
        root.setBackground(SURFACE);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = lbl("Sertifikat Psikolog", FNT_H2, PLUM);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = lbl("Psikolog: " + namaPsikolog, FNT_BODY, TEXT_SEC);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        root.add(title);
        root.add(Box.createVerticalStrut(4));
        root.add(sub);
        root.add(Box.createVerticalStrut(18));

        if (link == null || link.isEmpty()) {
            JLabel noLink = lbl("⚠  Sertifikat belum tersedia untuk psikolog ini.", FNT_BODY, WARN);
            noLink.setAlignmentX(Component.LEFT_ALIGNMENT);
            root.add(noLink);
        } else {
            JLabel lblLink = lbl("Link Sertifikat:", FNT_SMALL, TEXT_SEC);
            lblLink.setAlignmentX(Component.LEFT_ALIGNMENT);

            JTextField tfLink = new JTextField(link);
            tfLink.setFont(FNT_BODY);
            tfLink.setEditable(false);
            tfLink.setForeground(NAVY);
            tfLink.setBackground(NAVY_LT);
            tfLink.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NAVY_MID, 1, true),
                new EmptyBorder(8, 10, 8, 10)));
            tfLink.setAlignmentX(Component.LEFT_ALIGNMENT);
            tfLink.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            btnRow.setOpaque(false);
            btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

            JButton btnCopy = buildBtn("📋 Salin Link", NAVY, Color.WHITE);
            btnCopy.addActionListener(e2 -> {
                tfLink.selectAll();
                java.awt.datatransfer.StringSelection sel =
                    new java.awt.datatransfer.StringSelection(link);
                java.awt.Toolkit.getDefaultToolkit().getSystemClipboard().setContents(sel, sel);
                btnCopy.setText("✔ Tersalin!");
                javax.swing.Timer t = new javax.swing.Timer(1800, ev -> btnCopy.setText("📋 Salin Link"));
                t.setRepeats(false); t.start();
            });

            JButton btnBuka = buildBtn("↗ Buka di Browser", SAGE, Color.WHITE);
            btnBuka.addActionListener(e2 -> {
                try {
                    java.awt.Desktop.getDesktop().browse(new java.net.URI(link));
                } catch (Exception ex) {
                    showErr("Tidak dapat membuka browser.\nSalin link secara manual:\n" + link);
                }
            });

            btnRow.add(btnCopy);
            btnRow.add(btnBuka);

            root.add(lblLink);
            root.add(Box.createVerticalStrut(6));
            root.add(tfLink);
            root.add(Box.createVerticalStrut(12));
            root.add(btnRow);
        }

        root.add(Box.createVerticalStrut(16));
        JButton btnTutup = buildBtn("Tutup", SURFACE, TEXT_SEC);
        btnTutup.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnTutup.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true), new EmptyBorder(7, 20, 7, 20)));
        btnTutup.addActionListener(e -> dlg.dispose());
        root.add(btnTutup);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    private void refreshAdminTable() {
        if (modelPendingPsikolog == null) return;
        modelPendingPsikolog.setRowCount(0);
        for (String[] d : pendingPsikolog) {
            String sert = d.length > 5 ? d[5] : "";
            modelPendingPsikolog.addRow(new Object[]{d[0], d[1], d[2], d[3], sert, "Menunggu Approval"});
        }
        refreshSertifikatTable();
    }

    private void refreshSertifikatTable() {
        if (modelSertifikat == null) return;
        modelSertifikat.setRowCount(0);
        for (Konselor k : daftarKonselor) {
            String uname = approvedPsikologCredentials.stream()
                .filter(pk -> pk[2].equals(k.getNama()))
                .map(pk -> pk[0])
                .findFirst().orElse("");
            String link = sertifikatPsikolog.getOrDefault(uname, "");
            modelSertifikat.addRow(new Object[]{k.getNama(), k.getSpesialisasi(), k.getKontak(), link});
        }
    }

    // ══════════════════════════════════════════════════════════
    //  BUSINESS LOGIC
    // ══════════════════════════════════════════════════════════
    private void tambahMahasiswa() {
        String nama   = tfNama.getText().trim();
        String jur    = tfJurusan.getText().trim();
        String kontak = tfKontak.getText().trim();
        if (nama.isEmpty() || jur.isEmpty()) { showErr("Nama dan Jurusan wajib diisi!"); return; }

        // Simpan ke DB — pakai ID yang di-generate MySQL (AUTO_INCREMENT)
        int newId = db.insertMahasiswa(nama, jur, kontak);
        if (newId == -1) { showErr("Gagal menyimpan ke database!\nPastikan MySQL menyala."); return; }

        daftarMahasiswa.add(new Mahasiswa(newId, nama, jur, kontak));
        idMhsCounter = newId + 1;
        bersihFormMhs(); refreshAll();
        showInfo("Mahasiswa \"" + nama + "\" berhasil ditambahkan.\nID: " + newId);
    }

    private void loadMhsKeForm() {
        int vr = tableMhs.getSelectedRow();
        if (vr < 0) return;
        int id = (int) modelMhs.getValueAt(tableMhs.convertRowIndexToModel(vr), 0);
        daftarMahasiswa.stream().filter(m -> m.getIdMahasiswa() == id).findFirst().ifPresent(m -> {
            editingMhsId = id;
            tfNama.setText(m.getNama()); tfJurusan.setText(m.getJurusan()); tfKontak.setText(m.getKontak());
            lblFormMhs.setText("Edit Data — ID " + id); lblFormMhs.setForeground(WARN);
            btnTambahMhs.setVisible(false); btnSimpanEdit.setVisible(true); btnBatalEdit.setVisible(true);
        });
    }

    private void simpanEditMahasiswa() {
        String nama   = tfNama.getText().trim();
        String jur    = tfJurusan.getText().trim();
        String kontak = tfKontak.getText().trim();
        if (nama.isEmpty() || jur.isEmpty()) { showErr("Nama dan Jurusan wajib diisi!"); return; }

        // Update ke DB
        boolean ok = db.updateMahasiswa(editingMhsId, nama, jur, kontak);
        if (!ok) { showErr("Gagal update ke database!"); return; }

        daftarMahasiswa.stream().filter(m -> m.getIdMahasiswa() == editingMhsId).findFirst().ifPresent(m -> {
            m.setNama(nama); m.setJurusan(jur); m.setKontak(kontak);
        });
        bersihFormMhs(); refreshAll(); showInfo("Data mahasiswa berhasil diperbarui.");
    }

    private void batalEditMahasiswa() { bersihFormMhs(); tableMhs.clearSelection(); }

    private void bersihFormMhs() {
        editingMhsId = -1;
        tfNama.setText(""); tfJurusan.setText(""); tfKontak.setText("");
        lblFormMhs.setText("Tambah Mahasiswa Baru"); lblFormMhs.setForeground(PSIKOLOG_ACCENT);
        btnTambahMhs.setVisible(true); btnSimpanEdit.setVisible(false); btnBatalEdit.setVisible(false);
    }

    private void hapusMahasiswa() {
        int row = tableMhs.getSelectedRow();
        if (row < 0) { showErr("Pilih mahasiswa yang ingin dihapus!"); return; }
        int id = (int) modelMhs.getValueAt(tableMhs.convertRowIndexToModel(row), 0);
        if (JOptionPane.showConfirmDialog(this, "Hapus mahasiswa ini?", "Konfirmasi",
            JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        // Hapus dari DB
        db.deleteMahasiswa(id);

        daftarMahasiswa.removeIf(m -> m.getIdMahasiswa() == id);
        // Hapus data terkait dari list lokal juga
        daftarTes.removeIf(t -> t.getIdMahasiswa() == id);
        daftarSesi.removeIf(s -> s.getIdMahasiswa() == id);
        daftarLaporan.removeIf(l -> l.getIdMahasiswa() == id);
        bersihFormMhs(); refreshAll();
    }

    private void tambahTes() {
        if (daftarMahasiswa.isEmpty()) { showErr("Tambahkan mahasiswa terlebih dahulu!"); return; }
        Mahasiswa mhs = daftarMahasiswa.get(cbMhsTes.getSelectedIndex());
        int skor = (int) spinnerSkor.getValue();
        String idTes = "T" + String.format("%03d", idTesCounter++);
        TesMental tes = new TesMental(idTes, new Date(), skor, mhs.getIdMahasiswa());

        // Simpan ke DB
        boolean ok = db.insertTesMental(tes);
        if (!ok) { showErr("Gagal menyimpan tes ke database!"); idTesCounter--; return; }

        daftarTes.add(tes); mhs.ikutTesMental(tes);
        refreshAll();
        showInfo(mhs.getNama() + "\nSkor: " + skor + "  —  Kondisi: " + tes.getKategoriKondisi()
            + (tes.perluKonseling() ? "\n\n⚠ Disarankan mengikuti sesi konseling." : ""));
    }

    // Mahasiswa ajukan permintaan tes mental
    private void ajukanTesMental() {
        // ── Pastikan mahasiswa sudah mengisi anamnesa ──────────
        if (!anamnesa_selesai) {
            int myId = currentMhs != null ? currentMhs.getIdMahasiswa() : -1;
            for (String[] a : daftarAnamnesa)
                if (a[0].equals(String.valueOf(myId)) && "Selesai".equals(a[14])) { anamnesa_selesai = true; break; }
        }
        if (!anamnesa_selesai) {
            showErr("Kamu belum mengisi Anamnesa Klinis!\n\n"
                + "Selesaikan Anamnesa terlebih dahulu melalui tab  📋 Anamnesa\n"
                + "sebelum dapat mengajukan tes mental.\n\n"
                + "Anamnesa adalah wawancara klinis singkat yang membantu\n"
                + "psikolog memahami kondisimu secara lebih menyeluruh.");
            return;
        }
        // ── Ambil ringkasan keluhan dari anamnesa terkini ──────
        String keluhan = taKeluhanTes.getText().trim();
        if (keluhan.isEmpty()) { showErr("Ceritakan kondisi terkini kamu sebelum mengirim!"); return; }
        String reqId = "R" + String.format("%03d", idReqCounter++);
        pendingTes1.add(new String[]{String.valueOf(currentMhs.getIdMahasiswa()), keluhan, reqId, "Menunggu"});
        taKeluhanTes.setText("");
        refreshAll();
        showInfo("Permintaan tes mental berhasil dikirim!\nID: " + reqId + "\nMenunggu proses dari psikolog.");
    }

    // Psikolog approve permintaan tes mental
    private void approveTesMental(int skor) {
        if (tablePendingTes == null) return;
        int row = tablePendingTes.getSelectedRow();
        if (row < 0) { showErr("Pilih permintaan tes yang ingin diproses!"); return; }
        int modelRow = tablePendingTes.convertRowIndexToModel(row);

        List<String[]> pending = new ArrayList<>();
        for (String[] r : pendingTes1)
            if ("Menunggu".equals(r[3])) pending.add(r);
        if (modelRow >= pending.size()) return;

        String[] req = pending.get(modelRow);
        int mhsId = Integer.parseInt(req[0]);
        Mahasiswa mhs = daftarMahasiswa.stream().filter(m -> m.getIdMahasiswa() == mhsId).findFirst().orElse(null);
        if (mhs == null) { showErr("Data mahasiswa tidak ditemukan!"); return; }

        TesMental tes = new TesMental("T" + String.format("%03d", idTesCounter++), new Date(), skor, mhsId);

        // Simpan ke DB
        boolean ok = db.insertTesMental(tes);
        if (!ok) { showErr("Gagal menyimpan tes ke database!"); idTesCounter--; return; }

        daftarTes.add(tes); mhs.ikutTesMental(tes);
        req[3] = "Selesai";
        refreshAll();
        showInfo("Tes mental diproses!\n" + mhs.getNama() + " — Skor: " + skor + " (" + tes.getKategoriKondisi() + ")");
    }

    private void rejectTesMental() {
        if (tablePendingTes == null) return;
        int row = tablePendingTes.getSelectedRow();
        if (row < 0) { showErr("Pilih permintaan yang ingin ditolak!"); return; }
        int modelRow = tablePendingTes.convertRowIndexToModel(row);

        List<String[]> pending = new ArrayList<>();
        for (String[] r : pendingTes1)
            if ("Menunggu".equals(r[3])) pending.add(r);
        if (modelRow >= pending.size()) return;

        pending.get(modelRow)[3] = "Ditolak";
        refreshAll();
        showInfo("Permintaan tes mental ditolak.");
    }

    private void ajukanSesiKonseling() {
        if (daftarKonselor.isEmpty()) { showErr("Belum ada psikolog / konselor tersedia!"); return; }
        String cat = taAjukanCatatan.getText().trim();
        if (cat.isEmpty()) { showErr("Catatan / keluhan tidak boleh kosong!"); return; }
        int kIdx = cbAjukanKonselor.getSelectedIndex();
        if (kIdx < 0) return;
        Konselor k = daftarKonselor.get(kIdx);
        String id = "S" + String.format("%03d", idSesiCounter++);
        SesiKonseling sesi = new SesiKonseling(id, new Date(), cat, currentMhs.getIdMahasiswa(), k.getIdKonselor());
        pendingSesi.add(sesi); sesiStatus.put(id, "Menunggu");
        taAjukanCatatan.setText("");
        refreshAll();
        showInfo("Pengajuan sesi konseling berhasil dikirim!\nID: " + id + "\nMenunggu persetujuan psikolog.");
    }

    private void approveSesi(boolean approved) {
        if (tablePendingSesi == null) return;
        int row = tablePendingSesi.getSelectedRow();
        if (row < 0) { showErr("Pilih sesi yang ingin " + (approved ? "disetujui" : "ditolak") + "!"); return; }
        int modelRow = tablePendingSesi.convertRowIndexToModel(row);
        List<SesiKonseling> pending = new ArrayList<>();
        for (SesiKonseling s : pendingSesi)
            if ("Menunggu".equals(sesiStatus.get(s.getIdKonseling()))) pending.add(s);
        if (modelRow >= pending.size()) return;
        SesiKonseling sesi = pending.get(modelRow);
        if (approved) {
            sesiStatus.put(sesi.getIdKonseling(), "Disetujui");

            // Simpan ke DB
            db.insertSesiKonseling(sesi);
            db.updateStatusSesi(sesi.getIdKonseling(), "Disetujui");

            daftarSesi.add(sesi);
            daftarMahasiswa.stream().filter(m -> m.getIdMahasiswa() == sesi.getIdMahasiswa())
                .findFirst().ifPresent(m -> m.daftarKonseling(sesi));
            daftarKonselor.stream().filter(k -> k.getIdKonselor() == sesi.getIdKonselor())
                .findFirst().ifPresent(k -> k.tambahSesiKonseling(sesi));
            showInfo("Sesi " + sesi.getIdKonseling() + " telah disetujui.");
        } else {
            sesiStatus.put(sesi.getIdKonseling(), "Ditolak");
            showInfo("Sesi " + sesi.getIdKonseling() + " ditolak.");
        }
        refreshAll();
    }

    private void simpanRekomendasi() {
        if (daftarSesi.isEmpty()) { showErr("Belum ada sesi konseling aktif!"); return; }
        String rek = taRekomendasi.getText().trim();
        if (rek.isEmpty()) { showErr("Rekomendasi tidak boleh kosong!"); return; }
        String selected = (String) cbSesiRek.getSelectedItem();
        if (selected == null) return;
        String idSesi = selected.split(" ")[0];
        daftarSesi.stream().filter(s -> s.getIdKonseling().equals(idSesi)).findFirst().ifPresent(s -> {
            daftarKonselor.stream().filter(k -> k.getIdKonselor() == s.getIdKonselor()).findFirst()
                .ifPresent(k -> k.catatRekomendasi(s, rek));
            // Update rekomendasi ke DB
            db.updateRekomendasi(idSesi, rek);
        });
        taRekomendasi.setText(""); refreshAll();
        showInfo("Rekomendasi tersimpan ke sesi " + idSesi + ".");
    }

    private void generateLaporan() {
        if (daftarMahasiswa.isEmpty()) { showErr("Belum ada data mahasiswa!"); return; }
        String rks = taRingkasan.getText().trim();
        if (rks.isEmpty()) { showErr("Ringkasan kondisi tidak boleh kosong!"); return; }

        Mahasiswa mhs = daftarMahasiswa.get(cbMhsLaporan.getSelectedIndex());
        String id = "L" + String.format("%03d", idLapCounter++);
        LaporanMental lap = new LaporanMental(id, new Date(), new Date(), rks, mhs.getIdMahasiswa());

        // Simpan ke DB
        boolean ok = db.insertLaporan(lap);
        if (!ok) { showErr("Gagal menyimpan laporan ke database!"); idLapCounter--; return; }

        daftarLaporan.add(lap);

        // Tampilkan preview terminal
        if (taOutputLaporan != null) taOutputLaporan.setText(buildLaporanText(id, mhs, rks));
        taRingkasan.setText("");
        refreshAll();

        // Dialog pilihan: lihat preview atau generate PDF
        Object[] options = {"📄 Generate PDF", "✓ Selesai"};
        int pilih = JOptionPane.showOptionDialog(this,
            "Laporan " + id + " untuk " + mhs.getNama() + " berhasil disimpan!\n\n" +
            "Apakah ingin membuat file PDF profesional?",
            "Laporan Berhasil",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null, options, options[0]);

        if (pilih == 0) {
            // Input nama psikolog penandatangan
            String namaPsikolog = (String) JOptionPane.showInputDialog(
                this,
                "Masukkan nama psikolog yang menandatangani laporan:",
                "Nama Psikolog",
                JOptionPane.PLAIN_MESSAGE,
                null, null,
                "Dr. Psikolog, M.Psi.");

            if (namaPsikolog == null || namaPsikolog.trim().isEmpty()) {
                namaPsikolog = "Psikolog MentalCare";
            }

            final String finalNama = namaPsikolog.trim();

            // Jalankan di background thread agar UI tidak freeze
            JDialog loadingDialog = new JDialog(this, "Membuat PDF...", false);
            JPanel loadingPanel = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 20, 20));
            loadingPanel.setBackground(new Color(0xFAF7F4));
            JLabel loadingLbl = new JLabel("⏳  Sedang membuat PDF, harap tunggu...");
            loadingLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            loadingLbl.setForeground(new Color(0x2C1810));
            loadingPanel.add(loadingLbl);
            loadingDialog.setContentPane(loadingPanel);
            loadingDialog.setSize(340, 90);
            loadingDialog.setLocationRelativeTo(this);
            loadingDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() {
                    LaporanPdfGenerator.buildAndOpen(
                        mhs, lap, daftarTes, daftarSesi, daftarKonselor, finalNama);
                    return null;
                }
                @Override
                protected void done() {
                    loadingDialog.dispose();
                    try {
                        get(); // cek exception
                    } catch (Exception e) {
                        showErr("Gagal membuat PDF:\n" + e.getCause().getMessage());
                    }
                }
            };

            worker.execute();
            loadingDialog.setVisible(true);
        }
    }
    private String buildLaporanText(String id, Mahasiswa mhs, String rks) {
        StringBuilder sb = new StringBuilder();
        // FIX: Menggunakan karakter minus standar agar universal dan bebas dari kotak error □□□
        String strip = "-------------------------------------------------------------------------\n";
        
        sb.append("                      REKAM MEDIS KESEHATAN MENTAL\n");
        sb.append("                            SISTEM MENTALCARE\n");
        sb.append("                     Institut Teknologi Nasional Bandung\n");
        sb.append(strip);
        sb.append(String.format("  ID Laporan        : %s\n", id));
        sb.append(String.format("  Nama Mahasiswa    : %s\n", mhs.getNama()));
        sb.append(String.format("  Program Studi     : %s\n", mhs.getJurusan()));
        sb.append(String.format("  Tanggal Dokumen   : %s\n", new java.text.SimpleDateFormat("dd MMMM yyyy HH:mm").format(new Date())));
        sb.append(strip);
        sb.append("  [ RINGKASAN KONDISI KLINIS ]\n\n");
        sb.append("  ").append(rks).append("\n\n");
        sb.append(strip);
        sb.append("  [ RIWAYAT DIAGNOSIS & ALAT TES ]\n\n");
        
        long tesCnt = daftarTes.stream().filter(t -> t.getIdMahasiswa() == mhs.getIdMahasiswa()).count();
        if (tesCnt == 0) {
            sb.append("  (Belum ada rekam jejak psikotes berjalan)\n");
        } else {
            daftarTes.stream().filter(t -> t.getIdMahasiswa() == mhs.getIdMahasiswa()).forEach(t ->
                sb.append(String.format("  * %s  |  Skor: %3d  |  Diagnosis: %s\n",
                    t.getIdTes(), t.getSkor(), t.getKategoriKondisi()))
            );
        }
        sb.append("\n").append(strip);
        sb.append("  [ RENCANA INTERVENSI / TREATMENT PLAN ]\n\n");
        
        long pendingCnt = pendingTes.stream().filter(r -> r[0].equals(String.valueOf(mhs.getIdMahasiswa()))).count();
        if (pendingCnt == 0) {
            sb.append("  * Konseling Pendampingan Berkala\n");
        } else {
            pendingTes.stream().filter(r -> r[0].equals(String.valueOf(mhs.getIdMahasiswa()))).forEach(r -> {
                if (r.length > 8 && !"-".equals(r[8])) {
                    sb.append(String.format("  * Tindakan Akhir : %s\n", r[8]));
                } else {
                    sb.append("  * Konseling Pendampingan Berkala\n");
                }
            });
        }
        sb.append("\n");
        sb.append(strip);
        sb.append("                                                 Psikolog Pemeriksa\n\n\n");
        sb.append("                                                ( _________________ )\n");
        sb.append("                                                 Tim Klinis MentalCare\n");
        
        return sb.toString();
    }
    // ══════════════════════════════════════════════════════════
    //  REFRESH
    // ══════════════════════════════════════════════════════════
    private void refreshAll() {
        if (currentRole == Role.ADMIN)         refreshAdmin();
        else if (currentRole == Role.PSIKOLOG) refreshPsikolog();
        else                                   refreshMahasiswa();
    }

    private void refreshAdmin() {
        refreshAdminTable();
        if (modelMhs != null) {
            modelMhs.setRowCount(0);
            for (Mahasiswa m : daftarMahasiswa)
                modelMhs.addRow(new Object[]{m.getIdMahasiswa(), m.getNama(), m.getJurusan(), m.getKontak()});
        }
    }

    private void refreshPsikolog() {
        if (modelMhs != null) {
            modelMhs.setRowCount(0);
            for (Mahasiswa m : daftarMahasiswa)
                modelMhs.addRow(new Object[]{m.getIdMahasiswa(), m.getNama(), m.getJurusan(), m.getKontak()});
        }
        if (modelKonselor != null) {
            modelKonselor.setRowCount(0);
            for (Konselor k : daftarKonselor)
                modelKonselor.addRow(new Object[]{k.getIdKonselor(), k.getNama(), k.getSpesialisasi(), k.getKontak()});
        }
        if (modelTes != null) {
            modelTes.setRowCount(0);
            for (TesMental t : daftarTes)
                modelTes.addRow(new Object[]{t.getIdTes(), nmMhs(t.getIdMahasiswa()), t.getSkor(),
                    t.getKategoriKondisi(), t.perluKonseling() ? "Ya" : "Tidak"});
        }
        if (modelSesi != null) {
            modelSesi.setRowCount(0);
            for (SesiKonseling s : daftarSesi)
                modelSesi.addRow(new Object[]{s.getIdKonseling(), nmMhs(s.getIdMahasiswa()),
                    nmK(s.getIdKonselor()), trunc(s.getCatatan(), 28), trunc(s.getRekomendasi(), 28), "Disetujui"});
        }
        // Pending sesi (hanya yang Menunggu)
        if (modelPendingSesi != null) {
            modelPendingSesi.setRowCount(0);
            for (SesiKonseling s : pendingSesi) {
                String st = sesiStatus.getOrDefault(s.getIdKonseling(), "Menunggu");
                if ("Menunggu".equals(st))
                    modelPendingSesi.addRow(new Object[]{s.getIdKonseling(), nmMhs(s.getIdMahasiswa()),
                        trunc(s.getCatatan(), 40), "Menunggu"});
            }
        }
        
        // ── DIUBAH: Penyesuaian Pengisian Tabel Pengajuan Tes Sisi Psikolog (Urutan No. 4) ──
        if (modelPendingTes != null) {
            modelPendingTes.setRowCount(0);
            for (String[] r : pendingTes) {
                // Tampilkan semua data pengajuan selama tidak ditolak
                if (!"Ditolak".equals(r[7])) {
                    // Tampilkan info keluhan utama + nama alat tes yang sedang berjalan di dalam kurung
                    String detailKeluhan = r[1] + " (Alat: " + r[4] + ")";
                    // Kolom: ID Req (r[6]), Nama Mahasiswa, Detail Keluhan, Status Terkini (r[7])
                    modelPendingTes.addRow(new Object[]{r[6], nmMhs(Integer.parseInt(r[0])), detailKeluhan, r[7]});
                }
            }
        }
        
        refreshCb(cbMhsTes); refreshCb(cbMhsLaporan);
        if (cbSesiRek != null) {
            cbSesiRek.removeAllItems();
            for (SesiKonseling s : daftarSesi)
                cbSesiRek.addItem(s.getIdKonseling() + " - " + nmMhs(s.getIdMahasiswa()));
        }
        refreshSertifikatTable();
    }

    private void refreshMahasiswa() {
        if (currentMhs == null) return;
        int myId = currentMhs.getIdMahasiswa();

        // ── DIUBAH: Penyesuaian Pengisian Tabel Pengajuan Tes Sisi Mahasiswa (Urutan No. 4) ──
        if (modelReqTes != null) {
            modelReqTes.setRowCount(0);
            for (String[] r : pendingTes) {
                if (r[0].equals(String.valueOf(myId))) {
                    // Tampilkan informasi komprehensif agar mahasiswa tahu Alat Tes & Intervensi apa yang mereka dapatkan
                    String detailInfo = r[1] + " | Alat: " + r[4] + " | Intervensi: " + r[8];
                    // Kolom: ID Req (r[6]), Tanggal, Detail Info Analisis, Status Terkini (r[7])
                    modelReqTes.addRow(new Object[]{r[6], "Hari ini", detailInfo, r[7]});
                }
            }
        }
        
        // Hasil tes saya
        if (modelMyTes != null) {
            modelMyTes.setRowCount(0);
            for (TesMental t : daftarTes)
                if (t.getIdMahasiswa() == myId)
                    modelMyTes.addRow(new Object[]{t.getIdTes(), t.getTanggalTes(), t.getSkor(),
                        t.getKategoriKondisi(), t.perluKonseling() ? "Ya" : "Tidak"});
        }
        // Riwayat sesi saya
        if (modelMySesi != null) {
            modelMySesi.setRowCount(0);
            for (SesiKonseling s : daftarSesi)
                if (s.getIdMahasiswa() == myId)
                    modelMySesi.addRow(new Object[]{s.getIdKonseling(), nmK(s.getIdKonselor()),
                        s.getTanggal(), trunc(s.getCatatan(), 28), trunc(s.getRekomendasi(), 28)});
        }
        // Status pengajuan sesi
        if (modelAjukanSesi != null) {
            modelAjukanSesi.setRowCount(0);
            for (SesiKonseling s : pendingSesi)
                if (s.getIdMahasiswa() == myId) {
                    String st = sesiStatus.getOrDefault(s.getIdKonseling(), "Menunggu");
                    modelAjukanSesi.addRow(new Object[]{s.getIdKonseling(), nmK(s.getIdKonselor()),
                        trunc(s.getCatatan(), 32), st});
                }
        }
        // Kombo konselor di ajukan
        if (cbAjukanKonselor != null) {
            cbAjukanKonselor.removeAllItems();
            for (Konselor k : daftarKonselor) // Jika variabel aslimu daftarKonselor, biarkan tetap daftarKonselor
                cbAjukanKonselor.addItem(k.getIdKonselor() + " - " + k.getNama());
        }
        // Laporan — render ulang panel kartu
        renderLaporanMahasiswa();
        refreshSertifikatTable();
    }

    private void refreshCb(JComboBox<String> cb) {
        if (cb == null) return;
        cb.removeAllItems();
        for (Mahasiswa m : daftarMahasiswa) cb.addItem(m.getIdMahasiswa() + " - " + m.getNama());
    }

    private String nmMhs(int id) {
        return daftarMahasiswa.stream().filter(m -> m.getIdMahasiswa() == id)
            .map(Mahasiswa::getNama).findFirst().orElse("?");
    }

    private String nmK(int id) {
        return daftarKonselor.stream().filter(k -> k.getIdKonselor() == id)
            .map(Konselor::getNama).findFirst().orElse("?");
    }

    private String trunc(String s, int n) {
        return s != null && s.length() > n ? s.substring(0, n) + "…" : (s == null ? "" : s);
    }

    // ══════════════════════════════════════════════════════════
    //  DIALOG REGISTRASI PSIKOLOG
    // ══════════════════════════════════════════════════════════
    private void showRegisterPsikologDialog() {
        JDialog dialog = new JDialog(this, "Daftar sebagai Psikolog", true);
        dialog.setSize(420, 540);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(true);

        JPanel root = new JPanel();
        root.setBackground(SURFACE);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = lbl("Pendaftaran Psikolog Baru", FNT_H2, PLUM);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = lbl("Akun akan aktif setelah disetujui oleh Admin.", FNT_SMALL, TEXT_SEC);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField tfNamaR   = modernField("Nama lengkap");
        JTextField tfSpesR   = modernField("Bidang spesialisasi");
        JTextField tfKontakR = modernField("No. HP / Email");
        JTextField tfUserR   = modernField("Username baru");
        JPasswordField tfPassR = new JPasswordField();
        styleField(tfPassR);
        JTextField tfSertR   = modernField("https://drive.google.com/... atau URL sertifikat");

        // Info hint sertifikat
        JLabel hintSert = lbl("Masukkan link Google Drive / URL publik sertifikat psikolog Anda.", new Font("Segoe UI", Font.ITALIC, 10), TEXT_HINT);
        hintSert.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel errR = lbl("", FNT_SMALL, DANGER);
        errR.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnKirim = buildBtn("Kirim Pendaftaran →", PLUM, Color.WHITE);
        btnKirim.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnKirim.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnKirim.addActionListener(e -> {
            String nama  = tfNamaR.getText().trim();
            String spes  = tfSpesR.getText().trim();
            String kontak = tfKontakR.getText().trim();
            String user  = tfUserR.getText().trim();
            String pass  = new String(tfPassR.getPassword());
            String sert  = tfSertR.getText().trim();
            if (nama.isEmpty() || spes.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                errR.setText("Semua field wajib diisi!"); return;
            }
            if (sert.isEmpty()) {
                errR.setText("Link sertifikat wajib diisi!"); return;
            }
            pendingPsikolog.add(new String[]{nama, spes, kontak, user, pass, sert});
            dialog.dispose();
            JOptionPane.showMessageDialog(this,
                "Pendaftaran berhasil dikirim!\nMenunggu persetujuan dari Admin.",
                "Terkirim", JOptionPane.INFORMATION_MESSAGE);
        });

        root.add(title); root.add(Box.createVerticalStrut(4)); root.add(sub);
        root.add(Box.createVerticalStrut(20));
        addDialogField(root, "Nama Lengkap",  tfNamaR);
        addDialogField(root, "Spesialisasi",  tfSpesR);
        addDialogField(root, "Kontak",        tfKontakR);
        addDialogField(root, "Username",      tfUserR);
        addDialogField(root, "Password",      tfPassR);
        addDialogField(root, "Link Sertifikat (URL)",  tfSertR);
        root.add(hintSert); root.add(Box.createVerticalStrut(6));
        root.add(errR); root.add(Box.createVerticalStrut(12));
        root.add(btnKirim);

        JScrollPane scrollDialog = new JScrollPane(root);
        scrollDialog.setBorder(null);
        scrollDialog.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollDialog.getVerticalScrollBar().setUnitIncrement(12);
        scrollDialog.getViewport().setBackground(SURFACE);
        dialog.setContentPane(scrollDialog);
        dialog.setVisible(true);
    }

    // ══════════════════════════════════════════════════════════
    //  DIALOG REGISTRASI MAHASISWA
    // ══════════════════════════════════════════════════════════
    private void showRegisterMahasiswaDialog() {
        JDialog dialog = new JDialog(this, "Daftar sebagai Mahasiswa", true);
        dialog.setSize(400, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(true);

        JPanel root = new JPanel();
        root.setBackground(SURFACE);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = lbl("Pendaftaran Mahasiswa Baru", FNT_H2, NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = lbl("Akun langsung aktif, login dengan nama depan & password mhs123.", FNT_SMALL, TEXT_SEC);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField tfNamaR    = modernField("Nama lengkap");
        JTextField tfJurusanR = modernField("Jurusan / Program studi");
        JTextField tfKontakR  = modernField("No. HP / Email (opsional)");

        JLabel infoPass = lbl("Username: nama depan lowercase  |  Password: mhs123", new Font("Segoe UI", Font.ITALIC, 10), TEXT_HINT);
        infoPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel errR = lbl("", FNT_SMALL, DANGER);
        errR.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnDaftar = buildBtn("Daftar Sekarang →", NAVY, Color.WHITE);
        btnDaftar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnDaftar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnDaftar.addActionListener(e -> {
            String nama    = tfNamaR.getText().trim();
            String jurusan = tfJurusanR.getText().trim();
            String kontak  = tfKontakR.getText().trim();
            if (nama.isEmpty() || jurusan.isEmpty()) { errR.setText("Nama dan Jurusan wajib diisi!"); return; }
            String uname = nama.split(" ")[0].toLowerCase();
            for (Mahasiswa m : daftarMahasiswa)
                if (m.getNama().split(" ")[0].toLowerCase().equals(uname)) {
                    errR.setText("Nama depan \"" + nama.split(" ")[0] + "\" sudah terdaftar!"); return;
                }

            // Simpan ke DB — pakai generated ID dari MySQL
            int newId = db.insertMahasiswa(nama, jurusan, kontak);
            if (newId == -1) { errR.setText("Gagal menyimpan ke database!"); return; }

            daftarMahasiswa.add(new Mahasiswa(newId, nama, jurusan, kontak));
            idMhsCounter = newId + 1;
            dialog.dispose();
            JOptionPane.showMessageDialog(this,
                "Pendaftaran berhasil!\n\nLogin dengan:\n  Username : " + uname + "\n  Password : mhs123",
                "Berhasil Terdaftar", JOptionPane.INFORMATION_MESSAGE);
        });

        root.add(title); root.add(Box.createVerticalStrut(4)); root.add(sub);
        root.add(Box.createVerticalStrut(20));
        addDialogField(root, "Nama Lengkap",             tfNamaR);
        addDialogField(root, "Jurusan / Program Studi",  tfJurusanR);
        addDialogField(root, "Kontak (opsional)",        tfKontakR);
        root.add(infoPass); root.add(Box.createVerticalStrut(10));
        root.add(errR);     root.add(Box.createVerticalStrut(12));
        root.add(btnDaftar);

        JScrollPane scrollDialog = new JScrollPane(root);
        scrollDialog.setBorder(null);
        scrollDialog.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollDialog.getVerticalScrollBar().setUnitIncrement(12);
        scrollDialog.getViewport().setBackground(SURFACE);
        dialog.setContentPane(scrollDialog);
        dialog.setVisible(true);
    }

    private void addDialogField(JPanel parent, String label, JComponent field) {
        JLabel lbl = lbl(label, FNT_SMALL, TEXT_SEC);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        parent.add(lbl);
        parent.add(Box.createVerticalStrut(3));
        parent.add(field);
        parent.add(Box.createVerticalStrut(10));
    }

    /**
     * Load username & password psikolog/konselor dari tabel konselor di MySQL.
     * Konselor yang punya username dan password (tidak null/kosong) otomatis
     * masuk ke approvedPsikologCredentials sehingga bisa login.
     */
    private void loadKonselorCredentialsFromDB() {
        java.sql.Connection conn = null;
        boolean borrowedFromDb = false;

        // Coba pinjam koneksi dari DatabaseHelper dulu
        try {
            java.lang.reflect.Method m = db.getClass().getMethod("getConnection");
            conn = (java.sql.Connection) m.invoke(db);
            borrowedFromDb = true;
        } catch (Exception ignored) {}

        // Fallback: buka koneksi sendiri dengan konfigurasi yang sama seperti DatabaseHelper
        if (conn == null) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                conn = java.sql.DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/mentalhealth_db", "root", "");
            } catch (Exception e) {
                System.err.println("[Auth] Gagal buka koneksi DB untuk load credentials: " + e.getMessage());
                return;
            }
        }

        try {
            String sql = "SELECT nama, username, password FROM konselor " +
                         "WHERE username IS NOT NULL AND username != '' " +
                         "AND password IS NOT NULL AND password != ''";
            try (java.sql.PreparedStatement ps = conn.prepareStatement(sql);
                 java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String nama     = rs.getString("nama");
                    String username = rs.getString("username");
                    String password = rs.getString("password");
                    boolean alreadyExists = approvedPsikologCredentials.stream()
                        .anyMatch(pk -> pk[0].equalsIgnoreCase(username));
                    if (!alreadyExists) {
                        approvedPsikologCredentials.add(new String[]{username, password, nama});
                        System.out.println("[Auth] Konselor credential loaded: " + username + " (" + nama + ")");
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[Auth] Gagal load konselor credentials: " + e.getMessage());
        } finally {
            // Tutup koneksi hanya kalau kita yang buka sendiri (bukan pinjam dari db)
            if (!borrowedFromDb && conn != null) {
                try { conn.close(); } catch (Exception ignored) {}
            }
        }
    }

    // ══════════════════════════════════════════════════════════
    //  SEED DATA
    // ══════════════════════════════════════════════════════════
    private void seedData() {
        // Load semua data dari MySQL ke list lokal
        daftarMahasiswa.addAll(db.getAllMahasiswa());
        daftarKonselor.addAll(db.getAllKonselor());
        daftarTes.addAll(db.getAllTesMental());

        // ── Load credentials psikolog/konselor yang sudah ada di DB ──
        // Setiap konselor dengan username & password tidak null dianggap "approved"
        // Format approvedPsikologCredentials: [username, password, nama]
        loadKonselorCredentialsFromDB();

        // Load sesi konseling (semua status Disetujui)
        List<SesiKonseling> semuaSesi = db.getAllSesiKonseling();
        for (SesiKonseling s : semuaSesi) {
            daftarSesi.add(s);
            sesiStatus.put(s.getIdKonseling(), "Disetujui");
        }

        daftarLaporan.addAll(db.getAllLaporan());

        // Rebuild relasi objek (tes & sesi ke mahasiswa)
        for (TesMental t : daftarTes) {
            daftarMahasiswa.stream()
                .filter(m -> m.getIdMahasiswa() == t.getIdMahasiswa())
                .findFirst().ifPresent(m -> m.getDaftarTesMental().add(t));
        }
        for (SesiKonseling s : daftarSesi) {
            daftarMahasiswa.stream()
                .filter(m -> m.getIdMahasiswa() == s.getIdMahasiswa())
                .findFirst().ifPresent(m -> m.getDaftarSesiKonseling().add(s));
            daftarKonselor.stream()
                .filter(k -> k.getIdKonselor() == s.getIdKonselor())
                .findFirst().ifPresent(k -> k.getDaftarSesiKonseling().add(s));
        }

        // Sinkronkan counter ID agar tidak bentrok dengan data existing
        daftarMahasiswa.stream().mapToInt(Mahasiswa::getIdMahasiswa).max()
            .ifPresent(max -> idMhsCounter = max + 1);

        // Counter string-based (T001, S001, L001) — cari angka terbesar dari ID existing
        daftarTes.stream()
            .map(t -> { try { return Integer.parseInt(t.getIdTes().substring(1)); } catch (Exception e) { return 0; } })
            .mapToInt(Integer::intValue).max().ifPresent(max -> idTesCounter = max + 1);
        daftarSesi.stream()
            .map(s -> { try { return Integer.parseInt(s.getIdKonseling().substring(1)); } catch (Exception e) { return 0; } })
            .mapToInt(Integer::intValue).max().ifPresent(max -> idSesiCounter = max + 1);
        daftarLaporan.stream()
            .map(l -> { try { return Integer.parseInt(l.getIdLaporan().substring(1)); } catch (Exception e) { return 0; } })
            .mapToInt(Integer::intValue).max().ifPresent(max -> idLapCounter = max + 1);

        System.out.println("[App] Data loaded — Mahasiswa: " + daftarMahasiswa.size()
            + ", Konselor: " + daftarKonselor.size()
            + ", Tes: " + daftarTes.size()
            + ", Sesi: " + daftarSesi.size()
            + ", Laporan: " + daftarLaporan.size());
    }

    // ══════════════════════════════════════════════════════════
    //  UI HELPERS — Upgraded
    // ══════════════════════════════════════════════════════════
    private JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(SURFACE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true),
            new EmptyBorder(18, 18, 18, 18)));
        return p;
    }

    private JPanel infoCardPanel(String title, String desc, Color bg, Color border, Color fg) {
        JPanel p = new JPanel();
        p.setBackground(bg);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(border, 1, true),
            new EmptyBorder(14, 16, 14, 16)));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = lbl("◈  " + title, FNT_LABEL, fg);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel d = lbl(desc, FNT_SMALL, TEXT_SEC);
        d.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(t); p.add(Box.createVerticalStrut(4)); p.add(d);
        return p;
    }

    private JPanel buildMhsInfoCard(String title, String desc, Color bg, Color border, Color fg) {
        return infoCardPanel(title, desc, bg, border, fg);
    }

    private JPanel buildLegend() {
        JPanel p = new JPanel(new GridLayout(4, 1, 0, 4));
        p.setBackground(SURFACE2);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true),
            new EmptyBorder(10, 12, 10, 12)));
        p.add(badgeLine("80–100", "Normal",  BADGE_NORM,  new Color(0xDCFCE7)));
        p.add(badgeLine("60–79",  "Ringan",  BADGE_RING,  new Color(0xDBEAFE)));
        p.add(badgeLine("40–59",  "Sedang",  BADGE_SED,   WARN_LT));
        p.add(badgeLine("0–39",   "Berat",   BADGE_BERAT, DANGER_LT));
        return p;
    }

    private JTextArea buildOutputArea() {
        JTextArea ta = new JTextArea();
        ta.setEditable(false);
        ta.setFont(FNT_BODY); // Menggunakan Segoe UI bawaan tema agar lebih manusiawi
        ta.setBackground(Color.WHITE); // Memaksa warna latar menjadi putih bersih
        ta.setForeground(TEXT_PRI); // Warna teks gelap profesional yang kontras dan tajam
        ta.setCaretColor(TEXT_PRI);
        ta.setBorder(new EmptyBorder(24, 28, 24, 28)); // Kasih padding yang lega di dalam teks
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        return ta;
    }

    private JScrollPane darkScroll(JTextArea ta, String title) {
        JScrollPane sp = new JScrollPane(ta);
        // Menggunakan border garis abu-abu tipis halus yang modern
        sp.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(0xE0E0E0), 1, true),
            " " + title + " ", TitledBorder.LEFT, TitledBorder.TOP, FNT_SMALL, TEXT_SEC));
        // MEMAKSA background penampung viewport menjadi putih bersih
        sp.getViewport().setBackground(Color.WHITE); 
        return sp;
    }
    private JTextField modernField(String ph) {
        JTextField tf = new JTextField();
        tf.setFont(FNT_BODY);
        tf.setBackground(SURFACE);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true),
            new EmptyBorder(8, 10, 8, 10)));
        tf.setForeground(TEXT_PRI);
        return tf;
    }

    private void styleField(JComponent f) {
        f.setFont(FNT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true),
            new EmptyBorder(8, 10, 8, 10)));
    }

    private JTextArea modernArea(int rows) {
        JTextArea ta = new JTextArea(rows, 14);
        ta.setFont(FNT_BODY);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBackground(SURFACE);
        ta.setForeground(TEXT_PRI);
        return ta;
    }

    private JComboBox<String> modernCombo() {
        JComboBox<String> cb = new JComboBox<>();
        cb.setFont(FNT_BODY);
        cb.setBackground(SURFACE);
        return cb;
    }

    private void styleSpinner(JSpinner sp) {
        sp.setFont(FNT_BODY);
        ((JSpinner.DefaultEditor) sp.getEditor()).getTextField().setFont(FNT_BODY);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
    }

    private JTextField searchBar(String ph) {
        JTextField tf = new JTextField();
        tf.setFont(FNT_BODY);
        tf.setForeground(TEXT_HINT);
        tf.setText(ph);
        tf.setBackground(SURFACE);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true),
            new EmptyBorder(8, 12, 8, 12)));
        tf.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (tf.getText().equals(ph)) { tf.setText(""); tf.setForeground(TEXT_PRI); }
            }
            public void focusLost(FocusEvent e) {
                if (tf.getText().isEmpty()) { tf.setText(ph); tf.setForeground(TEXT_HINT); }
            }
        });
        return tf;
    }

    private JButton buildBtn(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(FNT_BTN);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(9, 16, 9, 16));
        b.addMouseListener(new MouseAdapter() {
            Color orig = bg;
            public void mouseEntered(MouseEvent e) { b.setBackground(orig.darker()); }
            public void mouseExited (MouseEvent e) { b.setBackground(orig); }
        });
        return b;
    }

    private JButton linkButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        b.setForeground(color);
        b.setBackground(SURFACE);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setContentAreaFilled(false);
        return b;
    }

    private JTable mkTable(DefaultTableModel m) {
        JTable t = new JTable(m) {
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row))
                    c.setBackground(row % 2 == 0 ? SURFACE : SURFACE2);
                else c.setBackground(ACCENT_MID);
                return c;
            }
        };
        t.setRowHeight(34);
        t.setFont(FNT_BODY);
        t.setShowVerticalLines(false);
        t.setGridColor(BORDER_CLR);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(ACCENT_MID);
        t.setSelectionForeground(TEXT_PRI);
        t.setFocusable(false);

        JTableHeader h = t.getTableHeader();
        h.setFont(FNT_TH);
        h.setBackground(BG2);
        h.setForeground(TEXT_SEC);
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER2));
        h.setPreferredSize(new Dimension(0, 38));
        ((DefaultTableCellRenderer) h.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);
        return t;
    }

    private JScrollPane tableScroll(JTable t, String title) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true),
            " " + title + " ", TitledBorder.LEFT, TitledBorder.TOP, FNT_SMALL, TEXT_SEC));
        sp.getViewport().setBackground(SURFACE);
        return sp;
    }

    private DefaultTableModel noEditModel(String... cols) {
        return new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private TableCellRenderer kategoriRenderer() {
        return (table, value, selected, focus, row, col) -> {
            String v = value == null ? "" : value.toString();
            Color bg, fg;
            switch (v) {
                case "Normal": bg = new Color(0xDCFCE7); fg = BADGE_NORM;  break;
                case "Ringan": bg = new Color(0xDBEAFE); fg = BADGE_RING;  break;
                case "Sedang": bg = WARN_LT;             fg = BADGE_SED;   break;
                default:       bg = DANGER_LT;           fg = BADGE_BERAT; break;
            }
            JLabel l = new JLabel(v, SwingConstants.CENTER);
            l.setFont(new Font("Segoe UI", Font.BOLD, 11));
            l.setForeground(fg); l.setOpaque(true);
            l.setBackground(selected ? ACCENT_MID : bg);
            l.setBorder(new EmptyBorder(0, 8, 0, 8));
            return l;
        };
    }

    private TableCellRenderer perluRenderer() {
        return (table, value, selected, focus, row, col) -> {
            boolean perlu = "Ya".equals(value == null ? "" : value.toString());
            JLabel l = new JLabel(perlu ? "⚠ Ya" : "Tidak", SwingConstants.CENTER);
            l.setFont(new Font("Segoe UI", Font.BOLD, 11));
            l.setForeground(perlu ? BADGE_BERAT : BADGE_NORM);
            l.setOpaque(true);
            l.setBackground(selected ? ACCENT_MID : (perlu ? DANGER_LT : new Color(0xDCFCE7)));
            l.setBorder(new EmptyBorder(0, 8, 0, 8));
            return l;
        };
    }

    private TableCellRenderer statusRenderer() {
        return (table, value, selected, focus, row, col) -> {
            String v = value == null ? "" : value.toString();
            Color bg, fg;
            switch (v) {
                case "Disetujui": case "Selesai": bg = new Color(0xDCFCE7); fg = BADGE_NORM;  break;
                case "Ditolak":   bg = DANGER_LT;           fg = BADGE_BERAT; break;
                case "Menunggu":  bg = WARN_LT;             fg = BADGE_SED;   break;
                default:          bg = NAVY_LT;             fg = BADGE_RING;  break;
            }
            String icon = "Disetujui".equals(v) || "Selesai".equals(v) ? "✔ " :
                          "Ditolak".equals(v) ? "✕ " : "◷ ";
            JLabel l = new JLabel(icon + v, SwingConstants.CENTER);
            l.setFont(new Font("Segoe UI", Font.BOLD, 10));
            l.setForeground(fg); l.setOpaque(true);
            l.setBackground(selected ? ACCENT_MID : bg);
            l.setBorder(new EmptyBorder(0, 6, 0, 6));
            return l;
        };
    }

    // ── Layout helpers ──────────────────────────────────────────
    
 // ── BARU: Method Pembantu Pop-up Detail Anamnesa untuk Psikolog ──
    private void showDetailAnamnesaDialog(String namaMhs, String[] a) {
        JDialog dlg = new JDialog(this, "Hasil Anamnesa Klinis — " + namaMhs, true);
        dlg.setSize(480, 500);
        dlg.setLocationRelativeTo(this);
        
        JPanel root = new JPanel();
        root.setBackground(SURFACE);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(new EmptyBorder(20, 24, 20, 24));
        
        JLabel title = lbl("Hasil Anamnesa Klinis Pasien", FNT_H2, NAVY);
        JLabel sub = lbl("Pasien: " + namaMhs, FNT_BODY, TEXT_SEC);
        
        root.add(title);
        root.add(sub);
        root.add(Box.createVerticalStrut(14));
        
        if (a == null) {
            JTextArea noData = new JTextArea("⚠ Mahasiswa ini belum mengisi Anamnesa Klinis secara lengkap di akun mereka.");
            noData.setFont(FNT_BODY); noData.setForeground(DANGER); noData.setOpaque(false); noData.setEditable(false);
            root.add(noData);
        } else {
            JTextArea txt = new JTextArea();
            txt.setFont(FNT_BODY);
            txt.setForeground(TEXT_PRI);
            txt.setEditable(false);
            txt.setOpaque(false);
            txt.setLineWrap(true);
            txt.setWrapStyleWord(true);
            
            StringBuilder sb = new StringBuilder();
            sb.append("📌 [ TAHAP 1 — KELUHAN UTAMA ]\n");
            sb.append("• Keluhan Utama: ").append(a[3]).append("\n");
            sb.append("• Durasi Gejala: ").append(a[4]).append("\n");
            sb.append("• Pernah Mengalami Sebelumnya: ").append(a[5]).append("\n\n");
            
            sb.append("📌 [ TAHAP 2 — KONDISI HARIAN ]\n");
            sb.append("• Kualitas Tidur: ").append(a[6]).append("\n");
            sb.append("• Pola Makan: ").append(a[7]).append("\n");
            sb.append("• Aktivitas Harian: ").append(a[8]).append("\n");
            sb.append("• Interaksi Sosial: ").append(a[9]).append("\n\n");
            
            sb.append("📌 [ TAHAP 3 — RIWAYAT MEDIS ]\n");
            sb.append("• Riwayat Keluarga: ").append(a[10]).append("\n");
            sb.append("• Riwayat Medis Pribadi: ").append(a[11]).append("\n");
            sb.append("• Konsumsi Obat Aktif: ").append(a[12]).append("\n");
            sb.append("• Ekspektasi Pemulihan: ").append(a[13]).append("\n");
            
            txt.setText(sb.toString());
            
            JScrollPane scroll = new JScrollPane(txt);
            scroll.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
            scroll.getVerticalScrollBar().setUnitIncrement(14);
            root.add(scroll);
        }
        
        root.add(Box.createVerticalStrut(14));
        JButton btnClose = buildBtn("Tutup Rekam Medis", SURFACE, TEXT_SEC);
        btnClose.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true), new EmptyBorder(6, 16, 6, 16)));
        btnClose.addActionListener(e -> dlg.dispose());
        root.add(btnClose);
        
        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    // ── BARU: Method Pembuat Label Otomatis Turun Baris (Word-Wrap) ──
    private JTextArea mklbl(String text) {
        JTextArea ta = new JTextArea(text);
        ta.setFont(FNT_SMALL);
        ta.setForeground(TEXT_SEC);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setOpaque(false);
        ta.setEditable(false);
        ta.setFocusable(false);
        ta.setAlignmentX(Component.LEFT_ALIGNMENT);
        ta.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        return ta;
    }
    private JPanel fieldGroup(String labelText, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false); p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        p.add(lbl(labelText, FNT_SMALL, TEXT_SEC), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JPanel fieldGroupCombo(String labelText, JComboBox<String> cb) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false); p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        p.add(lbl(labelText, FNT_SMALL, TEXT_SEC), BorderLayout.NORTH);
        p.add(cb, BorderLayout.CENTER);
        return p;
    }

    private JPanel fieldGroupSpinner(String labelText, JSpinner sp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false); p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        p.add(lbl(labelText, FNT_SMALL, TEXT_SEC), BorderLayout.NORTH);
        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    private JPanel fieldGroupArea(String labelText, JTextArea ta) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false); p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        p.add(lbl(labelText, FNT_SMALL, TEXT_SEC), BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(ta);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    private JPanel fieldGroupComboH(String labelText, JComboBox<String> cb) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(lbl(labelText, FNT_SMALL, TEXT_SEC), BorderLayout.NORTH);
        p.add(cb, BorderLayout.CENTER);
        return p;
    }

    private JPanel fieldGroupAreaH(String labelText, JTextArea ta) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(lbl(labelText, FNT_SMALL, TEXT_SEC), BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(ta);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    private JPanel alignBottom(JComponent c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false); p.add(c, BorderLayout.SOUTH); return p;
    }

    private Component fullW(JButton btn) {
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return btn;
    }

    private JSeparator separator() {
        JSeparator sep = new JSeparator();
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(BORDER_CLR);
        return sep;
    }

    private JPanel badgeLine(String range, String label, Color fg, Color bg) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        JLabel rl = new JLabel(range);
        rl.setFont(new Font("Segoe UI", Font.PLAIN, 10)); rl.setForeground(TEXT_SEC);
        JLabel bl = new JLabel(label);
        bl.setFont(new Font("Segoe UI", Font.BOLD, 10)); bl.setForeground(fg);
        bl.setOpaque(true); bl.setBackground(bg); bl.setBorder(new EmptyBorder(1, 6, 1, 6));
        p.add(rl); p.add(bl);
        return p;
    }

    private JLabel lbl(String text, Font font, Color color) {
        JLabel l = new JLabel(text); l.setFont(font); l.setForeground(color); return l;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = lbl(text, FNT_SMALL, TEXT_SEC);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private DocumentListener docL(Runnable r) {
        return new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { r.run(); }
            public void removeUpdate(DocumentEvent e) { r.run(); }
            public void changedUpdate(DocumentEvent e) { r.run(); }
        };
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showErr(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Perhatian", JOptionPane.WARNING_MESSAGE);
    }

    // ══════════════════════════════════════════════════════════
    //  MAIN
    // ══════════════════════════════════════════════════════════
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new AppGUI().setVisible(true));
    }
}