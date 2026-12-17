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
import com.smartcost.util.UITheme;
import java.awt.*;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class MasterDataPanel extends JPanel {

    private static final Color COLOR_NAVY = UITheme.PRIMARY;
    private static final Color COLOR_TEAL = UITheme.SUCCESS;
    private static final Color COLOR_GOLD = UITheme.ACCENT_GOLD;
    private static final Color COLOR_BLUE_ACCENT = new Color(36, 107, 158);
    private static final Color COLOR_DANGER = UITheme.DANGER;
    private static final Color BG_SOFT = UITheme.BG_MAIN;
    private static final Color BG_FORM = new Color(248, 251, 253);
    private static final Color BORDER_SOFT = UITheme.BORDER_SOFT;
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
        final boolean[] isActive = {false};

        JButton btn = new JButton(label) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                int arc = 10;

                if (isActive[0]) {
                    g2.setColor(warnaAktif);
                    g2.fillRoundRect(0, 0, w, h, arc, arc);
                } else {
                    g2.setColor(Color.WHITE);
                    g2.fillRoundRect(0, 0, w, h, arc, arc);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.putClientProperty("activeFlag", isActive);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> pilihSubTab(key));
        subTabButtons.put(key, btn);
        setTampilanSubTab(btn, warnaAktif, false);
        return btn;
    }

    private void setTampilanSubTab(JButton btn, Color warnaTema, boolean aktif) {
        Object prop = btn.getClientProperty("activeFlag");
        if (prop instanceof boolean[]) {
            ((boolean[]) prop)[0] = aktif;
        }

        if (aktif) {
            btn.setForeground(Color.WHITE);
            btn.setBorder(BorderFactory.createCompoundBorder(
                    new RoundedLineBorder(warnaTema.darker(), 2, 10),
                    new EmptyBorder(8, 16, 8, 16)
            ));
        } else {
            btn.setForeground(warnaTema);
            btn.setBorder(BorderFactory.createCompoundBorder(
                    new RoundedLineBorder(warnaTema, 2, 10),
                    new EmptyBorder(8, 16, 8, 16)
            ));
        }
        btn.setBorderPainted(true);
        btn.repaint();
    }

    private static class RoundedLineBorder extends AbstractBorder {
        private final Color color;
        private final int thickness;
        private final int radius;

        RoundedLineBorder(Color color, int thickness, int radius) {
            this.color = color;
            this.thickness = thickness;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            int half = thickness / 2;
            g2.drawRoundRect(x + half, y + half, width - thickness, height - thickness, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            int pad = thickness + 2;
            return new Insets(pad, pad, pad, pad);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            int pad = thickness + 2;
            insets.set(pad, pad, pad, pad);
            return insets;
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
        gayaTombol(btn, warna, null);
    }

    private void gayaTombol(JButton btn, Color warna, Icon icon) {
        UITheme.styleButton(btn, warna, icon);
    }

    private Icon ikon(UITheme.ActionIconType type) {
        return UITheme.createActionIcon(type);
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
        JTextField txtNama = new JTextField(18);
        JTextField txtSatuan = new JTextField(9);
        JTextField txtVol = new JTextField(9);
        JTextField txtCari = new JTextField(16);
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

        JPanel formFields = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        formFields.setOpaque(false);
        formFields.add(new JLabel("Kode:")); formFields.add(txtKode);
        formFields.add(new JLabel("Nama:")); formFields.add(txtNama);
        formFields.add(new JLabel("Satuan:")); formFields.add(txtSatuan);
        formFields.add(new JLabel("Vol/Bln:")); formFields.add(txtVol);

        JButton btnSimpan = new JButton("Simpan Baru");
        JButton btnUpdate = new JButton("Update");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset");
        gayaTombol(btnSimpan, COLOR_NAVY, ikon(UITheme.ActionIconType.ADD));
        gayaTombol(btnUpdate, COLOR_TEAL, ikon(UITheme.ActionIconType.UPDATE));
        gayaTombol(btnHapus, COLOR_DANGER, ikon(UITheme.ActionIconType.DELETE));
        gayaTombol(btnReset, new Color(100, 116, 132), ikon(UITheme.ActionIconType.RESET));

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

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actionBar.setOpaque(false);
        actionBar.add(btnSimpan);
        actionBar.add(btnUpdate);
        actionBar.add(btnHapus);
        actionBar.add(btnReset);

        JPanel form = new JPanel(new BorderLayout(0, 2));
        form.setBackground(BG_FORM);
        form.setBorder(new EmptyBorder(4, 4, 4, 4));
        form.add(formFields, BorderLayout.NORTH);
        form.add(actionBar, BorderLayout.CENTER);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        filterBar.setOpaque(false);
        JButton btnCari = new JButton("Cari / Refresh");
        gayaTombol(btnCari, COLOR_NAVY, ikon(UITheme.ActionIconType.SEARCH));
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
        JTextField txtKode = new JTextField(9);
        JTextField txtNama = new JTextField(15);
        JTextField txtSatuan = new JTextField(7);
        JTextField txtHarga = new JTextField(9);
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

        JPanel formFields = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        formFields.setOpaque(false);
        formFields.add(new JLabel("Kode:")); formFields.add(txtKode);
        formFields.add(new JLabel("Nama:")); formFields.add(txtNama);
        formFields.add(new JLabel("Satuan:")); formFields.add(txtSatuan);
        formFields.add(new JLabel("Harga:")); formFields.add(txtHarga);

        JButton btnSimpan = new JButton("Simpan Baru");
        JButton btnHapus = new JButton("Hapus");
        JButton btnCari = new JButton("Cari");
        gayaTombol(btnSimpan, COLOR_TEAL, ikon(UITheme.ActionIconType.ADD));
        gayaTombol(btnHapus, COLOR_DANGER, ikon(UITheme.ActionIconType.DELETE));
        gayaTombol(btnCari, COLOR_NAVY, ikon(UITheme.ActionIconType.SEARCH));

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

        btnCari.addActionListener(e -> refreshBahan.run());

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actionBar.setOpaque(false);
        actionBar.add(btnSimpan);
        actionBar.add(btnHapus);
        actionBar.add(new JLabel(" | Cari:"));
        actionBar.add(txtCari);
        actionBar.add(btnCari);

        JPanel form = new JPanel(new BorderLayout(0, 2));
        form.setBackground(BG_FORM);
        form.setBorder(new EmptyBorder(4, 4, 4, 4));
        form.add(formFields, BorderLayout.NORTH);
        form.add(actionBar, BorderLayout.CENTER);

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

        JPanel formFields = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        formFields.setOpaque(false);
        formFields.add(new JLabel("Nama:")); formFields.add(txtNama);
        formFields.add(new JLabel("Posisi:")); formFields.add(txtPosisi);
        formFields.add(new JLabel("Jenis:")); formFields.add(cmbJenis);
        formFields.add(new JLabel("Upah/Bln:")); formFields.add(txtUpah);

        JButton btnSimpan = new JButton("Simpan Baru");
        JButton btnHapus = new JButton("Hapus");
        gayaTombol(btnSimpan, COLOR_GOLD, ikon(UITheme.ActionIconType.ADD));
        gayaTombol(btnHapus, COLOR_DANGER, ikon(UITheme.ActionIconType.DELETE));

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

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actionBar.setOpaque(false);
        actionBar.add(btnSimpan);
        actionBar.add(btnHapus);

        JPanel form = new JPanel(new BorderLayout(0, 2));
        form.setBackground(BG_FORM);
        form.setBorder(new EmptyBorder(4, 4, 4, 4));
        form.add(formFields, BorderLayout.NORTH);
        form.add(actionBar, BorderLayout.CENTER);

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

        JPanel formFields = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        formFields.setOpaque(false);
        formFields.add(new JLabel("Nama:")); formFields.add(txtNama);
        formFields.add(new JLabel("Jenis:")); formFields.add(cmbJenis);
        formFields.add(new JLabel("Keterangan:")); formFields.add(txtKet);

        JButton btnSimpan = new JButton("Simpan Baru");
        JButton btnHapus = new JButton("Hapus");
        gayaTombol(btnSimpan, COLOR_BLUE_ACCENT, ikon(UITheme.ActionIconType.ADD));
        gayaTombol(btnHapus, COLOR_DANGER, ikon(UITheme.ActionIconType.DELETE));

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

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actionBar.setOpaque(false);
        actionBar.add(btnSimpan);
        actionBar.add(btnHapus);

        JPanel form = new JPanel(new BorderLayout(0, 2));
        form.setBackground(BG_FORM);
        form.setBorder(new EmptyBorder(4, 4, 4, 4));
        form.add(formFields, BorderLayout.NORTH);
        form.add(actionBar, BorderLayout.CENTER);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }
}
