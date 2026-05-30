package mentalhealth;

import java.awt.Desktop;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileWriter;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * LaporanPdfGenerator — Generate PDF laporan mental profesional
 *
 * Cara kerja:
 *   1. Data laporan dikirim dari AppGUI ke buildAndOpen()
 *   2. Class ini menulis script Python sementara ke temp file
 *   3. Eksekusi Python (reportlab) untuk generate PDF
 *   4. Buka PDF otomatis dengan default viewer
 *
 * Requirements:
 *   pip install reportlab
 */
public class LaporanPdfGenerator {

    // ── Entry point dipanggil dari AppGUI ─────────────────────
    public static void buildAndOpen(
            Mahasiswa   mhs,
            LaporanMental laporan,
            List<TesMental>     daftarTes,
            List<SesiKonseling> daftarSesi,
            List<Konselor>      daftarKonselor,
            String namaPsikolog) {

        try {
            // Buat nama file output
            String sdf = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String outputPath = System.getProperty("user.home") + File.separator
                + "LaporanMental_" + mhs.getIdMahasiswa() + "_" + sdf + ".pdf";

            // Filter data milik mahasiswa ini
            List<TesMental> tesMhs = daftarTes.stream()
                .filter(t -> t.getIdMahasiswa() == mhs.getIdMahasiswa())
                .collect(Collectors.toList());

            List<SesiKonseling> sesiMhs = daftarSesi.stream()
                .filter(s -> s.getIdMahasiswa() == mhs.getIdMahasiswa())
                .collect(Collectors.toList());

            // Tulis script Python ke temp file
            File script = File.createTempFile("laporan_pdf_", ".py");
            script.deleteOnExit();

            try (PrintWriter pw = new PrintWriter(new FileWriter(script))) {
                pw.println(buildPythonScript(
                    mhs, laporan, tesMhs, sesiMhs, daftarKonselor,
                    namaPsikolog, outputPath));
            }

            // Jalankan Python
            ProcessBuilder pb = new ProcessBuilder("python3", script.getAbsolutePath());
            pb.redirectErrorStream(true);
            Process proc = pb.start();

            // Baca output Python (untuk debug jika error)
            StringBuilder out = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(proc.getInputStream()))) {
                String line;
                while ((line = br.readLine()) != null) out.append(line).append('\n');
            }

            int exit = proc.waitFor();
            if (exit != 0) {
                // Coba python jika python3 tidak ada (Windows)
                pb = new ProcessBuilder("python", script.getAbsolutePath());
                pb.redirectErrorStream(true);
                proc = pb.start();
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(proc.getInputStream()))) {
                    String line;
                    while ((line = br.readLine()) != null) out.append(line).append('\n');
                }
                exit = proc.waitFor();
            }

            if (exit != 0) {
                throw new RuntimeException("Python error:\n" + out);
            }

            // Buka PDF dengan viewer default
            File pdf = new File(outputPath);
            if (pdf.exists() && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(pdf);
            }

            System.out.println("[PDF] Berhasil: " + outputPath);

        } catch (Exception e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null,
                "Gagal generate PDF!\n\nPastikan Python & reportlab terinstall:\n  pip install reportlab\n\nDetail: " + e.getMessage(),
                "Error PDF", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Bangun script Python sebagai String ───────────────────
    private static String buildPythonScript(
            Mahasiswa mhs,
            LaporanMental laporan,
            List<TesMental>     tesMhs,
            List<SesiKonseling> sesiMhs,
            List<Konselor>      daftarKonselor,
            String namaPsikolog,
            String outputPath) {

        String today = new SimpleDateFormat("dd MMMM yyyy", new Locale("id")).format(new Date());
        StringBuilder py = new StringBuilder();

        py.append("# -*- coding: utf-8 -*-\n");
        py.append("from reportlab.lib.pagesizes import A4\n");
        py.append("from reportlab.lib import colors\n");
        py.append("from reportlab.lib.units import mm\n");
        py.append("from reportlab.lib.styles import ParagraphStyle\n");
        py.append("from reportlab.lib.enums import TA_CENTER, TA_LEFT, TA_RIGHT, TA_JUSTIFY\n");
        py.append("from reportlab.platypus import (SimpleDocTemplate, Paragraph, Spacer, Table,\n");
        py.append("    TableStyle, HRFlowable)\n");
        py.append("from reportlab.lib.colors import HexColor\n");
        py.append("import datetime\n\n");

        // Palette
        py.append("C_DARK      = HexColor('#1E0E07')\n");
        py.append("C_ACCENT    = HexColor('#C0392B')\n");
        py.append("C_ACCENT_LT = HexColor('#FDF0EE')\n");
        py.append("C_SAGE      = HexColor('#4A7C59')\n");
        py.append("C_SAGE_LT   = HexColor('#E8F3EC')\n");
        py.append("C_NAVY      = HexColor('#2D4A6B')\n");
        py.append("C_NAVY_LT   = HexColor('#E8EFF6')\n");
        py.append("C_TEXT      = HexColor('#2C1810')\n");
        py.append("C_TEXT_SEC  = HexColor('#7D6B60')\n");
        py.append("C_BORDER    = HexColor('#E8DDD4')\n");
        py.append("C_BG        = HexColor('#FAF7F4')\n");
        py.append("C_WHITE     = colors.white\n");
        py.append("C_WARN      = HexColor('#D68910')\n");
        py.append("C_WARN_LT   = HexColor('#FEF9E7')\n");
        py.append("C_GREEN     = HexColor('#1D7A3A')\n");
        py.append("C_GREEN_LT  = HexColor('#DCFCE7')\n");
        py.append("C_RED       = HexColor('#C0392B')\n");
        py.append("C_RED_LT    = HexColor('#FEF0EE')\n");
        py.append("W, H = A4\n\n");

        // Helper kategori warna
        py.append("def get_kat_color(kat):\n");
        py.append("    if kat == 'Normal': return C_GREEN, C_GREEN_LT\n");
        py.append("    if kat == 'Ringan': return C_NAVY,  C_NAVY_LT\n");
        py.append("    if kat == 'Sedang': return C_WARN,  C_WARN_LT\n");
        py.append("    return C_RED, C_RED_LT\n\n");

        // Header/footer function
        py.append("def header_footer(c, doc):\n");
        py.append("    c.saveState()\n");
        py.append("    W_pg, H_pg = A4\n");
        py.append("    c.setFillColor(C_DARK)\n");
        py.append("    c.rect(0, H_pg-22*mm, W_pg, 22*mm, fill=1, stroke=0)\n");
        py.append("    c.setFillColor(HexColor('#E8705C'))\n");
        py.append("    c.setFont('Helvetica-Bold', 14)\n");
        py.append("    c.drawString(20*mm, H_pg-14*mm, '\\u2666')\n");
        py.append("    c.setFillColor(colors.white)\n");
        py.append("    c.setFont('Helvetica-Bold', 13)\n");
        py.append("    c.drawString(27*mm, H_pg-14*mm, 'MentalCare')\n");
        py.append("    c.setFont('Helvetica', 8)\n");
        py.append("    c.setFillColor(HexColor('#B8A89A'))\n");
        py.append("    c.drawString(27*mm, H_pg-20*mm, 'Sistem Manajemen Kesehatan Mental Mahasiswa')\n");
        py.append("    c.setFillColor(HexColor('#9A837A'))\n");
        py.append("    c.setFont('Helvetica', 8)\n");
        py.append("    c.drawRightString(W_pg-20*mm, H_pg-12*mm, 'ID: " + esc(laporan.getIdLaporan()) + "')\n");
        py.append("    c.drawRightString(W_pg-20*mm, H_pg-19*mm, '" + today + "')\n");
        py.append("    c.setFillColor(C_BORDER)\n");
        py.append("    c.rect(0, 0, W_pg, 14*mm, fill=1, stroke=0)\n");
        py.append("    c.setFillColor(C_TEXT_SEC)\n");
        py.append("    c.setFont('Helvetica', 7.5)\n");
        py.append("    c.drawString(20*mm, 5*mm, 'MentalCare v5.0 \\u2014 PBO ITENAS 2026 \\u2014 Dokumen Rahasia')\n");
        py.append("    c.drawRightString(W_pg-20*mm, 5*mm, f'Halaman {doc.page} \\u2014 " + esc(mhs.getNama()) + "')\n");
        py.append("    c.restoreState()\n\n");

        // Build story
        py.append("doc = SimpleDocTemplate(r'" + outputPath.replace("\\", "\\\\") + "',\n");
        py.append("    pagesize=A4, leftMargin=20*mm, rightMargin=20*mm,\n");
        py.append("    topMargin=28*mm, bottomMargin=20*mm)\n\n");
        py.append("story = []\n\n");

        // Judul
        py.append("story.append(Spacer(1, 4*mm))\n");
        py.append("story.append(Paragraph('<font color=\"#C0392B\"><b>LAPORAN KESEHATAN MENTAL MAHASISWA</b></font>',\n");
        py.append("    ParagraphStyle('t', fontSize=18, alignment=TA_CENTER, fontName='Helvetica-Bold',\n");
        py.append("    spaceAfter=2*mm, textColor=C_ACCENT)))\n");
        py.append("story.append(Paragraph('Dokumen Resmi \\u2014 Dikeluarkan oleh Psikolog MentalCare',\n");
        py.append("    ParagraphStyle('s', fontSize=9, alignment=TA_CENTER, textColor=C_TEXT_SEC,\n");
        py.append("    fontName='Helvetica', spaceAfter=6*mm)))\n");
        py.append("story.append(HRFlowable(width='100%', thickness=2, color=C_ACCENT, spaceAfter=6*mm))\n\n");

        // Info mahasiswa
        py.append("story.append(Paragraph('\\u25c8  Informasi Mahasiswa',\n");
        py.append("    ParagraphStyle('sec', fontSize=11, fontName='Helvetica-Bold', textColor=C_DARK, spaceAfter=3*mm)))\n");
        py.append("info_data = [\n");
        py.append("    ['Nama Lengkap', '" + esc(mhs.getNama()) + "', 'ID Laporan', '" + esc(laporan.getIdLaporan()) + "'],\n");
        py.append("    ['ID Mahasiswa', '" + mhs.getIdMahasiswa() + "', 'Tanggal', '" + today + "'],\n");
        py.append("    ['Jurusan', '" + esc(mhs.getJurusan()) + "', 'Psikolog', '" + esc(namaPsikolog) + "'],\n");
        py.append("    ['Kontak', '" + esc(mhs.getKontak() != null ? mhs.getKontak() : "-") + "', 'Institusi', 'ITENAS Bandung'],\n");
        py.append("]\n");
        py.append("info_t = Table(info_data, colWidths=[35*mm,65*mm,35*mm,55*mm])\n");
        py.append("info_t.setStyle(TableStyle([\n");
        py.append("    ('BACKGROUND',(0,0),(-1,-1),C_BG),\n");
        py.append("    ('BACKGROUND',(0,0),(0,-1),HexColor('#F0E8E0')),\n");
        py.append("    ('BACKGROUND',(2,0),(2,-1),HexColor('#F0E8E0')),\n");
        py.append("    ('TEXTCOLOR',(0,0),(0,-1),C_TEXT_SEC),('TEXTCOLOR',(2,0),(2,-1),C_TEXT_SEC),\n");
        py.append("    ('FONTNAME',(0,0),(0,-1),'Helvetica-Bold'),('FONTNAME',(2,0),(2,-1),'Helvetica-Bold'),\n");
        py.append("    ('FONTNAME',(1,0),(1,-1),'Helvetica'),('FONTNAME',(3,0),(3,-1),'Helvetica'),\n");
        py.append("    ('FONTSIZE',(0,0),(-1,-1),9),('PADDING',(0,0),(-1,-1),6),\n");
        py.append("    ('GRID',(0,0),(-1,-1),0.5,C_BORDER),('VALIGN',(0,0),(-1,-1),'MIDDLE'),\n");
        py.append("]))\n");
        py.append("story.append(info_t)\nstory.append(Spacer(1,6*mm))\n\n");

        // Ringkasan
        String rks = laporan.getRingkasanKondisi() != null ? laporan.getRingkasanKondisi() : "-";
        py.append("story.append(Paragraph('\\u25c8  Ringkasan Kondisi',\n");
        py.append("    ParagraphStyle('sec',fontSize=11,fontName='Helvetica-Bold',textColor=C_DARK,spaceAfter=3*mm)))\n");
        py.append("rks_t = Table([[Paragraph('" + esc(rks) + "',\n");
        py.append("    ParagraphStyle('b',fontSize=10,fontName='Helvetica',textColor=C_TEXT,leading=16,alignment=TA_JUSTIFY))]],\n");
        py.append("    colWidths=[190*mm])\n");
        py.append("rks_t.setStyle(TableStyle([('BACKGROUND',(0,0),(-1,-1),C_ACCENT_LT),\n");
        py.append("    ('BOX',(0,0),(-1,-1),1,C_ACCENT),\n");
        py.append("    ('LEFTPADDING',(0,0),(-1,-1),12),('RIGHTPADDING',(0,0),(-1,-1),12),\n");
        py.append("    ('TOPPADDING',(0,0),(-1,-1),10),('BOTTOMPADDING',(0,0),(-1,-1),10)]))\n");
        py.append("story.append(rks_t)\nstory.append(Spacer(1,6*mm))\n\n");

        // Tabel tes mental
        py.append("story.append(Paragraph('\\u25c8  Riwayat Tes Mental',\n");
        py.append("    ParagraphStyle('sec',fontSize=11,fontName='Helvetica-Bold',textColor=C_DARK,spaceAfter=3*mm)))\n");

        if (!tesMhs.isEmpty()) {
            py.append("tes_rows = [['ID Tes','Tanggal','Skor','Kategori Kondisi','Perlu Konseling?']]\n");
            SimpleDateFormat sdf2 = new SimpleDateFormat("dd MMM yyyy");
            for (TesMental t : tesMhs) {
                String tgl  = t.getTanggalTes() != null ? sdf2.format(t.getTanggalTes()) : "-";
                String kat  = t.getKategoriKondisi() != null ? t.getKategoriKondisi() : "-";
                String pK   = t.perluKonseling() ? "\\u26a0 Ya" : "Tidak";
                String fgHex = kat.equals("Normal") ? "1D7A3A"
                             : kat.equals("Ringan") ? "2D4A6B"
                             : kat.equals("Sedang") ? "D68910" : "C0392B";
                py.append("tes_rows.append(['" + esc(t.getIdTes()) + "','" + tgl + "'," + t.getSkor()
                    + ",Paragraph('<font color=\"#" + fgHex + "\"><b>" + kat + "</b></font>',"
                    + "ParagraphStyle('b',fontSize=9,alignment=TA_CENTER,fontName='Helvetica-Bold')),"
                    + "'" + pK + "'])\n");
            }
            py.append("tes_t = Table(tes_rows, colWidths=[20*mm,35*mm,18*mm,50*mm,40*mm], repeatRows=1)\n");
            py.append("tes_style = [\n");
            py.append("    ('BACKGROUND',(0,0),(-1,0),C_DARK),('TEXTCOLOR',(0,0),(-1,0),C_WHITE),\n");
            py.append("    ('FONTNAME',(0,0),(-1,0),'Helvetica-Bold'),('FONTSIZE',(0,0),(-1,0),9),\n");
            py.append("    ('ALIGN',(0,0),(-1,0),'CENTER'),('PADDING',(0,0),(-1,0),8),\n");
            py.append("    ('FONTNAME',(0,1),(-1,-1),'Helvetica'),('FONTSIZE',(0,1),(-1,-1),9),\n");
            py.append("    ('ALIGN',(2,1),(4,-1),'CENTER'),('PADDING',(0,1),(-1,-1),7),\n");
            py.append("    ('GRID',(0,0),(-1,-1),0.4,C_BORDER),\n");
            py.append("    ('ROWBACKGROUNDS',(0,1),(-1,-1),[C_WHITE,C_BG]),\n");
            py.append("    ('VALIGN',(0,0),(-1,-1),'MIDDLE'),\n");
            py.append("]\n");
            // Warnai baris perlu konseling
            for (int i = 0; i < tesMhs.size(); i++) {
                if (tesMhs.get(i).perluKonseling()) {
                    py.append("tes_style.append(('TEXTCOLOR',(" + 4 + "," + (i+1) + "),(" + 4 + "," + (i+1) + "),C_RED))\n");
                    py.append("tes_style.append(('FONTNAME',(" + 4 + "," + (i+1) + "),(" + 4 + "," + (i+1) + "),'Helvetica-Bold'))\n");
                }
            }
            py.append("tes_t.setStyle(TableStyle(tes_style))\n");
            py.append("story.append(tes_t)\n");
        } else {
            py.append("story.append(Paragraph('Belum ada data tes mental.',\n");
            py.append("    ParagraphStyle('e',fontSize=9,textColor=C_TEXT_SEC,fontName='Helvetica')))\n");
        }
        py.append("story.append(Spacer(1,6*mm))\n\n");

        // Tabel sesi
        py.append("story.append(Paragraph('\\u25c8  Riwayat Sesi Konseling',\n");
        py.append("    ParagraphStyle('sec',fontSize=11,fontName='Helvetica-Bold',textColor=C_DARK,spaceAfter=3*mm)))\n");

        if (!sesiMhs.isEmpty()) {
            py.append("sesi_rows = [['ID Sesi','Tanggal','Psikolog/Konselor','Catatan','Rekomendasi']]\n");
            SimpleDateFormat sdf3 = new SimpleDateFormat("dd MMM yyyy");
            for (SesiKonseling s : sesiMhs) {
                String tgl  = s.getTanggal() != null ? sdf3.format(s.getTanggal()) : "-";
                String kNama = daftarKonselor.stream()
                    .filter(k -> k.getIdKonselor() == s.getIdKonselor())
                    .map(Konselor::getNama).findFirst().orElse("?");
                String cat = s.getCatatan() != null ? s.getCatatan() : "-";
                String rek = s.getRekomendasi() != null ? s.getRekomendasi() : "-";
                py.append("sesi_rows.append(['" + esc(s.getIdKonseling()) + "','" + tgl + "','"
                    + esc(kNama) + "',"
                    + "Paragraph('" + esc(trunc(cat, 100)) + "',"
                    + "ParagraphStyle('c',fontSize=8,fontName='Helvetica',leading=12)),"
                    + "Paragraph('" + esc(trunc(rek, 100)) + "',"
                    + "ParagraphStyle('c',fontSize=8,fontName='Helvetica',leading=12))])\n");
            }
            py.append("sesi_t = Table(sesi_rows,colWidths=[18*mm,28*mm,38*mm,50*mm,56*mm],repeatRows=1)\n");
            py.append("sesi_t.setStyle(TableStyle([\n");
            py.append("    ('BACKGROUND',(0,0),(-1,0),C_SAGE),('TEXTCOLOR',(0,0),(-1,0),C_WHITE),\n");
            py.append("    ('FONTNAME',(0,0),(-1,0),'Helvetica-Bold'),('FONTSIZE',(0,0),(-1,0),9),\n");
            py.append("    ('ALIGN',(0,0),(-1,0),'CENTER'),('PADDING',(0,0),(-1,0),8),\n");
            py.append("    ('FONTNAME',(0,1),(-1,-1),'Helvetica'),('FONTSIZE',(0,1),(-1,-1),8.5),\n");
            py.append("    ('PADDING',(0,1),(-1,-1),7),('GRID',(0,0),(-1,-1),0.4,C_BORDER),\n");
            py.append("    ('ROWBACKGROUNDS',(0,1),(-1,-1),[C_WHITE,C_SAGE_LT]),\n");
            py.append("    ('VALIGN',(0,0),(-1,-1),'TOP'),\n");
            py.append("]))\n");
            py.append("story.append(sesi_t)\n");
        } else {
            py.append("story.append(Paragraph('Belum ada sesi konseling.',\n");
            py.append("    ParagraphStyle('e',fontSize=9,textColor=C_TEXT_SEC,fontName='Helvetica')))\n");
        }
        py.append("story.append(Spacer(1,6*mm))\n\n");

        // Kesimpulan
        py.append("story.append(HRFlowable(width='100%',thickness=1,color=C_BORDER,spaceAfter=4*mm))\n");
        py.append("story.append(Paragraph('\\u25c8  Kesimpulan & Rekomendasi Psikolog',\n");
        py.append("    ParagraphStyle('sec',fontSize=11,fontName='Helvetica-Bold',textColor=C_DARK,spaceAfter=3*mm)))\n");

        String kesText = rks;
        if (!tesMhs.isEmpty()) {
            double avg = tesMhs.stream().mapToInt(TesMental::getSkor).average().orElse(0);
            String lastKat = tesMhs.get(tesMhs.size()-1).getKategoriKondisi();
            kesText = String.format(
                "Berdasarkan %d kali tes mental, rata-rata skor adalah <b>%.1f</b> "
                + "dengan kondisi terkini: <b>%s</b>. Total sesi konseling: <b>%d</b> sesi. %s",
                tesMhs.size(), avg, lastKat, sesiMhs.size(), rks);
        }
        py.append("kes_t = Table([[Paragraph('" + esc(kesText) + "',\n");
        py.append("    ParagraphStyle('k',fontSize=10,fontName='Helvetica',textColor=C_TEXT,leading=16,alignment=TA_JUSTIFY))]],\n");
        py.append("    colWidths=[190*mm])\n");
        py.append("kes_t.setStyle(TableStyle([('BACKGROUND',(0,0),(-1,-1),C_SAGE_LT),\n");
        py.append("    ('BOX',(0,0),(-1,-1),1,C_SAGE),\n");
        py.append("    ('LEFTPADDING',(0,0),(-1,-1),12),('RIGHTPADDING',(0,0),(-1,-1),12),\n");
        py.append("    ('TOPPADDING',(0,0),(-1,-1),10),('BOTTOMPADDING',(0,0),(-1,-1),10)]))\n");
        py.append("story.append(kes_t)\nstory.append(Spacer(1,10*mm))\n\n");

        // Tanda tangan
        py.append("ttd_t = Table([[\n");
        py.append("    Paragraph('Mahasiswa\\n\\n\\n\\n\\n_______________________\\n" + esc(mhs.getNama()) + "',\n");
        py.append("        ParagraphStyle('ttd',fontSize=9,fontName='Helvetica',alignment=TA_CENTER,textColor=C_TEXT,leading=14)),\n");
        py.append("    '',\n");
        py.append("    Paragraph('Psikolog/Konselor\\n\\n\\n\\n\\n_______________________\\n" + esc(namaPsikolog) + "',\n");
        py.append("        ParagraphStyle('ttd',fontSize=9,fontName='Helvetica',alignment=TA_CENTER,textColor=C_TEXT,leading=14)),\n");
        py.append("]], colWidths=[70*mm,50*mm,70*mm])\n");
        py.append("ttd_t.setStyle(TableStyle([('ALIGN',(0,0),(-1,-1),'CENTER'),('VALIGN',(0,0),(-1,-1),'BOTTOM'),('TOPPADDING',(0,0),(-1,-1),6)]))\n");
        py.append("story.append(ttd_t)\n\n");

        py.append("doc.build(story, onFirstPage=header_footer, onLaterPages=header_footer)\n");
        py.append("print('OK: " + outputPath.replace("\\", "\\\\") + "')\n");

        return py.toString();
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\n", "\\n")
                .replace("\r", "");
    }

    private static String trunc(String s, int n) {
        if (s == null) return "";
        return s.length() > n ? s.substring(0, n) + "..." : s;
    }
}