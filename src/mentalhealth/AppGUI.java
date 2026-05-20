package mentalhealth;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;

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
            laporanContentPanel = null;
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

        // ── Panel bawah: Input tes langsung ──
        JPanel panel = new JPanel(new BorderLayout(16, 0));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(10, 20, 20, 20));

        JPanel card = card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(272, 0));

        JLabel lbl = lbl("Input Tes Mental Langsung", FNT_LABEL, PSIKOLOG_ACCENT);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(0, 0, 14, 0));

        JLabel subLbl = lbl("Input skor untuk mahasiswa tanpa pengajuan sebelumnya", FNT_SMALL, TEXT_SEC);
        subLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        subLbl.setBorder(new EmptyBorder(0, 0, 10, 0));

        cbMhsTes    = modernCombo();
        spinnerSkor = new JSpinner(new SpinnerNumberModel(75, 0, 100, 1));
        styleSpinner(spinnerSkor);

        JPanel legend = buildLegend();
        legend.setAlignmentX(Component.LEFT_ALIGNMENT);
        legend.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JButton btnTes = buildBtn("+ Catat Tes Mental", PSIKOLOG_ACCENT, Color.WHITE);
        btnTes.addActionListener(e -> tambahTes());

        card.add(lbl); card.add(subLbl);
        card.add(fieldGroupCombo("Mahasiswa", cbMhsTes));  card.add(Box.createVerticalStrut(10));
        card.add(fieldGroupSpinner("Skor (0–100)", spinnerSkor)); card.add(Box.createVerticalStrut(14));
        card.add(legend); card.add(Box.createVerticalStrut(14));
        card.add(fullW(btnTes)); card.add(Box.createVerticalGlue());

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

        // Panel tombol diletakkan di bawah tabel
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);

        JButton btnTerima = buildBtn("✔ Terima & Input Skor", new Color(0x1A6B35), Color.WHITE);
        btnTerima.addActionListener(e -> {
            int row = tablePendingTes.getSelectedRow();
            if (row < 0) { showErr("Pilih permintaan tes yang ingin diterima!"); return; }
            // Dialog input skor
            JSpinner skorInput = new JSpinner(new SpinnerNumberModel(75, 0, 100, 1));
            styleSpinner(skorInput);
            JPanel dlgPanel = new JPanel(new BorderLayout(0, 10));
            dlgPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
            dlgPanel.add(new JLabel("Masukkan skor hasil tes mental (0–100):"), BorderLayout.NORTH);
            dlgPanel.add(skorInput, BorderLayout.CENTER);
            int result = JOptionPane.showConfirmDialog(AppGUI.this, dlgPanel,
                "Input Skor Tes Mental", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result == JOptionPane.OK_OPTION)
                approveTesMental((int) skorInput.getValue());
        });

        JButton btnTolak = buildBtn("✕ Tolak Permintaan", DANGER, Color.WHITE);
        btnTolak.addActionListener(e -> rejectTesMental());

        btnRow.add(btnTerima);
        btnRow.add(btnTolak);

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setOpaque(false);
        // Tabel di tengah
        body.add(tableScroll(tablePendingTes, "Daftar Pengajuan Tes Mental"), BorderLayout.CENTER);
        // Tombol Tolak sekarang di bawah (South)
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
    //  TAB — Tes Mental (MAHASISWA: ajukan permintaan)
    // ══════════════════════════════════════════════════════════
    private JPanel buildTabTes_Mahasiswa() {
        JPanel panel = new JPanel(new BorderLayout(16, 0));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Form ajukan tes
        JPanel card = card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(272, 0));

        JLabel lbl = lbl("Ajukan Tes Mental", FNT_LABEL, MHS_ACCENT);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(0, 0, 8, 0));

        JLabel subLbl = lbl("Ceritakan keluhan atau kondisi yang kamu rasakan.", FNT_SMALL, TEXT_SEC);
        subLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        subLbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        subLbl.setBorder(new EmptyBorder(0, 0, 10, 0));

        taKeluhanTes = modernArea(5);
        JButton btnAjukan = buildBtn("→ Kirim Permintaan Tes", MHS_ACCENT, Color.WHITE);
        btnAjukan.addActionListener(e -> ajukanTesMental());

        // Legend info
        JPanel legend = buildLegend();
        legend.setAlignmentX(Component.LEFT_ALIGNMENT);
        legend.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        card.add(lbl); card.add(subLbl);
        card.add(fieldGroupArea("Keluhan / Kondisi Saat Ini", taKeluhanTes)); card.add(Box.createVerticalStrut(14));
        card.add(fullW(btnAjukan)); card.add(Box.createVerticalStrut(16));
        card.add(separator()); card.add(Box.createVerticalStrut(12));
        card.add(lbl("Skala Kondisi Mental:", FNT_SMALL, TEXT_SEC)); card.add(Box.createVerticalStrut(6));
        card.add(legend); card.add(Box.createVerticalGlue());

        // Tabel status permintaan & hasil tes
        JPanel right = new JPanel(new BorderLayout(0, 12));
        right.setOpaque(false);

        JPanel infoCard = buildMhsInfoCard("Status Permintaan Tes Mental",
            "Psikolog akan memproses permintaan dan memasukkan skor hasil tes.",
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
        String keluhan = taKeluhanTes.getText().trim();
        if (keluhan.isEmpty()) { showErr("Ceritakan keluhan atau kondisi kamu terlebih dahulu!"); return; }
        String reqId = "R" + String.format("%03d", idReqCounter++);
        pendingTes.add(new String[]{String.valueOf(currentMhs.getIdMahasiswa()), keluhan, reqId, "Menunggu"});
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
        for (String[] r : pendingTes)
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
        for (String[] r : pendingTes)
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
        sb.append("╔══════════════════════════════════════════════════╗\n");
        sb.append("║       LAPORAN KESEHATAN MENTAL MAHASISWA         ║\n");
        sb.append("║              MentalCare v5.0 — ITENAS             ║\n");
        sb.append("╠══════════════════════════════════════════════════╣\n");
        sb.append(String.format("║  ID Laporan : %-35s║\n", id));
        sb.append(String.format("║  Mahasiswa  : %-35s║\n", mhs.getNama()));
        sb.append(String.format("║  Jurusan    : %-35s║\n", mhs.getJurusan()));
        sb.append(String.format("║  Tanggal    : %-35s║\n", new java.text.SimpleDateFormat("dd MMM yyyy HH:mm").format(new Date())));
        sb.append("╠══════════════════════════════════════════════════╣\n");
        sb.append("║  Ringkasan Kondisi:                              ║\n");
        String r = rks;
        while (!r.isEmpty()) {
            String line = r.length() > 48 ? r.substring(0, 48) : r;
            sb.append(String.format("║  %-48s║\n", line));
            r = r.length() > 48 ? r.substring(48) : "";
        }
        sb.append("╠══════════════════════════════════════════════════╣\n");
        sb.append("║  Riwayat Tes Mental:                             ║\n");
        long tesCnt = daftarTes.stream().filter(t -> t.getIdMahasiswa() == mhs.getIdMahasiswa()).count();
        if (tesCnt == 0) sb.append("║  (Belum ada data tes)                            ║\n");
        daftarTes.stream().filter(t -> t.getIdMahasiswa() == mhs.getIdMahasiswa()).forEach(t ->
            sb.append(String.format("║  %-48s║\n",
                String.format("%-6s Skor: %3d  Kondisi: %-8s %s",
                    t.getIdTes(), t.getSkor(), t.getKategoriKondisi(),
                    t.perluKonseling() ? "(⚠)" : "   "))));
        sb.append("╠══════════════════════════════════════════════════╣\n");
        sb.append("║  Riwayat Sesi Konseling:                         ║\n");
        long sesiCnt = daftarSesi.stream().filter(s -> s.getIdMahasiswa() == mhs.getIdMahasiswa()).count();
        if (sesiCnt == 0) sb.append("║  (Belum ada sesi konseling)                      ║\n");
        daftarSesi.stream().filter(s -> s.getIdMahasiswa() == mhs.getIdMahasiswa()).forEach(s -> {
            String nk = daftarKonselor.stream().filter(k -> k.getIdKonselor() == s.getIdKonselor())
                .map(Konselor::getNama).findFirst().orElse("?");
            sb.append(String.format("║  %-48s║\n", s.getIdKonseling() + " — " + nk));
            sb.append(String.format("║  Rek: %-44s║\n", trunc(s.getRekomendasi(), 44)));
        });
        sb.append("╚══════════════════════════════════════════════════╝\n");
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
        // Pending tes mental (hanya Menunggu)
        if (modelPendingTes != null) {
            modelPendingTes.setRowCount(0);
            for (String[] r : pendingTes)
                if ("Menunggu".equals(r[3]))
                    modelPendingTes.addRow(new Object[]{r[2], nmMhs(Integer.parseInt(r[0])),
                        trunc(r[1], 40), "Menunggu"});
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

        // Permintaan tes saya
        if (modelReqTes != null) {
            modelReqTes.setRowCount(0);
            for (String[] r : pendingTes)
                if (r[0].equals(String.valueOf(myId)))
                    modelReqTes.addRow(new Object[]{r[2], new Date().toString().substring(0,10), trunc(r[1], 32), r[3]});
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
            for (SesiKonseling s : daftarSesi)
                if (s.getIdMahasiswa() == myId && "Disetujui".equals(sesiStatus.get(s.getIdKonseling()))) {
                    // sudah dihandle dari pendingSesi loop
                }
        }
        // Kombo konselor di ajukan
        if (cbAjukanKonselor != null) {
            cbAjukanKonselor.removeAllItems();
            for (Konselor k : daftarKonselor) cbAjukanKonselor.addItem(k.getIdKonselor() + " - " + k.getNama());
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

    // ══════════════════════════════════════════════════════════
    //  SEED DATA
    // ══════════════════════════════════════════════════════════
    private void seedData() {
        // Load semua data dari MySQL ke list lokal
        daftarMahasiswa.addAll(db.getAllMahasiswa());
        daftarKonselor.addAll(db.getAllKonselor());
        daftarTes.addAll(db.getAllTesMental());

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
        ta.setFont(FNT_MONO);
        ta.setBackground(new Color(0x0D1117));
        ta.setForeground(new Color(0x98C379));
        ta.setCaretColor(new Color(0x98C379));
        ta.setBorder(new EmptyBorder(14, 16, 14, 16));
        return ta;
    }

    private JScrollPane darkScroll(JTextArea ta, String title) {
        JScrollPane sp = new JScrollPane(ta);
        sp.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(0x30363D), 1, true),
            " " + title + " ", TitledBorder.LEFT, TitledBorder.TOP, FNT_SMALL, TEXT_SEC));
        sp.getViewport().setBackground(new Color(0x0D1117));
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