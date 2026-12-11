/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.view;

import com.smartcost.dao.ProdukDAO;
import com.smartcost.dao.SimulasiDAO;
import com.smartcost.model.Produk;
import com.smartcost.model.SimulasiHarga;
import com.smartcost.model.User;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class DashboardView {

    private static final Locale ID_LOCALE = new Locale("id", "ID");
    private static final DateTimeFormatter TANGGAL_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final User currentUser;
    private final ProdukDAO produkDAO;
    private final SimulasiDAO simulasiDAO;

    private final VBox root;
    private Label lblTotalProduk;
    private Label lblRataHpp;
    private Label lblRataMargin;
    private Label lblTotalSimulasi;
    private Label lblStatus;
    private BarChart<String, Number> barChart;
    private TableView<SimulasiRow> tabelSimulasi;

    public DashboardView(User currentUser) {
        this.currentUser = currentUser;
        this.produkDAO = new ProdukDAO();
        this.simulasiDAO = new SimulasiDAO();
        this.root = buildView();
        muatDataRingkasan();
    }

    public Parent getRoot() {
        return root;
    }

    private VBox buildView() {
        VBox container = new VBox(18);
        container.setPadding(new Insets(24));
        container.getStyleClass().add("root-dashboard");

        // Header
        Label titleLabel = new Label("Dashboard");
        titleLabel.getStyleClass().add("page-title");

        String namaUser = (currentUser != null && currentUser.getNama() != null)
                ? currentUser.getNama() : "Pengguna";
        Label subtitleLabel = new Label("Ringkasan HPP & profitabilitas — " + namaUser);
        subtitleLabel.getStyleClass().add("page-subtitle");

        VBox headerBox = new VBox(4, titleLabel, subtitleLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshBtn = new Button("Refresh Data");
        refreshBtn.getStyleClass().add("btn-refresh");
        refreshBtn.setOnAction(e -> muatDataRingkasan());

        HBox topBar = new HBox(12, headerBox, spacer, refreshBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);

        // Kartu Ringkasan (KPI)
        lblTotalProduk = new Label("0");
        lblRataHpp = new Label("Rp 0");
        lblRataMargin = new Label("0,0%");
        lblTotalSimulasi = new Label("0");

        VBox cardProduk = createKpiCard("Total Produk", lblTotalProduk, "Produk terdaftar", false);
        VBox cardHpp = createKpiCard("Rata-rata HPP", lblRataHpp, "Dari riwayat simulasi", false);
        VBox cardMargin = createKpiCard("Rata-rata Margin", lblRataMargin, "Profitabilitas rata-rata", true);
        VBox cardSimulasi = createKpiCard("Simulasi Tersimpan", lblTotalSimulasi, "Riwayat analisis", false);

        HBox kpiRow = new HBox(16, cardProduk, cardHpp, cardMargin, cardSimulasi);
        kpiRow.getChildren().forEach(node -> HBox.setHgrow(node, Priority.ALWAYS));

        lblStatus = new Label("");
        lblStatus.setStyle("-fx-font-size: 12px; -fx-text-fill: #053F5C;");

        // Panel Grafik Batang (Kiri)
        VBox chartCard = new VBox(10);
        chartCard.setPadding(new Insets(16));
        chartCard.getStyleClass().add("panel-box");

        Label chartTitle = new Label("Perbandingan HPP vs Harga Jual");
        chartTitle.getStyleClass().add("section-title");

        barChart = buildBarChart();
        VBox.setVgrow(barChart, Priority.ALWAYS);
        chartCard.getChildren().addAll(chartTitle, barChart);

        // Panel Tabel Riwayat (Kanan)
        VBox tableCard = new VBox(10);
        tableCard.setPadding(new Insets(16));
        tableCard.getStyleClass().add("panel-box");

        Label tableTitle = new Label("Riwayat Simulasi Terakhir");
        tableTitle.getStyleClass().add("section-title");

        tabelSimulasi = buildTabelSimulasi();
        VBox.setVgrow(tabelSimulasi, Priority.ALWAYS);
        tableCard.getChildren().addAll(tableTitle, tabelSimulasi);

        HBox contentRow = new HBox(16, chartCard, tableCard);
        HBox.setHgrow(chartCard, Priority.ALWAYS);
        HBox.setHgrow(tableCard, Priority.ALWAYS);
        chartCard.setPrefWidth(430);
        tableCard.setPrefWidth(520);
        VBox.setVgrow(contentRow, Priority.ALWAYS);

        container.getChildren().addAll(topBar, kpiRow, lblStatus, contentRow);
        return container;
    }

    private VBox createKpiCard(String judul, Label nilaiLabel, String keterangan, boolean accent) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(16));
        card.getStyleClass().add(accent ? "kpi-card-accent" : "kpi-card");

        Label lblJudul = new Label(judul);
        lblJudul.getStyleClass().add(accent ? "kpi-title-light" : "kpi-title");

        nilaiLabel.getStyleClass().add(accent ? "kpi-value-light" : "kpi-value");

        Label lblKet = new Label(keterangan);
        lblKet.getStyleClass().add(accent ? "kpi-desc-light" : "kpi-desc");

        card.getChildren().addAll(lblJudul, nilaiLabel, lblKet);
        return card;
    }

    private BarChart<String, Number> buildBarChart() {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Simulasi / Produk");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Rupiah (Rp)");

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setLegendVisible(true);
        chart.setAnimated(false);
        return chart;
    }

    @SuppressWarnings("unchecked")
    private TableView<SimulasiRow> buildTabelSimulasi() {
        TableView<SimulasiRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Belum ada data simulasi harga tersimpan."));

        TableColumn<SimulasiRow, String> colTanggal = new TableColumn<>("Tanggal");
        colTanggal.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().tanggal));

        TableColumn<SimulasiRow, String> colProduk = new TableColumn<>("Produk");
        colProduk.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().produk));

        TableColumn<SimulasiRow, String> colStrategi = new TableColumn<>("Strategi");
        colStrategi.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().strategi));

        TableColumn<SimulasiRow, String> colHpp = new TableColumn<>("HPP / Unit");
        colHpp.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().hpp));

        TableColumn<SimulasiRow, String> colHarga = new TableColumn<>("Harga Jual");
        colHarga.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().hargaJual));

        TableColumn<SimulasiRow, String> colMargin = new TableColumn<>("Margin");
        colMargin.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().margin));

        table.getColumns().addAll(colTanggal, colProduk, colStrategi, colHpp, colHarga, colMargin);
        return table;
    }

    @SuppressWarnings("unchecked")
    public void muatDataRingkasan() {
        try {
            List<Produk> daftarProduk = produkDAO.ambilSemua();
            List<SimulasiHarga> riwayatSimulasi = simulasiDAO.ambilRiwayat();

            int totalProduk = daftarProduk.size();
            int totalSimulasi = riwayatSimulasi.size();

            BigDecimal totalHpp = BigDecimal.ZERO;
            int countHpp = 0;

            BigDecimal totalMargin = BigDecimal.ZERO;
            int countMargin = 0;

            Map<Integer, String> namaProdukById = new HashMap<>();
            Map<Integer, String> kodeProdukById = new HashMap<>();
            for (Produk p : daftarProduk) {
                namaProdukById.put(p.getId(), p.getKode() + " - " + p.getNama());
                kodeProdukById.put(p.getId(), p.getKode());
            }

            ObservableList<SimulasiRow> rows = FXCollections.observableArrayList();
            XYChart.Series<String, Number> seriesHpp = new XYChart.Series<>();
            seriesHpp.setName("HPP / Unit");

            XYChart.Series<String, Number> seriesHarga = new XYChart.Series<>();
            seriesHarga.setName("Harga Jual");

            // Ambil maksimal 6 simulasi terbaru agar grafik tetap rapi dan mudah dibaca
            int batasChart = Math.min(6, riwayatSimulasi.size());
            List<SimulasiHarga> cuplikanChart = new ArrayList<>(riwayatSimulasi.subList(0, batasChart));
            Collections.reverse(cuplikanChart);

            for (SimulasiHarga s : cuplikanChart) {
                String label = kodeProdukById.getOrDefault(s.getProdukId(), "P-" + s.getProdukId())
                        + " #" + s.getId();
                double hppVal = (s.getHpp() != null) ? s.getHpp().doubleValue() : 0.0;
                double hargaVal = (s.getHargaJual() != null) ? s.getHargaJual().doubleValue() : 0.0;

                seriesHpp.getData().add(new XYChart.Data<>(label, hppVal));
                seriesHarga.getData().add(new XYChart.Data<>(label, hargaVal));
            }

            for (SimulasiHarga s : riwayatSimulasi) {
                if (s.getHpp() != null) {
                    totalHpp = totalHpp.add(s.getHpp());
                    countHpp++;
                }
                if (s.getMarginPersen() != null) {
                    totalMargin = totalMargin.add(s.getMarginPersen());
                    countMargin++;
                }

                String tglStr = (s.getTanggal() != null) ? s.getTanggal().format(TANGGAL_FMT) : "-";
                String prodStr = namaProdukById.getOrDefault(s.getProdukId(), "Produk #" + s.getProdukId());
                String stratStr = (s.getStrategi() != null && !s.getStrategi().isBlank()) ? s.getStrategi() : "-";

                rows.add(new SimulasiRow(
                        tglStr,
                        prodStr,
                        stratStr,
                        formatRupiah(s.getHpp()),
                        formatRupiah(s.getHargaJual()),
                        formatPersen(s.getMarginPersen())
                ));
            }

            BigDecimal rataHpp = (countHpp > 0)
                    ? totalHpp.divide(BigDecimal.valueOf(countHpp), 0, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            BigDecimal rataMargin = (countMargin > 0)
                    ? totalMargin.divide(BigDecimal.valueOf(countMargin), 1, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            lblTotalProduk.setText(String.valueOf(totalProduk));
            lblRataHpp.setText(formatRupiah(rataHpp));
            lblRataMargin.setText(formatPersen(rataMargin));
            lblTotalSimulasi.setText(String.valueOf(totalSimulasi));
            tabelSimulasi.setItems(rows);

            barChart.getData().setAll(seriesHpp, seriesHarga);

            lblStatus.setStyle("-fx-font-size: 12px; -fx-text-fill: #429EBD; -fx-font-weight: bold;");
            lblStatus.setText("Data ringkasan & grafik berhasil dimuat dari database.");
        } catch (SQLException ex) {
            lblStatus.setStyle("-fx-font-size: 12px; -fx-text-fill: #c53030; -fx-font-weight: bold;");
            lblStatus.setText("Gagal memuat data dashboard: " + ex.getMessage());
        }
    }

    private String formatRupiah(BigDecimal nilai) {
        BigDecimal aman = nilai != null ? nilai : BigDecimal.ZERO;
        NumberFormat nf = NumberFormat.getCurrencyInstance(ID_LOCALE);
        nf.setMaximumFractionDigits(0);
        return nf.format(aman);
    }

    private String formatPersen(BigDecimal nilai) {
        BigDecimal aman = nilai != null ? nilai : BigDecimal.ZERO;
        return aman.setScale(1, RoundingMode.HALF_UP).toString().replace('.', ',') + "%";
    }

    private static class SimulasiRow {
        final String tanggal;
        final String produk;
        final String strategi;
        final String hpp;
        final String hargaJual;
        final String margin;

        SimulasiRow(String tanggal, String produk, String strategi, String hpp, String hargaJual, String margin) {
            this.tanggal = tanggal;
            this.produk = produk;
            this.strategi = strategi;
            this.hpp = hpp;
            this.hargaJual = hargaJual;
            this.margin = margin;
        }
    }
}