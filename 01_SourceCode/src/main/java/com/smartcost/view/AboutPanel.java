/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.view;

import java.awt.*;
import java.net.URL;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class AboutPanel extends JPanel {

    private static final Color COLOR_NAVY = new Color(19, 78, 120);
    private static final Color COLOR_TEAL = new Color(20, 143, 154);
    private static final Color COLOR_GOLD = new Color(217, 155, 38);
    private static final Color BG_SOFT = new Color(244, 247, 250);
    private static final Color BG_STEP = new Color(248, 251, 253);
    private static final Color BORDER_SOFT = new Color(220, 228, 236);
    private static final Color TEXT_DARK = new Color(22, 36, 52);
    private static final Color TEXT_MUTED = new Color(92, 108, 124);

    public AboutPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(BG_SOFT);
        setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel headerPanel = new JPanel(new BorderLayout(0, 4));
        headerPanel.setOpaque(false);

        JLabel lblHeader = new JLabel("Tentang Aplikasi & Panduan Penggunaan");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 21));
        lblHeader.setForeground(TEXT_DARK);

        JLabel lblSubHeader = new JLabel("Kenali fungsi utama SmartCost dan alur kerja praktis untuk analisis biaya serta profitabilitas UMKM");
        lblSubHeader.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubHeader.setForeground(TEXT_MUTED);

        headerPanel.add(lblHeader, BorderLayout.NORTH);
        headerPanel.add(lblSubHeader, BorderLayout.SOUTH);

        JPanel gridUtama = new JPanel(new GridLayout(1, 2, 18, 0));
        gridUtama.setOpaque(false);
        gridUtama.add(buatKartuTentang());
        gridUtama.add(buatKartuPanduan());

        add(headerPanel, BorderLayout.NORTH);
        add(gridUtama, BorderLayout.CENTER);
    }

    private JPanel buatKartuTentang() {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_SOFT, 1),
                        BorderFactory.createMatteBorder(4, 0, 0, 0, COLOR_NAVY)
                ),
                new EmptyBorder(20, 22, 20, 22)
        ));

        // Bagian Brand & Logo
        JPanel brandBox = new JPanel(new BorderLayout(12, 0));
        brandBox.setBackground(new Color(246, 249, 252));
        brandBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 234, 242), 1),
                new EmptyBorder(12, 14, 12, 14)
        ));

        Icon logoIcon = muatLogo(46, 46);
        if (logoIcon != null) {
            JLabel lblLogo = new JLabel(logoIcon);
            lblLogo.setVerticalAlignment(SwingConstants.CENTER);
            brandBox.add(lblLogo, BorderLayout.WEST);
        }

        JPanel titleCol = new JPanel();
        titleCol.setLayout(new BoxLayout(titleCol, BoxLayout.Y_AXIS));
        titleCol.setOpaque(false);

        JLabel lblNama = new JLabel("SMARTCOST");
        lblNama.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblNama.setForeground(COLOR_NAVY);

        JLabel lblTagline = new JLabel("Sistem Analisis HPP & Profitabilitas UMKM");
        lblTagline.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTagline.setForeground(TEXT_MUTED);

        JLabel lblBadge = new JLabel("Desktop Edition • Cost & Pricing Analytics");
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblBadge.setForeground(COLOR_TEAL);

        titleCol.add(lblNama);
        titleCol.add(Box.createVerticalStrut(2));
        titleCol.add(lblTagline);
        titleCol.add(Box.createVerticalStrut(6));
        titleCol.add(lblBadge);
        brandBox.add(titleCol, BorderLayout.CENTER);

        // Ringkasan + Daftar Fitur
        JPanel bodyPanel = new JPanel();
        bodyPanel.setLayout(new BoxLayout(bodyPanel, BoxLayout.Y_AXIS));
        bodyPanel.setOpaque(false);

        JLabel lblDeskripsi = buatTeksMultiBaris(
                "SmartCost membantu pelaku usaha menyusun perhitungan Harga Pokok Produksi (HPP) "
                + "secara terstruktur, menentukan rekomendasi harga jual, menghitung titik impas (BEP), "
                + "serta menguji skenario kenaikan biaya sebelum mengambil keputusan bisnis.",
                13,
                TEXT_DARK
        );
        lblDeskripsi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblFiturJudul = new JLabel("FITUR UNGGULAN");
        lblFiturJudul.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblFiturJudul.setForeground(COLOR_NAVY);
        lblFiturJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        bodyPanel.add(lblDeskripsi);
        bodyPanel.add(Box.createVerticalStrut(16));
        bodyPanel.add(lblFiturJudul);
        bodyPanel.add(Box.createVerticalStrut(10));

        bodyPanel.add(buatItemFitur(COLOR_NAVY, "Dashboard Profitabilitas",
                "Pantau ringkasan produk, simulasi, rata-rata margin, BEP, dan grafik produksi."));
        bodyPanel.add(Box.createVerticalStrut(8));
        bodyPanel.add(buatItemFitur(COLOR_TEAL, "Manajemen Master Data",
                "Kelola data produk, bahan baku, tenaga kerja, serta komponen biaya tetap dan variabel."));
        bodyPanel.add(Box.createVerticalStrut(8));
        bodyPanel.add(buatItemFitur(COLOR_GOLD, "Pencatatan Biaya & HPP",
                "Catat biaya per periode (YYYY-MM) dan hitung total biaya serta HPP per unit."));
        bodyPanel.add(Box.createVerticalStrut(8));
        bodyPanel.add(buatItemFitur(COLOR_NAVY, "Smart Feature & Simulasi",
                "Bandingkan kondisi normal dan simulasi kenaikan biaya beserta target laba."));
        bodyPanel.add(Box.createVerticalStrut(8));
        bodyPanel.add(buatItemFitur(COLOR_TEAL, "Laporan & Excel (.xlsx)",
                "Lihat riwayat simulasi, ekspor laporan ke Excel, dan impor master produk."));

        card.add(brandBox, BorderLayout.NORTH);
        card.add(bodyPanel, BorderLayout.CENTER);

        return card;
    }

    private JPanel buatItemFitur(Color dotColor, String judul, String keterangan) {
        JPanel row = new JPanel(new BorderLayout(10, 2));
        row.setBackground(BG_STEP);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 236, 242), 1),
                new EmptyBorder(8, 12, 8, 12)
        ));

        JPanel dotWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 3));
        dotWrap.setOpaque(false);
        JLabel dot = new JLabel("●");
        dot.setFont(new Font("Segoe UI", Font.BOLD, 11));
        dot.setForeground(dotColor);
        dotWrap.add(dot);

        JPanel textCol = new JPanel();
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        textCol.setOpaque(false);

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblJudul.setForeground(TEXT_DARK);

        JLabel lblKet = new JLabel(keterangan);
        lblKet.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblKet.setForeground(TEXT_MUTED);

        textCol.add(lblJudul);
        textCol.add(lblKet);

        row.add(dotWrap, BorderLayout.WEST);
        row.add(textCol, BorderLayout.CENTER);

        return row;
    }

    private JPanel buatKartuPanduan() {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_SOFT, 1),
                        BorderFactory.createMatteBorder(4, 0, 0, 0, COLOR_TEAL)
                ),
                new EmptyBorder(20, 22, 20, 22)
        ));

        JPanel topHeader = new JPanel();
        topHeader.setLayout(new BoxLayout(topHeader, BoxLayout.Y_AXIS));
        topHeader.setOpaque(false);

        JLabel lblTitle = new JLabel("Cara Menggunakan Aplikasi");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitle.setForeground(COLOR_TEAL);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Ikuti 4 langkah berurutan berikut agar perhitungan akurat:");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(TEXT_MUTED);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        topHeader.add(lblTitle);
        topHeader.add(Box.createVerticalStrut(3));
        topHeader.add(lblSub);

        JPanel stepsCol = new JPanel();
        stepsCol.setLayout(new BoxLayout(stepsCol, BoxLayout.Y_AXIS));
        stepsCol.setOpaque(false);

        stepsCol.add(buatLangkah("01", COLOR_NAVY, "Siapkan Master Data",
                "Buka menu Master Data, lalu input data Produk, Bahan Baku, Tenaga Kerja, dan Komponen Biaya (TETAP atau VARIABEL)."));
        stepsCol.add(Box.createVerticalStrut(10));
        stepsCol.add(buatLangkah("02", COLOR_TEAL, "Catat Biaya & Hitung HPP",
                "Masuk ke Catat Biaya & HPP, pilih produk dan periode (YYYY-MM), masukkan nominal biaya, lalu klik Hitung HPP Sekarang."));
        stepsCol.add(Box.createVerticalStrut(10));
        stepsCol.add(buatLangkah("03", COLOR_GOLD, "Jalankan Simulasi Harga & BEP",
                "Buka Smart Feature & Simulasi, pilih strategi (MARKUP atau TARGET_MARGIN), atur target laba serta kenaikan biaya, lalu simpan ke riwayat."));
        stepsCol.add(Box.createVerticalStrut(10));
        stepsCol.add(buatLangkah("04", COLOR_NAVY, "Pantau Dashboard & Kelola Laporan",
                "Cek grafik di Dashboard, atau buka Laporan & Excel untuk memfilter riwayat, ekspor ke .xlsx, maupun impor master produk."));

        JPanel tipBox = new JPanel(new BorderLayout(8, 0));
        tipBox.setBackground(new Color(240, 249, 250));
        tipBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(186, 224, 228), 1),
                new EmptyBorder(10, 12, 10, 12)
        ));

        JLabel lblTipIcon = new JLabel("Tips:");
        lblTipIcon.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTipIcon.setForeground(COLOR_TEAL);

        JLabel lblTipText = buatTeksMultiBaris(
                "Pastikan periode (format YYYY-MM) pada pencatatan biaya sama dengan periode yang dipilih saat menjalankan simulasi.",
                11,
                TEXT_DARK
        );

        tipBox.add(lblTipIcon, BorderLayout.WEST);
        tipBox.add(lblTipText, BorderLayout.CENTER);

        card.add(topHeader, BorderLayout.NORTH);
        card.add(stepsCol, BorderLayout.CENTER);
        card.add(tipBox, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buatLangkah(String nomor, Color badgeColor, String judul, String deskripsi) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setBackground(BG_STEP);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(228, 235, 242), 1),
                new EmptyBorder(10, 12, 10, 12)
        ));

        JLabel lblNo = new JLabel(nomor, SwingConstants.CENTER);
        lblNo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblNo.setForeground(Color.WHITE);
        lblNo.setOpaque(true);
        lblNo.setBackground(badgeColor);
        lblNo.setPreferredSize(new Dimension(34, 34));

        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 2));
        badgeWrap.setOpaque(false);
        badgeWrap.add(lblNo);

        JPanel textCol = new JPanel();
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        textCol.setOpaque(false);

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblJudul.setForeground(TEXT_DARK);
        lblJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDesc = buatTeksMultiBaris(deskripsi, 12, TEXT_MUTED);
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        textCol.add(lblJudul);
        textCol.add(Box.createVerticalStrut(2));
        textCol.add(lblDesc);

        row.add(badgeWrap, BorderLayout.WEST);
        row.add(textCol, BorderLayout.CENTER);

        return row;
    }

    private JLabel buatTeksMultiBaris(String teks, int ukuranFont, Color warna) {
        String html = "<html><body style='width: 360px; line-height: 1.35;'>" + teks + "</body></html>";
        JLabel label = new JLabel(html);
        label.setFont(new Font("Segoe UI", Font.PLAIN, ukuranFont));
        label.setForeground(warna);
        return label;
    }

    private Icon muatLogo(int width, int height) {
        URL iconUrl = getClass().getResource("/images/SmartCost.png");
        if (iconUrl == null) {
            return null;
        }
        Image scaled = new ImageIcon(iconUrl).getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }
}

