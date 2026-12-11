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
import java.io.InputStream;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SmartFeatureView {

    private static final Locale ID_LOCALE = new Locale("id", "ID");

    private final User currentUser;
    private final ProdukDAO produkDAO = new ProdukDAO();
    private final KomponenBiayaDAO komponenDAO = new KomponenBiayaDAO();
    private final BiayaDAO biayaDAO = new BiayaDAO();
    private final AnalisisService analisisService = new AnalisisService();
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(ID_LOCALE);
    private final Map<Integer, KomponenBiaya> mapKomponen = new HashMap<>();

    private final VBox root;
    private ComboBox<Produk> cmbProduk;
    private TextField txtPeriode;
    private ComboBox<String> cmbStrategi;
    private TextField txtPersenStrategi;
    private TextField txtTargetLaba;
    private TextField txtKenaikanBiaya;
    private Label lblStatus;

    private Label lblNormalHPP;
    private Label lblNormalHarga;
    private Label lblNormalMargin;
    private Label lblNormalBEP;
    private Label lblNormalQMin;

    private Label lblSimHPP;
    private Label lblSimHarga;
    private Label lblSimMargin;
    private Label lblSimBEP;
    private Label lblSimQMin;

    private HasilAnalisis hasilTerakhir;

    public SmartFeatureView(User currentUser) {
        this.currentUser = currentUser;
        this.rupiah.setMaximumFractionDigits(0);
        this.root = buildView();
        muatProduk();
    }

    public Parent getRoot() {
        return root;
    }

    private VBox buildView() {
        VBox container = new VBox(16);
        container.setPadding(new Insets(24));
        container.getStyleClass().add("root-dashboard");

        Label title = new Label("Smart Feature & Simulasi What-If");
        title.getStyleClass().add("page-title");

        String namaUser = (currentUser != null && currentUser.getNama() != null)
                ? currentUser.getNama() : "Pengguna";
        Label subtitle = new Label("Rekomendasi harga, BEP, target penjualan & simulasi kenaikan biaya — " + namaUser);
        subtitle.getStyleClass().add("page-subtitle");

        VBox headerBox = new VBox(4, title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnMuatUlang = new Button("Muat Ulang Master");
        btnMuatUlang.getStyleClass().add("btn-secondary");
        btnMuatUlang.setOnAction(e -> muatProduk());

        HBox topBar = new HBox(12, headerBox, spacer, btnMuatUlang);
        topBar.setAlignment(Pos.CENTER_LEFT);

        // Form Parameter Analisis & Simulasi
        GridPane formGrid = new GridPane();
        formGrid.setHgap(12);
        formGrid.setVgap(10);
        formGrid.setPadding(new Insets(14));
        formGrid.getStyleClass().add("form-bar");

        for (int i = 0; i < 4; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(25);
            formGrid.getColumnConstraints().add(cc);
        }

        cmbProduk = new ComboBox<>();
        cmbProduk.setMaxWidth(Double.MAX_VALUE);

        txtPeriode = new TextField(LocalDate.now().toString().substring(0, 7));
        txtPeriode.setPromptText("YYYY-MM");
        txtPeriode.setMaxWidth(Double.MAX_VALUE);

        cmbStrategi = new ComboBox<>(FXCollections.observableArrayList("MARKUP", "TARGET_MARGIN"));
        cmbStrategi.setValue("MARKUP");
        cmbStrategi.setMaxWidth(Double.MAX_VALUE);

        txtPersenStrategi = new TextField("30");
        txtPersenStrategi.setPromptText("Contoh: 30");
        txtPersenStrategi.setMaxWidth(Double.MAX_VALUE);

        txtTargetLaba = new TextField("2000000");
        txtTargetLaba.setPromptText("Nominal Rp");
        txtTargetLaba.setMaxWidth(Double.MAX_VALUE);

        txtKenaikanBiaya = new TextField("15");
        txtKenaikanBiaya.setPromptText("Persen kenaikan");
        txtKenaikanBiaya.setMaxWidth(Double.MAX_VALUE);

        Button btnAnalisis = new Button("Jalankan Analisis & Simulasi");
        btnAnalisis.getStyleClass().add("btn-primary");
        btnAnalisis.setMaxWidth(Double.MAX_VALUE);
        btnAnalisis.setOnAction(e -> jalankanAnalisis());

        Button btnSimpanSimulasi = new Button("Simpan Hasil ke Riwayat");
        btnSimpanSimulasi.getStyleClass().add("btn-success");
        btnSimpanSimulasi.setMaxWidth(Double.MAX_VALUE);
        btnSimpanSimulasi.setOnAction(e -> simpanKeRiwayat());

        formGrid.add(wrapField("Produk:", cmbProduk), 0, 0);
        formGrid.add(wrapField("Periode Biaya (YYYY-MM):", txtPeriode), 1, 0);
        formGrid.add(wrapField("Strategi Penetapan Harga:", cmbStrategi), 2, 0);
        formGrid.add(wrapField("Persen Markup / Margin (%):", txtPersenStrategi), 3, 0);

        formGrid.add(wrapField("Target Laba (Rp):", txtTargetLaba), 0, 1);
        formGrid.add(wrapField("Simulasi Biaya Naik (%):", txtKenaikanBiaya), 1, 1);
        formGrid.add(wrapField("Aksi Analisis:", btnAnalisis), 2, 1);
        formGrid.add(wrapField("Aksi Riwayat:", btnSimpanSimulasi), 3, 1);

        lblStatus = new Label("Pilih produk & periode lalu klik Jalankan Analisis & Simulasi.");
        lblStatus.setStyle("-fx-font-size: 12px; -fx-text-fill: #1A6E91; -fx-font-weight: bold;");

        // Kartu Perbandingan Kondisi Normal vs Simulasi What-If
        lblNormalHPP = new Label("-");
        lblNormalHarga = new Label("-");
        lblNormalMargin = new Label("-");
        lblNormalBEP = new Label("-");
        lblNormalQMin = new Label("-");

        lblSimHPP = new Label("-");
        lblSimHarga = new Label("-");
        lblSimMargin = new Label("-");
        lblSimBEP = new Label("-");
        lblSimQMin = new Label("-");

        VBox cardNormal = buatKartuAnalisis(
                "Kondisi Normal (Saat Ini)",
                false,
                lblNormalHPP, lblNormalHarga, lblNormalMargin, lblNormalBEP, lblNormalQMin
        );
        VBox cardSimulasi = buatKartuAnalisis(
                "Simulasi What-If (Kenaikan Biaya)",
                true,
                lblSimHPP, lblSimHarga, lblSimMargin, lblSimBEP, lblSimQMin
        );

        HBox compareRow = new HBox(16, cardNormal, cardSimulasi);
        HBox.setHgrow(cardNormal, Priority.ALWAYS);
        HBox.setHgrow(cardSimulasi, Priority.ALWAYS);
        VBox.setVgrow(compareRow, Priority.ALWAYS);

        container.getChildren().addAll(topBar, formGrid, lblStatus, compareRow);
        return container;
    }

    private VBox wrapField(String labelText, javafx.scene.Node control) {
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #022334;");
        return new VBox(4, lbl, control);
    }

    private VBox buatKartuAnalisis(
            String judul,
            boolean accent,
            Label hpp,
            Label harga,
            Label margin,
            Label bep,
            Label qmin
    ) {
        VBox card = new VBox(14);
        card.setPadding(new Insets(18, 20, 18, 20));
        card.getStyleClass().add(accent ? "kpi-card-accent" : "panel-box");

        Label lblJudul = new Label(judul);
        lblJudul.setStyle(accent
                ? "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #FFB703;"
                : "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #022334;");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        VBox.setVgrow(grid, Priority.ALWAYS);

        ColumnConstraints colLeft = new ColumnConstraints();
        colLeft.setPercentWidth(48);
        ColumnConstraints colRight = new ColumnConstraints();
        colRight.setPercentWidth(52);
        grid.getColumnConstraints().addAll(colLeft, colRight);

        addMetricRow(grid, 0, "HPP per Unit:", hpp, accent);
        addMetricRow(grid, 1, "Rekomendasi Harga Jual:", harga, accent);
        addMetricRow(grid, 2, "Margin Keuntungan:", margin, accent);
        addMetricRow(grid, 3, "Titik Impas (BEP):", bep, accent);
        addMetricRow(grid, 4, "Target Penjualan Minimal:", qmin, accent);

        card.getChildren().addAll(lblJudul, grid);
        return card;
    }

    private void addMetricRow(GridPane grid, int row, String labelText, Label valueLabel, boolean accent) {
        Label lbl = new Label(labelText);
        lbl.setStyle(accent
                ? "-fx-font-size: 13px; -fx-text-fill: #DDF0F7;"
                : "-fx-font-size: 13px; -fx-text-fill: #4B6E82;");

        valueLabel.setStyle(accent
                ? "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;"
                : "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #022334;");
        valueLabel.setWrapText(true);

        grid.add(lbl, 0, row);
        grid.add(valueLabel, 1, row);
    }

    public void muatProduk() {
        try {
            Produk produkSebelumnya = cmbProduk.getValue();
            List<Produk> daftarProduk = produkDAO.ambilSemua();
            cmbProduk.setItems(FXCollections.observableArrayList(daftarProduk));

            if (!daftarProduk.isEmpty()) {
                Produk cocok = null;
                if (produkSebelumnya != null) {
                    for (Produk p : daftarProduk) {
                        if (p.getId() == produkSebelumnya.getId()) {
                            cocok = p;
                            break;
                        }
                    }
                }
                cmbProduk.setValue(cocok != null ? cocok : daftarProduk.get(0));
            } else {
                cmbProduk.setValue(null);
            }

            mapKomponen.clear();
            for (KomponenBiaya kb : komponenDAO.ambilSemua()) {
                mapKomponen.put(kb.getId(), kb);
            }
            setStatus("Data produk & komponen biaya siap untuk analisis.", false);
        } catch (Exception ex) {
            setStatus("Gagal memuat produk: " + ex.getMessage(), true);
            showError("Gagal memuat produk: " + ex.getMessage());
        }
    }

    private List<Biaya> ambilDaftarBiayaProduk(Produk p) throws Exception {
        List<PencatatanBiaya> list = biayaDAO.ambilByProdukDanPeriode(p.getId(), txtPeriode.getText().trim());
        int vol = Math.max(1, p.getVolumeBulanan());
        List<Biaya> daftar = new ArrayList<>();

        for (PencatatanBiaya pb : list) {
            double val = pb.getNominal() != null ? pb.getNominal().doubleValue() : 0.0;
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
        Produk produk = cmbProduk.getValue();
        if (produk == null) {
            showError("Pilih produk terlebih dahulu.");
            return;
        }
        try {
            List<Biaya> daftarBiaya = ambilDaftarBiayaProduk(produk);
            if (daftarBiaya.isEmpty()) {
                showError("Belum ada catatan biaya untuk produk & periode ini. Catat di menu Transaksi & HPP dulu!");
                return;
            }

            int vol = Math.max(1, produk.getVolumeBulanan());
            double persen = Double.parseDouble(txtPersenStrategi.getText().trim());
            double targetLaba = Double.parseDouble(txtTargetLaba.getText().trim());
            double naikPersen = Double.parseDouble(txtKenaikanBiaya.getText().trim());

            StrategiHarga strategi = "MARKUP".equals(cmbStrategi.getValue())
                    ? new MarkupStrategi() : new TargetMarginStrategi();

            hasilTerakhir = analisisService.analisisLengkap(daftarBiaya, vol, strategi, persen, targetLaba);
            HasilAnalisis simulasi = analisisService.simulasiKenaikanBiaya(
                    daftarBiaya, vol, strategi, persen, targetLaba, naikPersen
            );

            String satuan = (produk.getSatuan() != null && !produk.getSatuan().isBlank())
                    ? produk.getSatuan() : "Unit";

            lblNormalHPP.setText(rupiah.format(hasilTerakhir.getHpp()));
            lblNormalHarga.setText(rupiah.format(hasilTerakhir.getHarga()));
            lblNormalMargin.setText(String.format(ID_LOCALE, "%.2f%%", hasilTerakhir.getMargin()));
            lblNormalBEP.setText(hasilTerakhir.getBepUnit() + " " + satuan + " (" + rupiah.format(hasilTerakhir.getBepRupiah()) + ")");
            lblNormalQMin.setText(hasilTerakhir.getqMin() + " " + satuan);

            lblSimHPP.setText(rupiah.format(simulasi.getHpp()));
            lblSimHarga.setText(rupiah.format(simulasi.getHarga()));
            lblSimMargin.setText(String.format(ID_LOCALE, "%.2f%%", simulasi.getMargin()));
            lblSimBEP.setText(simulasi.getBepUnit() + " " + satuan + " (" + rupiah.format(simulasi.getBepRupiah()) + ")");
            lblSimQMin.setText(simulasi.getqMin() + " " + satuan);

            setStatus("Analisis & simulasi kenaikan biaya " + naikPersen + "% berhasil dijalankan.", false);
        } catch (Exception ex) {
            setStatus("Gagal menjalankan analisis: " + ex.getMessage(), true);
            showError("Error analisis: " + ex.getMessage());
        }
    }

    private void simpanKeRiwayat() {
        Produk produk = cmbProduk.getValue();
        if (produk == null || hasilTerakhir == null) {
            showError("Jalankan analisis terlebih dahulu sebelum menyimpan ke riwayat!");
            return;
        }
        try {
            List<Biaya> daftarBiaya = ambilDaftarBiayaProduk(produk);
            int vol = Math.max(1, produk.getVolumeBulanan());
            double persen = Double.parseDouble(txtPersenStrategi.getText().trim());
            int uid = (currentUser != null && currentUser.getId() > 0) ? currentUser.getId() : 1;

            analisisService.simpanHasilSimulasi(
                    produk.getId(),
                    vol,
                    daftarBiaya,
                    cmbStrategi.getValue(),
                    persen,
                    hasilTerakhir,
                    null,
                    uid
            );
            setStatus("Hasil simulasi berhasil disimpan ke riwayat database.", false);
            Alert info = new Alert(Alert.AlertType.INFORMATION, "Hasil simulasi berhasil disimpan ke database!", ButtonType.OK);
            info.setHeaderText("Berhasil");
            attachIcon(info);
            info.showAndWait();
        } catch (Exception ex) {
            setStatus("Gagal menyimpan riwayat: " + ex.getMessage(), true);
            showError("Gagal menyimpan riwayat: " + ex.getMessage());
        }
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
}
