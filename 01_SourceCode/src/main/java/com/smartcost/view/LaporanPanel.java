/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.view;

import com.smartcost.dao.ProdukDAO;
import com.smartcost.model.Produk;
import com.smartcost.model.SimulasiHarga;
import com.smartcost.service.LaporanService;
import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class LaporanPanel extends JPanel {

    private static final Color COLOR_NAVY = new Color(19, 78, 120);
    private static final Color COLOR_TEAL = new Color(20, 143, 154);
    private static final Color BG_SOFT = new Color(244, 247, 250);
    private static final Color BORDER_SOFT = new Color(220, 228, 236);
    private static final Color TEXT_DARK = new Color(22, 36, 52);

    private final Component parentDialogOwner;
    private final LaporanService laporanService = new LaporanService();
    private final ProdukDAO produkDAO = new ProdukDAO();
    private final DefaultTableModel tableModel;
    private final JComboBox<String> cmbFilterProduk = new JComboBox<>(new String[]{"Semua Produk"});

    public LaporanPanel(Component parentDialogOwner) {
        this.parentDialogOwner = parentDialogOwner;

        setLayout(new BorderLayout(12, 12));
        setBackground(BG_SOFT);
        setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblHeader = new JLabel("Laporan Riwayat Simulasi HPP & Ekspor/Impor Excel (.xlsx)");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHeader.setForeground(TEXT_DARK);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createLineBorder(BORDER_SOFT, 1));

        JButton btnFilter = new JButton("Terapkan Filter");
        gayaTombol(btnFilter, COLOR_NAVY);
        btnFilter.addActionListener(e -> muatData());

        JButton btnEkspor = new JButton("Ekspor ke Excel (.xlsx)");
        gayaTombol(btnEkspor, COLOR_TEAL);
        btnEkspor.addActionListener(e -> eksporExcel());

        JButton btnImpor = new JButton("Impor Master Produk (.xlsx)");
        gayaTombol(btnImpor, COLOR_NAVY);
        btnImpor.addActionListener(e -> imporExcelProduk());

        toolbar.add(new JLabel("Filter Produk:"));
        toolbar.add(cmbFilterProduk);
        toolbar.add(btnFilter);
        toolbar.add(btnEkspor);
        toolbar.add(btnImpor);

        String[] kolom = {"ID", "Produk ID", "Volume", "Biaya Tetap", "Biaya Var/Unit", "HPP", "Strategi", "Harga Jual", "Margin (%)", "BEP (Unit)", "Q_min"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(lblHeader, BorderLayout.NORTH);
        top.add(toolbar, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void gayaTombol(JButton btn, Color warna) {
        btn.setBackground(warna);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public void muatData() {
        try {
            String pilihanSebelum = (cmbFilterProduk.getSelectedItem() != null)
                    ? cmbFilterProduk.getSelectedItem().toString()
                    : "Semua Produk";
            cmbFilterProduk.removeAllItems();
            cmbFilterProduk.addItem("Semua Produk");
            for (Produk p : laporanService.getSemuaProduk()) {
                cmbFilterProduk.addItem(p.getId() + " - " + p.getNama());
            }
            cmbFilterProduk.setSelectedItem(pilihanSebelum);

            tableModel.setRowCount(0);
            String pilihan = cmbFilterProduk.getSelectedItem().toString();
            List<SimulasiHarga> list;
            if ("Semua Produk".equals(pilihan)) {
                list = laporanService.getSemuaRiwayatSimulasi();
            } else {
                int prodId = Integer.parseInt(pilihan.split(" - ")[0].trim());
                list = laporanService.getRiwayatSimulasiByProduk(prodId);
            }

            for (SimulasiHarga s : list) {
                tableModel.addRow(new Object[]{
                    s.getId(), s.getProdukId(), s.getVolume(), s.getBiayaTetap(),
                    s.getBiayaVariabelPerUnit(), s.getHpp(), s.getStrategi(),
                    s.getHargaJual(), s.getMarginPersen(), s.getBepUnit(), s.getTargetPenjualanMin()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parentDialogOwner, "Gagal memuat laporan: " + ex.getMessage());
        }
    }

    private void eksporExcel() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Laporan_SmartCost.xlsx"));
        if (chooser.showSaveDialog(parentDialogOwner) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try (Workbook wb = new XSSFWorkbook(); FileOutputStream out = new FileOutputStream(file)) {
                    Sheet sheet = wb.createSheet("Riwayat Simulasi");
                    Row header = sheet.createRow(0);
                    for (int c = 0; c < tableModel.getColumnCount(); c++) {
                        header.createCell(c).setCellValue(tableModel.getColumnName(c));
                    }
                    for (int r = 0; r < tableModel.getRowCount(); r++) {
                        Row row = sheet.createRow(r + 1);
                        for (int c = 0; c < tableModel.getColumnCount(); c++) {
                            Object val = tableModel.getValueAt(r, c);
                            row.createCell(c).setCellValue(val != null ? val.toString() : "");
                        }
                    }
                    wb.write(out);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(parentDialogOwner, "Berhasil ekspor ke: " + file.getAbsolutePath());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(parentDialogOwner, "Gagal ekspor Excel: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void imporExcelProduk() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(parentDialogOwner) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                int sukses = 0;
                try (FileInputStream in = new FileInputStream(file); Workbook wb = new XSSFWorkbook(in)) {
                    Sheet sheet = wb.getSheetAt(0);
                    for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                        Row r = sheet.getRow(i);
                        if (r == null || r.getCell(0) == null) continue;
                        String kode = r.getCell(0).getStringCellValue().trim();
                        String nama = r.getCell(1).getStringCellValue().trim();
                        String satuan = r.getCell(2).getStringCellValue().trim();
                        int vol = (int) r.getCell(3).getNumericCellValue();
                        produkDAO.simpan(new Produk(0, kode, nama, satuan, vol));
                        sukses++;
                    }
                }
                return sukses;
            }

            @Override
            protected void done() {
                try {
                    int jumlah = get();
                    JOptionPane.showMessageDialog(parentDialogOwner, "Berhasil mengimpor " + jumlah + " produk dari Excel!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(parentDialogOwner, "Gagal impor Excel (Format kolom: Kode | Nama | Satuan | Volume): " + ex.getMessage());
                }
            }
        }.execute();
    }
}

