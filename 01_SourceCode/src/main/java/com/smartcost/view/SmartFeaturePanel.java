/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.view;

import com.smartcost.dao.BiayaDAO;
import com.smartcost.dao.KomponenBiayaDAO;
import com.smartcost.dao.ProdukDAO;
import com.smartcost.model.Biaya;
import com.smartcost.model.BiayaTetap;
import com.smartcost.model.BiayaVariabel;
import com.smartcost.model.HasilAnalisis;
import com.smartcost.model.KomponenBiaya;
import com.smartcost.model.PencatatanBiaya;
import com.smartcost.model.Produk;
import com.smartcost.model.User;
import com.smartcost.service.AnalisisService;
import com.smartcost.strategi.MarkupStrategi;
import com.smartcost.strategi.StrategiHarga;
import com.smartcost.strategi.TargetMarginStrategi;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class SmartFeaturePanel extends JPanel {

    private static final Color COLOR_NAVY = new Color(19, 78, 120);
    private static final Color COLOR_TEAL = new Color(20, 143, 154);
    private static final Color COLOR_GOLD = new Color(217, 155, 38);
    private static final Color BG_SOFT = new Color(244, 247, 250);
    private static final Color BORDER_SOFT = new Color(220, 228, 236);
    private static final Color TEXT_DARK = new Color(22, 36, 52);

    private final Component parentDialogOwner;
    private final User currentUser;
    private final ProdukDAO produkDAO = new ProdukDAO();
    private final KomponenBiayaDAO komponenDAO = new KomponenBiayaDAO();
    private final BiayaDAO biayaDAO = new BiayaDAO();
    private final AnalisisService analisisService = new AnalisisService();
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private final Map<Integer, KomponenBiaya> mapKomponen = new HashMap<>();

    private final JComboBox<ProdukItem> cmbProduk = new JComboBox<>();
    private final JTextField txtPeriode = new JTextField(LocalDate.now().toString().substring(0, 7));
    private final JComboBox<String> cmbStrategi = new JComboBox<>(new String[]{"MARKUP", "TARGET_MARGIN"});
    private final JTextField txtPersenStrategi = new JTextField("30");
    private final JTextField txtTargetLaba = new JTextField("2000000");
    private final JTextField txtKenaikanBiaya = new JTextField("15");

    private final JLabel lblNormalHPP = new JLabel("-");
    private final JLabel lblNormalHarga = new JLabel("-");
    private final JLabel lblNormalMargin = new JLabel("-");
    private final JLabel lblNormalBEP = new JLabel("-");
    private final JLabel lblNormalQMin = new JLabel("-");

    private final JLabel lblSimHPP = new JLabel("-");
    private final JLabel lblSimHarga = new JLabel("-");
    private final JLabel lblSimMargin = new JLabel("-");
    private final JLabel lblSimBEP = new JLabel("-");
    private final JLabel lblSimQMin = new JLabel("-");
    private HasilAnalisis hasilTerakhir;

    public SmartFeaturePanel(Component parentDialogOwner, User currentUser) {
        this.parentDialogOwner = parentDialogOwner;
        this.currentUser = currentUser;

        setLayout(new BorderLayout(12, 12));
        setBackground(BG_SOFT);
        setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblHeader = new JLabel("Smart Feature: Rekomendasi Harga, BEP, Target Penjualan & Simulasi Kenaikan Biaya");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblHeader.setForeground(TEXT_DARK);

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 10, 8));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT, 1),
                new EmptyBorder(12, 14, 12, 14)
        ));

        JButton btnAnalisis = new JButton("Jalankan Analisis & Simulasi");
        gayaTombol(btnAnalisis, COLOR_NAVY);
        btnAnalisis.addActionListener(e -> jalankanAnalisis());

        JButton btnSimpanSimulasi = new JButton("Simpan Hasil ke Riwayat");
        gayaTombol(btnSimpanSimulasi, COLOR_TEAL);
        btnSimpanSimulasi.addActionListener(e -> simpanKeRiwayat());

        formPanel.add(buatField("Produk:", cmbProduk));
        formPanel.add(buatField("Periode Biaya (YYYY-MM):", txtPeriode));
        formPanel.add(buatField("Strategi Penetapan Harga:", cmbStrategi));
        formPanel.add(buatField("Persen Markup / Margin (%):", txtPersenStrategi));
        formPanel.add(buatField("Target Laba (Rp):", txtTargetLaba));
        formPanel.add(buatField("Simulasi Biaya Naik (%):", txtKenaikanBiaya));
        formPanel.add(btnAnalisis);
        formPanel.add(btnSimpanSimulasi);

        JPanel comparePanel = new JPanel(new GridLayout(1, 2, 15, 0));
        comparePanel.setOpaque(false);
        comparePanel.add(buatKartuAnalisis("Kondisi Normal (Saat Ini)", COLOR_NAVY,
                lblNormalHPP, lblNormalHarga, lblNormalMargin, lblNormalBEP, lblNormalQMin));
        comparePanel.add(buatKartuAnalisis("Simulasi What-If (Kenaikan Biaya)", COLOR_GOLD,
                lblSimHPP, lblSimHarga, lblSimMargin, lblSimBEP, lblSimQMin));

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(lblHeader, BorderLayout.NORTH);
        top.add(formPanel, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(comparePanel, BorderLayout.CENTER);
    }

    private void gayaTombol(JButton btn, Color warna) {
        btn.setBackground(warna);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private JPanel buatKartuAnalisis(String judul, Color aksen, JLabel hpp, JLabel harga, JLabel margin, JLabel bep, JLabel qmin) {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_SOFT, 1),
                        BorderFactory.createMatteBorder(4, 0, 0, 0, aksen)
                ),
                new EmptyBorder(18, 20, 18, 20)
        ));

        JLabel title = new JLabel(judul);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(aksen);

        JPanel grid = new JPanel(new GridLayout(5, 2, 12, 14));
        grid.setOpaque(false);
        grid.add(new JLabel("HPP per Unit:")); grid.add(bold(hpp));
        grid.add(new JLabel("Rekomendasi Harga Jual:")); grid.add(bold(harga));
        grid.add(new JLabel("Margin Keuntungan:")); grid.add(bold(margin));
        grid.add(new JLabel("Titik Impas (BEP):")); grid.add(bold(bep));
        grid.add(new JLabel("Target Penjualan Minimal:")); grid.add(bold(qmin));

        card.add(title, BorderLayout.NORTH);
        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private JLabel bold(JLabel l) {
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return l;
    }

    private JPanel buatField(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        p.add(lbl, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    public void muatProduk() {
        try {
            ProdukItem selectedBefore = (ProdukItem) cmbProduk.getSelectedItem();
            cmbProduk.removeAllItems();
            for (Produk p : produkDAO.ambilSemua()) {
                ProdukItem item = new ProdukItem(p);
                cmbProduk.addItem(item);
                if (selectedBefore != null && selectedBefore.produk.getId() == p.getId()) {
                    cmbProduk.setSelectedItem(item);
                }
            }
            mapKomponen.clear();
            for (KomponenBiaya kb : komponenDAO.ambilSemua()) {
                mapKomponen.put(kb.getId(), kb);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parentDialogOwner, "Gagal memuat produk: " + ex.getMessage());
        }
    }

    private List<Biaya> ambilDaftarBiayaProduk(Produk p) throws Exception {
        List<PencatatanBiaya> list = biayaDAO.ambilByProdukDanPeriode(p.getId(), txtPeriode.getText().trim());
        int vol = Math.max(1, p.getVolumeBulanan());
        List<Biaya> daftar = new ArrayList<>();
        for (PencatatanBiaya pb : list) {
            double val = pb.getNominal().doubleValue();
            KomponenBiaya kb = mapKomponen.get(pb.getKomponenId());
            String jenis = (kb != null) ? kb.getJenis() : "VARIABEL";
            String nama = (kb != null) ? kb.getNama() : "Komponen #" + pb.getKomponenId();

            if ("TETAP".equalsIgnoreCase(jenis)) {
                daftar.add(new BiayaTetap(nama, val));
            } else {
                daftar.add(new BiayaVariabel(nama, val / vol));
            }
        }
        return daftar;
    }

    private void jalankanAnalisis() {
        ProdukItem item = (ProdukItem) cmbProduk.getSelectedItem();
        if (item == null) return;
        try {
            List<Biaya> daftarBiaya = ambilDaftarBiayaProduk(item.produk);
            if (daftarBiaya.isEmpty()) {
                JOptionPane.showMessageDialog(parentDialogOwner, "Belum ada catatan biaya untuk produk & periode ini. Catat di menu Catat Biaya & HPP dulu!");
                return;
            }

            int vol = item.produk.getVolumeBulanan();
            double persen = Double.parseDouble(txtPersenStrategi.getText().trim());
            double targetLaba = Double.parseDouble(txtTargetLaba.getText().trim());
            double naikPersen = Double.parseDouble(txtKenaikanBiaya.getText().trim());

            StrategiHarga strategi = "MARKUP".equals(cmbStrategi.getSelectedItem())
                    ? new MarkupStrategi() : new TargetMarginStrategi();

            hasilTerakhir = analisisService.analisisLengkap(daftarBiaya, vol, strategi, persen, targetLaba);
            HasilAnalisis simulasi = analisisService.simulasiKenaikanBiaya(daftarBiaya, vol, strategi, persen, targetLaba, naikPersen);

            lblNormalHPP.setText(rupiah.format(hasilTerakhir.getHpp()));
            lblNormalHarga.setText(rupiah.format(hasilTerakhir.getHarga()));
            lblNormalMargin.setText(String.format("%.2f%%", hasilTerakhir.getMargin()));
            lblNormalBEP.setText(hasilTerakhir.getBepUnit() + " Unit (" + rupiah.format(hasilTerakhir.getBepRupiah()) + ")");
            lblNormalQMin.setText(hasilTerakhir.getqMin() + " Unit");

            lblSimHPP.setText(rupiah.format(simulasi.getHpp()));
            lblSimHarga.setText(rupiah.format(simulasi.getHarga()));
            lblSimMargin.setText(String.format("%.2f%%", simulasi.getMargin()));
            lblSimBEP.setText(simulasi.getBepUnit() + " Unit (" + rupiah.format(simulasi.getBepRupiah()) + ")");
            lblSimQMin.setText(simulasi.getqMin() + " Unit");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parentDialogOwner, "Error analisis: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simpanKeRiwayat() {
        ProdukItem item = (ProdukItem) cmbProduk.getSelectedItem();
        if (item == null || hasilTerakhir == null) {
            JOptionPane.showMessageDialog(parentDialogOwner, "Jalankan analisis terlebih dahulu sebelum menyimpan!");
            return;
        }
        try {
            List<Biaya> daftarBiaya = ambilDaftarBiayaProduk(item.produk);
            int vol = item.produk.getVolumeBulanan();
            double persen = Double.parseDouble(txtPersenStrategi.getText().trim());
            int uid = (currentUser != null && currentUser.getId() > 0) ? currentUser.getId() : 1;

            analisisService.simpanHasilSimulasi(
                    item.produk.getId(), vol, daftarBiaya,
                    cmbStrategi.getSelectedItem().toString(), persen,
                    hasilTerakhir, null, uid
            );
            JOptionPane.showMessageDialog(parentDialogOwner, "Hasil simulasi berhasil disimpan ke database!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parentDialogOwner, "Gagal menyimpan riwayat: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class ProdukItem {
        final Produk produk;
        ProdukItem(Produk p) { this.produk = p; }
        @Override public String toString() { return produk.getKode() + " - " + produk.getNama(); }
    }
}

