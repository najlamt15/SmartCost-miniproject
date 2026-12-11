/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.view;

import com.smartcost.dao.ProdukDAO;
import com.smartcost.model.Produk;
import com.smartcost.model.SimulasiHarga;
import com.smartcost.model.User;
import com.smartcost.service.LaporanService;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Platform;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class LaporanExcelView {

    private final User currentUser;
    private final LaporanService laporanService = new LaporanService();
    private final ProdukDAO produkDAO = new ProdukDAO();

    private final VBox root;
    private ComboBox<String> cmbFilterProduk;
    private TableView<LaporanRow> tabelLaporan;
    private Label lblStatus;

    public LaporanExcelView(User currentUser) {
        this.currentUser = currentUser;
        this.root = buildView();
        muatData();
    }

    public Parent getRoot() {
        return root;
    }

    @SuppressWarnings("unchecked")
    private VBox buildView() {
        VBox container = new VBox(14);
        container.setPadding(new Insets(24));
        container.getStyleClass().add("root-dashboard");

        Label title = new Label("Laporan Riwayat Simulasi HPP & Ekspor/Impor Excel");
        title.getStyleClass().add("page-title");

        String namaUser = (currentUser != null && currentUser.getNama() != null)
                ? currentUser.getNama() : "Pengguna";
        Label subtitle = new Label("Filter riwayat simulasi, ekspor (.xlsx), & impor master produk — " + namaUser);
        subtitle.getStyleClass().add("page-subtitle");

        // Toolbar Filter & Aksi Excel
        cmbFilterProduk = new ComboBox<>(FXCollections.observableArrayList("Semua Produk"));
        cmbFilterProduk.setValue("Semua Produk");
        cmbFilterProduk.setPrefWidth(210);

        Button btnFilter = new Button("Terapkan Filter");
        btnFilter.getStyleClass().add("btn-secondary");
        btnFilter.setOnAction(e -> muatData());

        Button btnEkspor = new Button("Ekspor ke Excel (.xlsx)");
        btnEkspor.getStyleClass().add("btn-success");
        btnEkspor.setOnAction(e -> eksporExcel());

        Button btnImpor = new Button("Impor Master Produk (.xlsx)");
        btnImpor.getStyleClass().add("btn-primary");
        btnImpor.setOnAction(e -> imporExcelProduk());

        FlowPane toolbar = new FlowPane(10, 8);
        toolbar.setPadding(new Insets(12));
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("form-bar");
        toolbar.getChildren().addAll(
                new Label("Filter Produk:"),
                cmbFilterProduk,
                btnFilter,
                btnEkspor,
                btnImpor
        );

        lblStatus = new Label("Menyiapkan data laporan...");
        lblStatus.setStyle("-fx-font-size: 12px; -fx-text-fill: #1A6E91; -fx-font-weight: bold;");

        // Kartu Tabel Laporan
        VBox tableCard = new VBox(10);
        tableCard.setPadding(new Insets(14));
        tableCard.getStyleClass().add("panel-box");
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        Label tableTitle = new Label("Pratinjau Riwayat Simulasi");
        tableTitle.getStyleClass().add("section-title");

        tabelLaporan = new TableView<>();
        tabelLaporan.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelLaporan.setPlaceholder(new Label("Belum ada data riwayat simulasi."));
        VBox.setVgrow(tabelLaporan, Priority.ALWAYS);

        TableColumn<LaporanRow, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().id).asObject());

        TableColumn<LaporanRow, Integer> colProdukId = new TableColumn<>("Produk ID");
        colProdukId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().produkId).asObject());

        TableColumn<LaporanRow, Integer> colVolume = new TableColumn<>("Volume");
        colVolume.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().volume).asObject());

        TableColumn<LaporanRow, String> colBiayaTetap = new TableColumn<>("Biaya Tetap");
        colBiayaTetap.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().biayaTetap));

        TableColumn<LaporanRow, String> colBiayaVar = new TableColumn<>("Biaya Var/Unit");
        colBiayaVar.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().biayaVarUnit));

        TableColumn<LaporanRow, String> colHpp = new TableColumn<>("HPP");
        colHpp.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().hpp));

        TableColumn<LaporanRow, String> colStrategi = new TableColumn<>("Strategi");
        colStrategi.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().strategi));

        TableColumn<LaporanRow, String> colHargaJual = new TableColumn<>("Harga Jual");
        colHargaJual.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().hargaJual));

        TableColumn<LaporanRow, String> colMargin = new TableColumn<>("Margin (%)");
        colMargin.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().marginPersen));

        TableColumn<LaporanRow, Integer> colBep = new TableColumn<>("BEP (Unit)");
        colBep.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().bepUnit).asObject());

        TableColumn<LaporanRow, Integer> colQMin = new TableColumn<>("Q_min");
        colQMin.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().qMin).asObject());

        tabelLaporan.getColumns().addAll(
                colId, colProdukId, colVolume, colBiayaTetap, colBiayaVar,
                colHpp, colStrategi, colHargaJual, colMargin, colBep, colQMin
        );

        tableCard.getChildren().addAll(tableTitle, tabelLaporan);
        container.getChildren().addAll(title, subtitle, toolbar, lblStatus, tableCard);
        return container;
    }

    public void muatData() {
        try {
            String pilihanSebelumnya = cmbFilterProduk.getValue();
            List<String> opsiFilter = new ArrayList<>();
            opsiFilter.add("Semua Produk");
            for (Produk p : laporanService.getSemuaProduk()) {
                opsiFilter.add(p.getId() + " - " + p.getNama());
            }
            cmbFilterProduk.setItems(FXCollections.observableArrayList(opsiFilter));
            if (pilihanSebelumnya != null && opsiFilter.contains(pilihanSebelumnya)) {
                cmbFilterProduk.setValue(pilihanSebelumnya);
            } else {
                cmbFilterProduk.setValue("Semua Produk");
            }

            String pilihan = cmbFilterProduk.getValue();
            List<SimulasiHarga> list;
            if ("Semua Produk".equals(pilihan)) {
                list = laporanService.getSemuaRiwayatSimulasi();
            } else {
                int prodId = Integer.parseInt(pilihan.split(" - ")[0].trim());
                list = laporanService.getRiwayatSimulasiByProduk(prodId);
            }

            List<LaporanRow> rows = new ArrayList<>();
            for (SimulasiHarga s : list) {
                rows.add(new LaporanRow(
                        s.getId(),
                        s.getProdukId(),
                        s.getVolume(),
                        safeObj(s.getBiayaTetap()),
                        safeObj(s.getBiayaVariabelPerUnit()),
                        safeObj(s.getHpp()),
                        safeObj(s.getStrategi()),
                        safeObj(s.getHargaJual()),
                        safeObj(s.getMarginPersen()),
                        s.getBepUnit(),
                        s.getTargetPenjualanMin()
                ));
            }
            tabelLaporan.setItems(FXCollections.observableArrayList(rows));
            setStatus("Menampilkan " + rows.size() + " baris riwayat simulasi.", false);
        } catch (Exception ex) {
            setStatus("Gagal memuat laporan: " + ex.getMessage(), true);
            showError("Gagal memuat laporan: " + ex.getMessage());
        }
    }

    private void eksporExcel() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Simpan Laporan Excel");
        chooser.setInitialFileName("Laporan_SmartCost.xlsx");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Excel Workbook (*.xlsx)", "*.xlsx")
        );

        File file = chooser.showSaveDialog(root.getScene() != null ? root.getScene().getWindow() : null);
        if (file == null) {
            return;
        }

        List<LaporanRow> snapshotRows = new ArrayList<>(tabelLaporan.getItems());
        String[] headers = {
            "ID", "Produk ID", "Volume", "Biaya Tetap", "Biaya Var/Unit",
            "HPP", "Strategi", "Harga Jual", "Margin (%)", "BEP (Unit)", "Q_min"
        };

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                try (Workbook wb = new XSSFWorkbook(); FileOutputStream out = new FileOutputStream(file)) {
                    Sheet sheet = wb.createSheet("Riwayat Simulasi");
                    Row headerRow = sheet.createRow(0);
                    for (int c = 0; c < headers.length; c++) {
                        headerRow.createCell(c).setCellValue(headers[c]);
                    }

                    for (int r = 0; r < snapshotRows.size(); r++) {
                        LaporanRow item = snapshotRows.get(r);
                        Row row = sheet.createRow(r + 1);
                        row.createCell(0).setCellValue(item.id);
                        row.createCell(1).setCellValue(item.produkId);
                        row.createCell(2).setCellValue(item.volume);
                        row.createCell(3).setCellValue(item.biayaTetap);
                        row.createCell(4).setCellValue(item.biayaVarUnit);
                        row.createCell(5).setCellValue(item.hpp);
                        row.createCell(6).setCellValue(item.strategi);
                        row.createCell(7).setCellValue(item.hargaJual);
                        row.createCell(8).setCellValue(item.marginPersen);
                        row.createCell(9).setCellValue(item.bepUnit);
                        row.createCell(10).setCellValue(item.qMin);
                    }
                    wb.write(out);
                }
                return null;
            }
        };

        task.setOnSucceeded(e -> {
            setStatus("Berhasil ekspor ke: " + file.getAbsolutePath(), false);
            showInfo("Berhasil ekspor ke: " + file.getAbsolutePath());
        });

        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            String msg = ex != null ? ex.getMessage() : "Kesalahan tidak diketahui";
            setStatus("Gagal ekspor Excel: " + msg, true);
            showError("Gagal ekspor Excel: " + msg);
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void imporExcelProduk() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Pilih File Excel Master Produk");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Excel Workbook (*.xlsx)", "*.xlsx")
        );

        File file = chooser.showOpenDialog(root.getScene() != null ? root.getScene().getWindow() : null);
        if (file == null) {
            return;
        }

        Task<Integer> task = new Task<>() {
            @Override
            protected Integer call() throws Exception {
                int sukses = 0;
                try (FileInputStream in = new FileInputStream(file); Workbook wb = new XSSFWorkbook(in)) {
                    Sheet sheet = wb.getSheetAt(0);
                    for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                        Row r = sheet.getRow(i);
                        if (r == null || r.getCell(0) == null) {
                            continue;
                        }
                        String kode = getCellAsString(r.getCell(0)).trim();
                        if (kode.isEmpty()) {
                            continue;
                        }
                        String nama = getCellAsString(r.getCell(1)).trim();
                        String satuan = getCellAsString(r.getCell(2)).trim();
                        int vol = parseIntCell(r.getCell(3));

                        produkDAO.simpan(new Produk(0, kode, nama, satuan, vol));
                        sukses++;
                    }
                }
                return sukses;
            }
        };

        task.setOnSucceeded(e -> {
            int jumlah = task.getValue();
            setStatus("Berhasil mengimpor " + jumlah + " produk dari Excel.", false);
            Platform.runLater(this::muatData);
            showInfo("Berhasil mengimpor " + jumlah + " produk dari Excel!");
        });

        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            String msg = ex != null ? ex.getMessage() : "Kesalahan tidak diketahui";
            setStatus("Gagal impor Excel: " + msg, true);
            showError("Gagal impor Excel (Format kolom: Kode | Nama | Satuan | Volume): " + msg);
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private String getCellAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            double d = cell.getNumericCellValue();
            if (d == Math.rint(d)) {
                return String.valueOf((long) d);
            }
            return String.valueOf(d);
        }
        return cell.toString();
    }

    private int parseIntCell(Cell cell) {
        if (cell == null) {
            return 0;
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            return (int) cell.getNumericCellValue();
        }
        String raw = cell.toString().trim();
        if (raw.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(raw.replaceAll("[^0-9-]", ""));
    }

    private String safeObj(Object val) {
        return val != null ? val.toString() : "";
    }

    private void setStatus(String pesan, boolean isError) {
        lblStatus.setText(pesan);
        lblStatus.setStyle(isError
                ? "-fx-font-size: 12px; -fx-text-fill: #C44536; -fx-font-weight: bold;"
                : "-fx-font-size: 12px; -fx-text-fill: #1A6E91; -fx-font-weight: bold;");
    }

    private void attachIcon(Alert alert) {
        if (alert == null || alert.getDialogPane().getScene() == null) {
            return;
        }
        if (alert.getDialogPane().getScene().getWindow() instanceof Stage dialogStage) {
            try (InputStream stream = getClass().getResourceAsStream("/images/SmartCost.png")) {
                if (stream != null) {
                    dialogStage.getIcons().add(new Image(stream));
                }
            } catch (Exception ignored) {
            }
        }
    }

    private void showError(String pesan) {
        Alert alert = new Alert(Alert.AlertType.ERROR, pesan, ButtonType.OK);
        alert.setHeaderText("Terjadi Kesalahan");
        attachIcon(alert);
        alert.showAndWait();
    }

    private void showInfo(String pesan) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, pesan, ButtonType.OK);
        alert.setHeaderText("Informasi");
        attachIcon(alert);
        alert.showAndWait();
    }

    private static class LaporanRow {
        final int id;
        final int produkId;
        final int volume;
        final String biayaTetap;
        final String biayaVarUnit;
        final String hpp;
        final String strategi;
        final String hargaJual;
        final String marginPersen;
        final int bepUnit;
        final int qMin;

        LaporanRow(
                int id, int produkId, int volume, String biayaTetap, String biayaVarUnit,
                String hpp, String strategi, String hargaJual, String marginPersen,
                int bepUnit, int qMin
        ) {
            this.id = id;
            this.produkId = produkId;
            this.volume = volume;
            this.biayaTetap = biayaTetap;
            this.biayaVarUnit = biayaVarUnit;
            this.hpp = hpp;
            this.strategi = strategi;
            this.hargaJual = hargaJual;
            this.marginPersen = marginPersen;
            this.bepUnit = bepUnit;
            this.qMin = qMin;
        }
    }
}
