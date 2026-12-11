/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.view;

import javafx.collections.ObservableList;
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
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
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
        container.setStyle("-fx-background-color: #f5f7fb;");

        Label titleLabel = new Label("Dashboard");
        titleLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #102a43;");

        String namaUser = (currentUser != null && currentUser.getNama() != null)
                ? currentUser.getNama() : "Pengguna";
        Label subtitleLabel = new Label("Ringkasan HPP & profitabilitas — " + namaUser);
        subtitleLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #486581;");

        VBox headerBox = new VBox(4, titleLabel, subtitleLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshBtn = new Button("Refresh Data");
        refreshBtn.setStyle(
                "-fx-background-color: #1e3a8a;"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 8 14;"
                + "-fx-background-radius: 6;"
                + "-fx-cursor: hand;"
        );
        refreshBtn.setOnAction(e -> muatDataRingkasan());

        HBox topBar = new HBox(12, headerBox, spacer, refreshBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);

        lblTotalProduk = new Label("0");
        lblRataHpp = new Label("Rp 0");
        lblRataMargin = new Label("0,0%");
        lblTotalSimulasi = new Label("0");

        VBox cardProduk = createKpiCard("Total Produk", lblTotalProduk, "Produk terdaftar");
        VBox cardHpp = createKpiCard("Rata-rata HPP", lblRataHpp, "Dari riwayat simulasi");
        VBox cardMargin = createKpiCard("Rata-rata Margin", lblRataMargin, "Profitabilitas rata-rata");
        VBox cardSimulasi = createKpiCard("Simulasi Tersimpan", lblTotalSimulasi, "Riwayat analisis");

        HBox kpiRow = new HBox(16, cardProduk, cardHpp, cardMargin, cardSimulasi);
        kpiRow.getChildren().forEach(node -> HBox.setHgrow(node, Priority.ALWAYS));

        lblStatus = new Label("");
        lblStatus.setStyle("-fx-font-size: 12px; -fx-text-fill: #486581;");

        Label tableTitle = new Label("Riwayat Simulasi Terakhir");
        tableTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #102a43;");

        tabelSimulasi = buildTabelSimulasi();
        VBox.setVgrow(tabelSimulasi, Priority.ALWAYS);

        container.getChildren().addAll(topBar, kpiRow, lblStatus, tableTitle, tabelSimulasi);
        return container;
    }

    private VBox createKpiCard(String judul, Label nilaiLabel, String keterangan) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(16));
        card.setStyle(
                "-fx-background-color: #ffffff;"
                + "-fx-background-radius: 10;"
                + "-fx-border-color: #d9e2ec;"
                + "-fx-border-radius: 10;"
        );

        Label lblJudul = new Label(judul);
        lblJudul.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #627d98;");

        nilaiLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #102a43;");

        Label lblKet = new Label(keterangan);
        lblKet.setStyle("-fx-font-size: 11px; -fx-text-fill: #829ab1;");

        card.getChildren().addAll(lblJudul, nilaiLabel, lblKet);
        return card;
    }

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
            for (Produk p : daftarProduk) {
                namaProdukById.put(p.getId(), p.getKode() + " - " + p.getNama());
            }

            ObservableList<SimulasiRow> rows = FXCollections.observableArrayList();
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

            lblStatus.setStyle("-fx-font-size: 12px; -fx-text-fill: #2f855a;");
            lblStatus.setText("Data ringkasan berhasil dimuat dari database.");
        } catch (SQLException ex) {
            lblStatus.setStyle("-fx-font-size: 12px; -fx-text-fill: #c53030;");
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