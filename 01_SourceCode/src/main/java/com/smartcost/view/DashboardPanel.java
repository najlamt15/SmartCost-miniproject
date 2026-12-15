/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.view;

import com.smartcost.model.Produk;
import com.smartcost.model.SimulasiHarga;
import com.smartcost.service.LaporanService;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

public class DashboardPanel extends JPanel {

    private static final Color COLOR_NAVY = new Color(19, 78, 120);
    private static final Color COLOR_TEAL = new Color(20, 143, 154);
    private static final Color COLOR_GOLD = new Color(217, 155, 38);
    private static final Color COLOR_BLUE = new Color(43, 108, 176);
    private static final Color BG_SOFT = new Color(244, 247, 250);
    private static final Color TEXT_DARK = new Color(22, 36, 52);
    private static final Color TEXT_MUTED = new Color(92, 108, 124);

    private final LaporanService laporanService = new LaporanService();
    private final JLabel lblTotalProduk = new JLabel("0");
    private final JLabel lblTotalSimulasi = new JLabel("0");
    private final JLabel lblRataMargin = new JLabel("0.0%");
    private final JLabel lblRataBEP = new JLabel("0 Unit");
    private final JPanel chartContainer = new JPanel(new GridLayout(1, 2, 15, 0));

    public DashboardPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(BG_SOFT);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblHeader = new JLabel("Ringkasan & Analisis Profitabilitas");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblHeader.setForeground(TEXT_DARK);

        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        cardsPanel.setOpaque(false);
        cardsPanel.add(buatKartu("Total Produk", lblTotalProduk, COLOR_NAVY));
        cardsPanel.add(buatKartu("Total Simulasi", lblTotalSimulasi, COLOR_TEAL));
        cardsPanel.add(buatKartu("Rata-rata Margin", lblRataMargin, COLOR_GOLD));
        cardsPanel.add(buatKartu("Rata-rata BEP", lblRataBEP, COLOR_BLUE));

        JPanel topSection = new JPanel(new BorderLayout(0, 15));
        topSection.setOpaque(false);
        topSection.add(lblHeader, BorderLayout.NORTH);
        topSection.add(cardsPanel, BorderLayout.CENTER);

        chartContainer.setOpaque(false);

        add(topSection, BorderLayout.NORTH);
        add(chartContainer, BorderLayout.CENTER);
    }

    private JPanel buatKartu(String judul, JLabel lblNilai, Color aksen) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(220, 228, 236), 1),
                        BorderFactory.createMatteBorder(0, 4, 0, 0, aksen)
                ),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblTitle = new JLabel(judul);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTitle.setForeground(TEXT_MUTED);

        lblNilai.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblNilai.setForeground(aksen);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblNilai, BorderLayout.CENTER);
        return card;
    }

    public void muatData() {
        double totalBiayaTetap = 0;
        double totalBiayaVariabel = 0;
        double hargaJualSample = 15000;
        double biayaVarUnitSample = 8000;
        double biayaTetapSample = 1000000;

        try {
            List<Produk> daftarProduk = laporanService.getSemuaProduk();
            List<SimulasiHarga> daftarSimulasi = laporanService.getSemuaRiwayatSimulasi();

            lblTotalProduk.setText(String.valueOf(daftarProduk.size()));
            lblTotalSimulasi.setText(String.valueOf(daftarSimulasi.size()));

            if (!daftarSimulasi.isEmpty()) {
                double sumMargin = 0;
                int sumBEP = 0;
                for (SimulasiHarga s : daftarSimulasi) {
                    sumMargin += (s.getMarginPersen() != null) ? s.getMarginPersen().doubleValue() : 0;
                    sumBEP += s.getBepUnit();
                    totalBiayaTetap += (s.getBiayaTetap() != null) ? s.getBiayaTetap().doubleValue() : 0;
                    double varUnit = (s.getBiayaVariabelPerUnit() != null) ? s.getBiayaVariabelPerUnit().doubleValue() : 0;
                    totalBiayaVariabel += varUnit * s.getVolume();
                }
                lblRataMargin.setText(String.format("%.1f%%", sumMargin / daftarSimulasi.size()));
                lblRataBEP.setText((sumBEP / daftarSimulasi.size()) + " Unit");

                SimulasiHarga terbaru = daftarSimulasi.get(0);
                if (terbaru.getHargaJual() != null && terbaru.getHargaJual().doubleValue() > 0) {
                    hargaJualSample = terbaru.getHargaJual().doubleValue();
                    biayaVarUnitSample = terbaru.getBiayaVariabelPerUnit().doubleValue();
                    biayaTetapSample = terbaru.getBiayaTetap().doubleValue();
                }
            } else {
                lblRataMargin.setText("0.0%");
                lblRataBEP.setText("0 Unit");
            }
        } catch (Exception ignored) {
        }

        if (totalBiayaTetap == 0 && totalBiayaVariabel == 0) {
            totalBiayaTetap = 1500000;
            totalBiayaVariabel = 2500000;
        }

        chartContainer.removeAll();
        chartContainer.add(buatPieChart(totalBiayaTetap, totalBiayaVariabel));
        chartContainer.add(buatLineChartBEP(biayaTetapSample, biayaVarUnitSample, hargaJualSample));
        chartContainer.revalidate();
        chartContainer.repaint();
    }

    private ChartPanel buatPieChart(double biayaTetap, double biayaVariabel) {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        dataset.setValue("Biaya Tetap (FC)", biayaTetap);
        dataset.setValue("Biaya Variabel (VC)", biayaVariabel);

        JFreeChart chart = ChartFactory.createPieChart("Komposisi Biaya Produksi", dataset, true, true, false);
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setPaint(TEXT_DARK);

        PiePlot<?> plot = (PiePlot<?>) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlinePaint(null);
        plot.setSectionPaint("Biaya Tetap (FC)", COLOR_NAVY);
        plot.setSectionPaint("Biaya Variabel (VC)", COLOR_TEAL);
        plot.setLabelBackgroundPaint(new Color(248, 250, 252));
        plot.setLabelOutlinePaint(new Color(210, 220, 230));

        ChartPanel panel = new ChartPanel(chart);
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(new Color(220, 228, 236), 1));
        return panel;
    }

    private ChartPanel buatLineChartBEP(double fc, double vcUnit, double hargaJual) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        int titikImpas = (hargaJual > vcUnit) ? (int) Math.ceil(fc / (hargaJual - vcUnit)) : 100;
        int maxUnit = Math.max(100, titikImpas * 2);
        int step = Math.max(1, maxUnit / 5);

        for (int q = 0; q <= maxUnit; q += step) {
            String label = q + " u";
            dataset.addValue(fc + (vcUnit * q), "Total Biaya (TC)", label);
            dataset.addValue(hargaJual * q, "Pendapatan (TR)", label);
        }

        JFreeChart chart = ChartFactory.createLineChart(
                "Analisis Titik Impas (BEP)", "Volume Penjualan (Unit)", "Rupiah (Rp)",
                dataset, PlotOrientation.VERTICAL, true, true, false
        );
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setPaint(TEXT_DARK);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlinePaint(new Color(215, 224, 234));
        plot.setRangeGridlinePaint(new Color(232, 238, 244));

        LineAndShapeRenderer renderer = (LineAndShapeRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, COLOR_GOLD);
        renderer.setSeriesPaint(1, COLOR_TEAL);
        renderer.setSeriesStroke(0, new BasicStroke(2.5f));
        renderer.setSeriesStroke(1, new BasicStroke(2.5f));

        ChartPanel panel = new ChartPanel(chart);
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(new Color(220, 228, 236), 1));
        return panel;
    }
}
