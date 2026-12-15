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
import com.smartcost.model.KomponenBiaya;
import com.smartcost.model.PencatatanBiaya;
import com.smartcost.model.Produk;
import com.smartcost.model.User;
import com.smartcost.service.HitungService;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class TransaksiPanel extends JPanel {

    private static final Color COLOR_NAVY = new Color(19, 78, 120);
    private static final Color COLOR_TEAL = new Color(20, 143, 154);
    private static final Color BG_SOFT = new Color(244, 247, 250);
    private static final Color BORDER_SOFT = new Color(220, 228, 236);
    private static final Color TEXT_DARK = new Color(22, 36, 52);

    private final Component parentDialogOwner;
    private final User currentUser;
    private final ProdukDAO produkDAO = new ProdukDAO();
    private final KomponenBiayaDAO komponenDAO = new KomponenBiayaDAO();
    private final BiayaDAO biayaDAO = new BiayaDAO();
    private final HitungService hitungService = new HitungService();
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private final Map<Integer, KomponenBiaya> mapKomponen = new HashMap<>();

    private final JComboBox<ProdukItem> cmbProduk = new JComboBox<>();
    private final JComboBox<KomponenItem> cmbKomponen = new JComboBox<>();
    private final JTextField txtPeriode = new JTextField(LocalDate.now().toString().substring(0, 7));
    private final JTextField txtJumlah = new JTextField();
    private final JTextField txtVolume = new JTextField("100");
    private final JLabel lblHasilTotalBiaya = new JLabel("Rp 0");
    private final JLabel lblHasilHPP = new JLabel("Rp 0 / unit");
    private final DefaultTableModel tableModel;

    public TransaksiPanel(Component parentDialogOwner, User currentUser) {
        this.parentDialogOwner = parentDialogOwner;
        this.currentUser = currentUser;

        setLayout(new BorderLayout(12, 12));
        setBackground(BG_SOFT);
        setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblHeader = new JLabel("Pencatatan Biaya Produksi & Perhitungan HPP");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHeader.setForeground(TEXT_DARK);

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 10, 8));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT, 1),
                new EmptyBorder(12, 14, 12, 14)
        ));

        cmbProduk.addActionListener(e -> {
            ProdukItem p = (ProdukItem) cmbProduk.getSelectedItem();
            if (p != null) {
                txtVolume.setText(String.valueOf(p.produk.getVolumeBulanan()));
                muatTabelBiaya();
            }
        });

        JButton btnCatat = new JButton("+ Catat Biaya");
        gayaTombol(btnCatat, COLOR_NAVY);
        btnCatat.addActionListener(e -> simpanBiaya());

        JButton btnHitungHPP = new JButton("Hitung HPP Sekarang");
        gayaTombol(btnHitungHPP, COLOR_TEAL);
        btnHitungHPP.addActionListener(e -> hitungHPPProduk());

        formPanel.add(buatField("Pilih Produk:", cmbProduk));
        formPanel.add(buatField("Periode (YYYY-MM):", txtPeriode));
        formPanel.add(buatField("Komponen Biaya:", cmbKomponen));
        formPanel.add(buatField("Nominal Biaya (Rp):", txtJumlah));
        formPanel.add(buatField("Volume Produksi (Unit):", txtVolume));
        formPanel.add(new JLabel());
        formPanel.add(btnCatat);
        formPanel.add(btnHitungHPP);

        tableModel = new DefaultTableModel(new String[]{"ID", "Produk ID", "Komponen", "Jenis", "Nominal (Rp)", "Periode"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);

        JPanel hasilPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        hasilPanel.setOpaque(false);
        hasilPanel.add(buatKartuHasil("Total Biaya Produksi Periode Ini", lblHasilTotalBiaya, COLOR_NAVY));
        hasilPanel.add(buatKartuHasil("Harga Pokok Produksi (HPP) per Unit", lblHasilHPP, COLOR_TEAL));

        JPanel topWrapper = new JPanel(new BorderLayout(0, 12));
        topWrapper.setOpaque(false);
        topWrapper.add(lblHeader, BorderLayout.NORTH);
        topWrapper.add(formPanel, BorderLayout.CENTER);

        add(topWrapper, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(hasilPanel, BorderLayout.SOUTH);
    }

    private void gayaTombol(JButton btn, Color warna) {
        btn.setBackground(warna);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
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

    private JPanel buatKartuHasil(String judul, JLabel lblNilai, Color aksen) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_SOFT, 1),
                        BorderFactory.createMatteBorder(0, 5, 0, 0, aksen)
                ),
                new EmptyBorder(12, 16, 12, 16)
        ));
        JLabel t = new JLabel(judul);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblNilai.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblNilai.setForeground(aksen);
        card.add(t, BorderLayout.NORTH);
        card.add(lblNilai, BorderLayout.CENTER);
        return card;
    }

    public void muatDropdown() {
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
            cmbKomponen.removeAllItems();
            mapKomponen.clear();
            for (KomponenBiaya kb : komponenDAO.ambilSemua()) {
                mapKomponen.put(kb.getId(), kb);
                cmbKomponen.addItem(new KomponenItem(kb));
            }
            muatTabelBiaya();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parentDialogOwner, "Gagal memuat data master: " + ex.getMessage());
        }
    }

    private void muatTabelBiaya() {
        tableModel.setRowCount(0);
        ProdukItem item = (ProdukItem) cmbProduk.getSelectedItem();
        if (item == null) return;
        try {
            String periode = txtPeriode.getText().trim();
            List<PencatatanBiaya> list = biayaDAO.ambilByProdukDanPeriode(item.produk.getId(), periode);
            for (PencatatanBiaya pb : list) {
                KomponenBiaya kb = mapKomponen.get(pb.getKomponenId());
                String namaKomp = (kb != null) ? kb.getNama() : "Komponen #" + pb.getKomponenId();
                String jenis = (kb != null) ? kb.getJenis() : "VARIABEL";
                tableModel.addRow(new Object[]{
                    pb.getId(), pb.getProdukId(), namaKomp,
                    jenis, rupiah.format(pb.getNominal()), pb.getPeriode()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parentDialogOwner, "Gagal memuat riwayat biaya: " + ex.getMessage());
        }
    }

    private void simpanBiaya() {
        ProdukItem pItem = (ProdukItem) cmbProduk.getSelectedItem();
        KomponenItem kItem = (KomponenItem) cmbKomponen.getSelectedItem();
        if (pItem == null || kItem == null) {
            JOptionPane.showMessageDialog(parentDialogOwner, "Pilih produk dan komponen biaya terlebih dahulu!");
            return;
        }
        try {
            BigDecimal nominal = new BigDecimal(txtJumlah.getText().trim());
            int uid = (currentUser != null && currentUser.getId() > 0) ? currentUser.getId() : 1;
            PencatatanBiaya pb = new PencatatanBiaya();
            pb.setTanggal(LocalDate.now());
            pb.setPeriode(txtPeriode.getText().trim());
            pb.setProdukId(pItem.produk.getId());
            pb.setKomponenId(kItem.komponen.getId());
            pb.setTenagaKerjaId(null);
            pb.setNominal(nominal);
            pb.setUserId(uid);

            biayaDAO.simpan(pb);
            JOptionPane.showMessageDialog(parentDialogOwner, "Pencatatan biaya berhasil disimpan!");
            txtJumlah.setText("");
            muatTabelBiaya();
            hitungHPPProduk();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parentDialogOwner, "Gagal menyimpan biaya: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hitungHPPProduk() {
        ProdukItem pItem = (ProdukItem) cmbProduk.getSelectedItem();
        if (pItem == null) return;
        try {
            int volume = Integer.parseInt(txtVolume.getText().trim());
            String periode = txtPeriode.getText().trim();
            List<PencatatanBiaya> list = biayaDAO.ambilByProdukDanPeriode(pItem.produk.getId(), periode);

            List<Biaya> daftarBiaya = new ArrayList<>();
            for (PencatatanBiaya pb : list) {
                double val = pb.getNominal().doubleValue();
                KomponenBiaya kb = mapKomponen.get(pb.getKomponenId());
                String jenis = (kb != null) ? kb.getJenis() : "VARIABEL";
                String nama = (kb != null) ? kb.getNama() : "Komponen #" + pb.getKomponenId();

                if ("TETAP".equalsIgnoreCase(jenis)) {
                    daftarBiaya.add(new BiayaTetap(nama, val));
                } else {
                    daftarBiaya.add(new BiayaVariabel(nama, val / Math.max(1, volume)));
                }
            }

            double totalBiaya = hitungService.hitungTotalBiaya(daftarBiaya, volume);
            double hpp = hitungService.hitungHPP(daftarBiaya, volume);

            lblHasilTotalBiaya.setText(rupiah.format(totalBiaya));
            lblHasilHPP.setText(rupiah.format(hpp) + " / " + pItem.produk.getSatuan());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parentDialogOwner, "Gagal menghitung HPP: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class ProdukItem {
        final Produk produk;
        ProdukItem(Produk p) { this.produk = p; }
        @Override public String toString() { return produk.getKode() + " - " + produk.getNama(); }
    }

    private static class KomponenItem {
        final KomponenBiaya komponen;
        KomponenItem(KomponenBiaya k) { this.komponen = k; }
        @Override public String toString() { return komponen.getNama() + " [" + komponen.getJenis() + "]"; }
    }
}

