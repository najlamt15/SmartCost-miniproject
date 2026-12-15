/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.view;

import com.smartcost.dao.BahanDAO;
import com.smartcost.dao.KomponenBiayaDAO;
import com.smartcost.dao.ProdukDAO;
import com.smartcost.dao.TenagaKerjaDAO;
import com.smartcost.model.BahanBaku;
import com.smartcost.model.KomponenBiaya;
import com.smartcost.model.Produk;
import com.smartcost.model.TenagaKerja;
import java.awt.*;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class MasterDataPanel extends JPanel {

    private static final Color COLOR_NAVY = new Color(19, 78, 120);
    private static final Color COLOR_TEAL = new Color(20, 143, 154);
    private static final Color COLOR_GOLD = new Color(217, 155, 38);
    private static final Color COLOR_BLUE_ACCENT = new Color(36, 107, 158);
    private static final Color COLOR_DANGER = new Color(180, 45, 45);
    private static final Color BG_SOFT = new Color(244, 247, 250);
    private static final Color BG_FORM = new Color(248, 251, 253);
    private static final Color BORDER_SOFT = new Color(220, 228, 236);
    private static final Color TEXT_DARK = new Color(22, 36, 52);

    private static final String SUB_PRODUK = "SUB_PRODUK";
    private static final String SUB_BAHAN = "SUB_BAHAN";
    private static final String SUB_TENAGA = "SUB_TENAGA";
    private static final String SUB_KOMPONEN = "SUB_KOMPONEN";

    private final Component parentDialogOwner;
    private final ProdukDAO produkDAO = new ProdukDAO();
    private final BahanDAO bahanDAO = new BahanDAO();
    private final TenagaKerjaDAO tenagaKerjaDAO = new TenagaKerjaDAO();
    private final KomponenBiayaDAO komponenDAO = new KomponenBiayaDAO();

    private final CardLayout subCardLayout = new CardLayout();
    private final JPanel subContentCards = new JPanel(subCardLayout);
    private final Map<String, JButton> subTabButtons = new LinkedHashMap<>();
    private final Map<String, Color> subTabColors = new LinkedHashMap<>();

    private Runnable refreshProduk;
    private Runnable refreshBahan;
    private Runnable refreshTenaga;
    private Runnable refreshKomponen;

    public MasterDataPanel(Component parentDialogOwner) {
        this.parentDialogOwner = parentDialogOwner;
        setLayout(new BorderLayout(12, 12));
        setBackground(BG_SOFT);
        setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblHeader = new JLabel("Manajemen Master Data (Produk, Bahan, Tenaga Kerja, Komponen Biaya)");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHeader.setForeground(TEXT_DARK);

        subTabColors.put(SUB_PRODUK, COLOR_NAVY);
        subTabColors.put(SUB_BAHAN, COLOR_TEAL);
        subTabColors.put(SUB_TENAGA, COLOR_GOLD);
        subTabColors.put(SUB_KOMPONEN, COLOR_BLUE_ACCENT);

        JPanel tabSelectorBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tabSelectorBar.setOpaque(false);
        tabSelectorBar.add(buatTombolSubTab(SUB_PRODUK, "1. Data Produk", COLOR_NAVY));
        tabSelectorBar.add(buatTombolSubTab(SUB_BAHAN, "2. Bahan Baku", COLOR_TEAL));
        tabSelectorBar.add(buatTombolSubTab(SUB_TENAGA, "3. Tenaga Kerja", COLOR_GOLD));
        tabSelectorBar.add(buatTombolSubTab(SUB_KOMPONEN, "4. Komponen Biaya", COLOR_BLUE_ACCENT));

        subContentCards.add(buatPanelProduk(), SUB_PRODUK);
        subContentCards.add(buatPanelBahan(), SUB_BAHAN);
        subContentCards.add(buatPanelTenagaKerja(), SUB_TENAGA);
        subContentCards.add(buatPanelKomponen(), SUB_KOMPONEN);

        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);
        topSection.add(lblHeader, BorderLayout.NORTH);
        topSection.add(tabSelectorBar, BorderLayout.CENTER);

        add(topSection, BorderLayout.NORTH);
        add(subContentCards, BorderLayout.CENTER);

        pilihSubTab(SUB_PRODUK);
    }

    private JButton buatTombolSubTab(String key, String label, Color warnaAktif) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 16, 9, 16));
        btn.addActionListener(e -> pilihSubTab(key));
        subTabButtons.put(key, btn);
        setTampilanSubTab(btn, warnaAktif, false);
        return btn;
    }

    private void setTampilanSubTab(JButton btn, Color warnaTema, boolean aktif) {
        if (aktif) {
            btn.setBackground(warnaTema);
            btn.setForeground(Color.WHITE);
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(warnaTema.darker(), 1),
                    new EmptyBorder(8, 15, 8, 15)
            ));
        } else {
            btn.setBackground(Color.WHITE);
            btn.setForeground(warnaTema);
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(warnaTema, 1),
                    new EmptyBorder(8, 15, 8, 15)
            ));
        }
    }

    private void pilihSubTab(String key) {
        subCardLayout.show(subContentCards, key);
        for (Map.Entry<String, JButton> entry : subTabButtons.entrySet()) {
            String k = entry.getKey();
            Color warna = subTabColors.getOrDefault(k, COLOR_NAVY);
            setTampilanSubTab(entry.getValue(), warna, k.equals(key));
        }
    }

    private void gayaTombol(JButton btn, Color warna) {
        btn.setBackground(warna);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public void muatSemuaData() {
        if (refreshProduk != null) refreshProduk.run();
        if (refreshBahan != null) refreshBahan.run();
        if (refreshTenaga != null) refreshTenaga.run();
        if (refreshKomponen != null) refreshKomponen.run();
    }

    private JPanel buatPanelProduk() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_SOFT, 1),
                        BorderFactory.createMatteBorder(3, 0, 0, 0, COLOR_NAVY)
                ),
                new EmptyBorder(12, 12, 12, 12)
        ));
        panel.setBackground(Color.WHITE);

        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Kode", "Nama Produk", "Satuan", "Volume/Bulan"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);

        JTextField txtId = new JTextField();
        JTextField txtKode = new JTextField(10);
        JTextField txtNama = new JTextField(16);
        JTextField txtSatuan = new JTextField(8);
        JTextField txtVol = new JTextField(8);
        JTextField txtCari = new JTextField(14);
        JComboBox<String> cmbUrut = new JComboBox<>(new String[]{"id", "kode", "nama", "volume_bulanan"});

        refreshProduk = () -> {
            try {
                model.setRowCount(0);
                String kw = txtCari.getText().trim();
                List<Produk> list = kw.isEmpty()
                        ? produkDAO.ambilSemuaUrut(cmbUrut.getSelectedItem().toString(), true)
                        : produkDAO.cari(kw);
                for (Produk p : list) {
                    model.addRow(new Object[]{p.getId(), p.getKode(), p.getNama(), p.getSatuan(), p.getVolumeBulanan()});
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parentDialogOwner, "Gagal memuat produk: " + ex.getMessage());
            }
        };

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtId.setText(model.getValueAt(row, 0).toString());
                txtKode.setText(model.getValueAt(row, 1).toString());
                txtNama.setText(model.getValueAt(row, 2).toString());
                txtSatuan.setText(model.getValueAt(row, 3).toString());
                txtVol.setText(model.getValueAt(row, 4).toString());
            }
        });

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        form.setBackground(BG_FORM);
        form.add(new JLabel("Kode:")); form.add(txtKode);
        form.add(new JLabel("Nama:")); form.add(txtNama);
        form.add(new JLabel("Satuan:")); form.add(txtSatuan);
        form.add(new JLabel("Vol/Bln:")); form.add(txtVol);

        JButton btnSimpan = new JButton("Simpan Baru");
        JButton btnUpdate = new JButton("Update");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset");
        gayaTombol(btnSimpan, COLOR_NAVY);
        gayaTombol(btnUpdate, COLOR_TEAL);
        gayaTombol(btnHapus, COLOR_DANGER);
        gayaTombol(btnReset, new Color(100, 116, 132));

        btnSimpan.addActionListener(e -> {
            try {
                Produk p = new Produk(0, txtKode.getText().trim(), txtNama.getText().trim(),
                        txtSatuan.getText().trim(), Integer.parseInt(txtVol.getText().trim()));
                produkDAO.simpan(p);
                JOptionPane.showMessageDialog(parentDialogOwner, "Produk berhasil disimpan!");
                txtId.setText(""); txtKode.setText(""); txtNama.setText(""); txtSatuan.setText(""); txtVol.setText("");
                refreshProduk.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parentDialogOwner, "Input tidak valid: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnUpdate.addActionListener(e -> {
            try {
                if (txtId.getText().isEmpty()) { JOptionPane.showMessageDialog(parentDialogOwner, "Pilih data di tabel dulu!"); return; }
                Produk p = new Produk(Integer.parseInt(txtId.getText()), txtKode.getText().trim(),
                        txtNama.getText().trim(), txtSatuan.getText().trim(), Integer.parseInt(txtVol.getText().trim()));
                produkDAO.update(p);
                JOptionPane.showMessageDialog(parentDialogOwner, "Produk diperbarui!");
                refreshProduk.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parentDialogOwner, "Gagal update: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnHapus.addActionListener(e -> {
            try {
                if (txtId.getText().isEmpty()) return;
                if (JOptionPane.showConfirmDialog(parentDialogOwner, "Hapus produk ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    produkDAO.hapus(Integer.parseInt(txtId.getText()));
                    txtId.setText(""); txtKode.setText(""); txtNama.setText(""); txtSatuan.setText(""); txtVol.setText("");
                    refreshProduk.run();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parentDialogOwner, "Gagal hapus: " + ex.getMessage());
            }
        });

        btnReset.addActionListener(e -> {
            txtId.setText(""); txtKode.setText(""); txtNama.setText(""); txtSatuan.setText(""); txtVol.setText("");
            table.clearSelection();
        });

        form.add(btnSimpan); form.add(btnUpdate); form.add(btnHapus); form.add(btnReset);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        filterBar.setOpaque(false);
        JButton btnCari = new JButton("Cari / Refresh");
        gayaTombol(btnCari, COLOR_NAVY);
        btnCari.addActionListener(e -> refreshProduk.run());
        cmbUrut.addActionListener(e -> refreshProduk.run());
        filterBar.add(new JLabel("Urutkan:")); filterBar.add(cmbUrut);
        filterBar.add(new JLabel("Cari:")); filterBar.add(txtCari);
        filterBar.add(btnCari);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(form, BorderLayout.NORTH);
        top.add(filterBar, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatPanelBahan() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_SOFT, 1),
                        BorderFactory.createMatteBorder(3, 0, 0, 0, COLOR_TEAL)
                ),
                new EmptyBorder(12, 12, 12, 12)
        ));
        panel.setBackground(Color.WHITE);

        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Kode", "Nama Bahan", "Satuan", "Harga Satuan (Rp)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);

        JTextField txtId = new JTextField();
        JTextField txtKode = new JTextField(10);
        JTextField txtNama = new JTextField(16);
        JTextField txtSatuan = new JTextField(8);
        JTextField txtHarga = new JTextField(10);
        JTextField txtCari = new JTextField(14);

        refreshBahan = () -> {
            try {
                model.setRowCount(0);
                String kw = txtCari.getText().trim();
                List<BahanBaku> list = kw.isEmpty() ? bahanDAO.ambilSemua() : bahanDAO.cari(kw);
                for (BahanBaku b : list) {
                    model.addRow(new Object[]{b.getId(), b.getKode(), b.getNama(), b.getSatuan(), b.getHargaSatuan()});
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parentDialogOwner, "Gagal memuat bahan: " + ex.getMessage());
            }
        };

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtId.setText(model.getValueAt(row, 0).toString());
                txtKode.setText(model.getValueAt(row, 1).toString());
                txtNama.setText(model.getValueAt(row, 2).toString());
                txtSatuan.setText(model.getValueAt(row, 3).toString());
                txtHarga.setText(model.getValueAt(row, 4).toString());
            }
        });

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        form.setBackground(BG_FORM);
        form.add(new JLabel("Kode:")); form.add(txtKode);
        form.add(new JLabel("Nama:")); form.add(txtNama);
        form.add(new JLabel("Satuan:")); form.add(txtSatuan);
        form.add(new JLabel("Harga:")); form.add(txtHarga);

        JButton btnSimpan = new JButton("Simpan Baru");
        JButton btnHapus = new JButton("Hapus");
        gayaTombol(btnSimpan, COLOR_TEAL);
        gayaTombol(btnHapus, COLOR_DANGER);

        btnSimpan.addActionListener(e -> {
            try {
                BahanBaku b = new BahanBaku();
                b.setKode(txtKode.getText().trim());
                b.setNama(txtNama.getText().trim());
                b.setSatuan(txtSatuan.getText().trim());
                b.setHargaSatuan(new BigDecimal(txtHarga.getText().trim()));
                bahanDAO.simpan(b);
                JOptionPane.showMessageDialog(parentDialogOwner, "Bahan baku disimpan!");
                txtKode.setText(""); txtNama.setText(""); txtSatuan.setText(""); txtHarga.setText("");
                refreshBahan.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parentDialogOwner, "Gagal simpan bahan: " + ex.getMessage());
            }
        });

        btnHapus.addActionListener(e -> {
            try {
                if (txtId.getText().isEmpty()) return;
                if (JOptionPane.showConfirmDialog(parentDialogOwner, "Hapus bahan ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    bahanDAO.hapus(Integer.parseInt(txtId.getText()));
                    txtId.setText("");
                    refreshBahan.run();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parentDialogOwner, "Gagal hapus: " + ex.getMessage());
            }
        });

        JButton btnCari = new JButton("Cari");
        gayaTombol(btnCari, COLOR_NAVY);
        btnCari.addActionListener(e -> refreshBahan.run());
        form.add(btnSimpan); form.add(btnHapus);
        form.add(new JLabel(" | Cari:")); form.add(txtCari); form.add(btnCari);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatPanelTenagaKerja() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_SOFT, 1),
                        BorderFactory.createMatteBorder(3, 0, 0, 0, COLOR_GOLD)
                ),
                new EmptyBorder(12, 12, 12, 12)
        ));
        panel.setBackground(Color.WHITE);

        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Nama", "Posisi", "Jenis", "Upah/Bulan (Rp)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);

        JTextField txtId = new JTextField();
        JTextField txtNama = new JTextField(14);
        JTextField txtPosisi = new JTextField(12);
        JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"TETAP", "HARIAN"});
        JTextField txtUpah = new JTextField(10);

        refreshTenaga = () -> {
            try {
                model.setRowCount(0);
                for (TenagaKerja tk : tenagaKerjaDAO.ambilSemua()) {
                    model.addRow(new Object[]{tk.getId(), tk.getNama(), tk.getPosisi(), tk.getJenis(), tk.getUpahPerBulan()});
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parentDialogOwner, "Gagal memuat tenaga kerja: " + ex.getMessage());
            }
        };

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) txtId.setText(model.getValueAt(row, 0).toString());
        });

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        form.setBackground(BG_FORM);
        form.add(new JLabel("Nama:")); form.add(txtNama);
        form.add(new JLabel("Posisi:")); form.add(txtPosisi);
        form.add(new JLabel("Jenis:")); form.add(cmbJenis);
        form.add(new JLabel("Upah/Bln:")); form.add(txtUpah);

        JButton btnSimpan = new JButton("Simpan Baru");
        JButton btnHapus = new JButton("Hapus");
        gayaTombol(btnSimpan, COLOR_GOLD);
        gayaTombol(btnHapus, COLOR_DANGER);

        btnSimpan.addActionListener(e -> {
            try {
                TenagaKerja tk = new TenagaKerja();
                tk.setNama(txtNama.getText().trim());
                tk.setPosisi(txtPosisi.getText().trim());
                tk.setJenis(cmbJenis.getSelectedItem().toString());
                tk.setUpahPerBulan(new BigDecimal(txtUpah.getText().trim()));
                tenagaKerjaDAO.simpan(tk);
                JOptionPane.showMessageDialog(parentDialogOwner, "Data tenaga kerja disimpan!");
                txtNama.setText(""); txtPosisi.setText(""); txtUpah.setText("");
                refreshTenaga.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parentDialogOwner, "Gagal simpan: " + ex.getMessage());
            }
        });

        btnHapus.addActionListener(e -> {
            try {
                if (txtId.getText().isEmpty()) return;
                if (JOptionPane.showConfirmDialog(parentDialogOwner, "Hapus data ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    tenagaKerjaDAO.hapus(Integer.parseInt(txtId.getText()));
                    txtId.setText("");
                    refreshTenaga.run();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parentDialogOwner, "Gagal hapus: " + ex.getMessage());
            }
        });

        form.add(btnSimpan); form.add(btnHapus);
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatPanelKomponen() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_SOFT, 1),
                        BorderFactory.createMatteBorder(3, 0, 0, 0, COLOR_BLUE_ACCENT)
                ),
                new EmptyBorder(12, 12, 12, 12)
        ));
        panel.setBackground(Color.WHITE);

        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Nama Komponen", "Jenis Biaya", "Keterangan"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);

        JTextField txtId = new JTextField();
        JTextField txtNama = new JTextField(16);
        JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"TETAP", "VARIABEL"});
        JTextField txtKet = new JTextField(18);

        refreshKomponen = () -> {
            try {
                model.setRowCount(0);
                for (KomponenBiaya kb : komponenDAO.ambilSemua()) {
                    model.addRow(new Object[]{kb.getId(), kb.getNama(), kb.getJenis(), kb.getKeterangan()});
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parentDialogOwner, "Gagal memuat komponen: " + ex.getMessage());
            }
        };

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) txtId.setText(model.getValueAt(row, 0).toString());
        });

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        form.setBackground(BG_FORM);
        form.add(new JLabel("Nama:")); form.add(txtNama);
        form.add(new JLabel("Jenis:")); form.add(cmbJenis);
        form.add(new JLabel("Keterangan:")); form.add(txtKet);

        JButton btnSimpan = new JButton("Simpan Baru");
        JButton btnHapus = new JButton("Hapus");
        gayaTombol(btnSimpan, COLOR_BLUE_ACCENT);
        gayaTombol(btnHapus, COLOR_DANGER);

        btnSimpan.addActionListener(e -> {
            try {
                KomponenBiaya kb = new KomponenBiaya();
                kb.setNama(txtNama.getText().trim());
                kb.setJenis(cmbJenis.getSelectedItem().toString());
                kb.setKeterangan(txtKet.getText().trim());
                komponenDAO.simpan(kb);
                JOptionPane.showMessageDialog(parentDialogOwner, "Komponen biaya disimpan!");
                txtNama.setText(""); txtKet.setText("");
                refreshKomponen.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parentDialogOwner, "Gagal simpan: " + ex.getMessage());
            }
        });

        btnHapus.addActionListener(e -> {
            try {
                if (txtId.getText().isEmpty()) return;
                if (JOptionPane.showConfirmDialog(parentDialogOwner, "Hapus komponen ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    komponenDAO.hapus(Integer.parseInt(txtId.getText()));
                    txtId.setText("");
                    refreshKomponen.run();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parentDialogOwner, "Gagal hapus: " + ex.getMessage());
            }
        });

        form.add(btnSimpan); form.add(btnHapus);
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }
}


