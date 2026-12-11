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
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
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
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class TransaksiHppView {

    private static final Locale ID_LOCALE = new Locale("id", "ID");

    private final User currentUser;
    private final ProdukDAO produkDAO = new ProdukDAO();
    private final KomponenBiayaDAO komponenDAO = new KomponenBiayaDAO();
    private final BiayaDAO biayaDAO = new BiayaDAO();
    private final HitungService hitungService = new HitungService();
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(ID_LOCALE);
    private final Map<Integer, KomponenBiaya> mapKomponen = new HashMap<>();

    private final VBox root;
    private ComboBox<Produk> cmbProduk;
    private ComboBox<KomponenBiaya> cmbKomponen;
    private TextField txtPeriode;
    private TextField txtJumlah;
    private TextField txtVolume;
    private Label lblStatus;
    private Label lblHasilTotalBiaya;
    private Label lblHasilHPP;
    private TableView<BiayaRow> tabelBiaya;

    public TransaksiHppView(User currentUser) {
        this.currentUser = currentUser;
        this.rupiah.setMaximumFractionDigits(0);
        this.root = buildView();
        muatDropdown();
    }

    public Parent getRoot() {
        return root;
    }

    @SuppressWarnings("unchecked")
    private VBox buildView() {
        VBox container = new VBox(16);
        container.setPadding(new Insets(24));
        container.getStyleClass().add("root-dashboard");

        Label title = new Label("Pencatatan Biaya Produksi & Perhitungan HPP");
        title.getStyleClass().add("page-title");

        String namaUser = (currentUser != null && currentUser.getNama() != null)
                ? currentUser.getNama() : "Pengguna";
        Label subtitle = new Label("Catat biaya per periode & hitung HPP per unit — " + namaUser);
        subtitle.getStyleClass().add("page-subtitle");

        VBox headerBox = new VBox(4, title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnMuatUlang = new Button("Muat Ulang Master");
        btnMuatUlang.getStyleClass().add("btn-secondary");
        btnMuatUlang.setOnAction(e -> muatDropdown());

        HBox topBar = new HBox(12, headerBox, spacer, btnMuatUlang);
        topBar.setAlignment(Pos.CENTER_LEFT);

        // Form Input Biaya & HPP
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

        cmbKomponen = new ComboBox<>();
        cmbKomponen.setMaxWidth(Double.MAX_VALUE);

        txtJumlah = new TextField();
        txtJumlah.setPromptText("Contoh: 500000");
        txtJumlah.setMaxWidth(Double.MAX_VALUE);

        txtVolume = new TextField("100");
        txtVolume.setPromptText("Jumlah unit");
        txtVolume.setMaxWidth(Double.MAX_VALUE);

        cmbProduk.setOnAction(e -> {
            Produk p = cmbProduk.getValue();
            if (p != null) {
                txtVolume.setText(String.valueOf(p.getVolumeBulanan()));
                muatTabelBiaya();
            }
        });

        txtPeriode.setOnAction(e -> muatTabelBiaya());

        Button btnCatat = new Button("+ Catat Biaya");
        btnCatat.getStyleClass().add("btn-primary");
        btnCatat.setMaxWidth(Double.MAX_VALUE);
        btnCatat.setOnAction(e -> simpanBiaya());

        Button btnHitungHPP = new Button("Hitung HPP Sekarang");
        btnHitungHPP.getStyleClass().add("btn-success");
        btnHitungHPP.setMaxWidth(Double.MAX_VALUE);
        btnHitungHPP.setOnAction(e -> hitungHPPProduk());

        formGrid.add(wrapField("Pilih Produk:", cmbProduk), 0, 0);
        formGrid.add(wrapField("Periode (YYYY-MM):", txtPeriode), 1, 0);
        formGrid.add(wrapField("Komponen Biaya:", cmbKomponen), 2, 0);
        formGrid.add(wrapField("Nominal Biaya (Rp):", txtJumlah), 3, 0);

        formGrid.add(wrapField("Volume Produksi (Unit):", txtVolume), 0, 1);
        formGrid.add(new Region(), 1, 1);
        formGrid.add(wrapField("Aksi Pencatatan:", btnCatat), 2, 1);
        formGrid.add(wrapField("Aksi Perhitungan:", btnHitungHPP), 3, 1);

        lblStatus = new Label("Pilih produk dan periode untuk melihat biaya tercatat.");
        lblStatus.setStyle("-fx-font-size: 12px; -fx-text-fill: #1A6E91; -fx-font-weight: bold;");

        // Tabel Riwayat Biaya
        VBox tableCard = new VBox(10);
        tableCard.setPadding(new Insets(14));
        tableCard.getStyleClass().add("panel-box");
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        Label tableTitle = new Label("Daftar Biaya Tercatat pada Periode");
        tableTitle.getStyleClass().add("section-title");

        tabelBiaya = new TableView<>();
        tabelBiaya.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelBiaya.setPlaceholder(new Label("Belum ada pencatatan biaya untuk produk & periode ini."));
        VBox.setVgrow(tabelBiaya, Priority.ALWAYS);

        TableColumn<BiayaRow, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().id).asObject());

        TableColumn<BiayaRow, Integer> colProdukId = new TableColumn<>("Produk ID");
        colProdukId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().produkId).asObject());

        TableColumn<BiayaRow, String> colKomponen = new TableColumn<>("Komponen");
        colKomponen.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().komponen));

        TableColumn<BiayaRow, String> colJenis = new TableColumn<>("Jenis");
        colJenis.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().jenis));

        TableColumn<BiayaRow, String> colNominal = new TableColumn<>("Nominal (Rp)");
        colNominal.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().nominal));

        TableColumn<BiayaRow, String> colPeriode = new TableColumn<>("Periode");
        colPeriode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().periode));

        tabelBiaya.getColumns().addAll(colId, colProdukId, colKomponen, colJenis, colNominal, colPeriode);
        tableCard.getChildren().addAll(tableTitle, tabelBiaya);

        // Kartu Hasil Perhitungan
        lblHasilTotalBiaya = new Label("Rp 0");
        lblHasilHPP = new Label("Rp 0 / unit");

        VBox cardTotal = createResultCard(
                "Total Biaya Produksi Periode Ini",
                lblHasilTotalBiaya,
                false
        );
        VBox cardHpp = createResultCard(
                "Harga Pokok Produksi (HPP) per Unit",
                lblHasilHPP,
                true
        );

        HBox hasilRow = new HBox(16, cardTotal, cardHpp);
        HBox.setHgrow(cardTotal, Priority.ALWAYS);
        HBox.setHgrow(cardHpp, Priority.ALWAYS);

        container.getChildren().addAll(topBar, formGrid, lblStatus, tableCard, hasilRow);
        return container;
    }

    private VBox wrapField(String labelText, javafx.scene.Node control) {
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #022334;");
        return new VBox(4, lbl, control);
    }

    private VBox createResultCard(String judul, Label lblNilai, boolean accent) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(14, 18, 14, 18));
        card.getStyleClass().add(accent ? "kpi-card-accent" : "kpi-card");

        Label lblJudul = new Label(judul);
        lblJudul.getStyleClass().add(accent ? "kpi-title-light" : "kpi-title");

        lblNilai.getStyleClass().add(accent ? "kpi-value-light" : "kpi-value");

        card.getChildren().addAll(lblJudul, lblNilai);
        return card;
    }

    public void muatDropdown() {
        try {
            Produk produkTerpilihSebelumnya = cmbProduk.getValue();
            List<Produk> daftarProduk = produkDAO.ambilSemua();
            cmbProduk.setItems(FXCollections.observableArrayList(daftarProduk));

            if (!daftarProduk.isEmpty()) {
                Produk cocok = null;
                if (produkTerpilihSebelumnya != null) {
                    for (Produk p : daftarProduk) {
                        if (p.getId() == produkTerpilihSebelumnya.getId()) {
                            cocok = p;
                            break;
                        }
                    }
                }
                Produk aktif = (cocok != null) ? cocok : daftarProduk.get(0);
                cmbProduk.setValue(aktif);
                txtVolume.setText(String.valueOf(aktif.getVolumeBulanan()));
            } else {
                cmbProduk.setValue(null);
            }

            List<KomponenBiaya> daftarKomponen = komponenDAO.ambilSemua();
            mapKomponen.clear();
            for (KomponenBiaya kb : daftarKomponen) {
                mapKomponen.put(kb.getId(), kb);
            }
            cmbKomponen.setItems(FXCollections.observableArrayList(daftarKomponen));
            if (!daftarKomponen.isEmpty()) {
                cmbKomponen.setValue(daftarKomponen.get(0));
            } else {
                cmbKomponen.setValue(null);
            }

            muatTabelBiaya();
            setStatus("Data produk & komponen biaya berhasil dimuat.", false);
        } catch (Exception ex) {
            setStatus("Gagal memuat data master: " + ex.getMessage(), true);
            showError("Gagal memuat data master: " + ex.getMessage());
        }
    }

    private void muatTabelBiaya() {
        tabelBiaya.getItems().clear();
        Produk produk = cmbProduk.getValue();
        if (produk == null) {
            return;
        }
        try {
            String periode = txtPeriode.getText().trim();
            List<PencatatanBiaya> list = biayaDAO.ambilByProdukDanPeriode(produk.getId(), periode);
            List<BiayaRow> rows = new ArrayList<>();

            for (PencatatanBiaya pb : list) {
                KomponenBiaya kb = mapKomponen.get(pb.getKomponenId());
                String namaKomp = (kb != null) ? kb.getNama() : "Komponen #" + pb.getKomponenId();
                String jenis = (kb != null) ? kb.getJenis() : "VARIABEL";
                String nomStr = pb.getNominal() != null ? rupiah.format(pb.getNominal()) : rupiah.format(0);

                rows.add(new BiayaRow(
                        pb.getId(),
                        pb.getProdukId(),
                        namaKomp,
                        jenis,
                        nomStr,
                        pb.getPeriode()
                ));
            }
            tabelBiaya.setItems(FXCollections.observableArrayList(rows));
        } catch (Exception ex) {
            setStatus("Gagal memuat riwayat biaya: " + ex.getMessage(), true);
            showError("Gagal memuat riwayat biaya: " + ex.getMessage());
        }
    }

    private void simpanBiaya() {
        Produk produk = cmbProduk.getValue();
        KomponenBiaya komponen = cmbKomponen.getValue();
        if (produk == null || komponen == null) {
            showError("Pilih produk dan komponen biaya terlebih dahulu!");
            return;
        }
        try {
            BigDecimal nominal = new BigDecimal(txtJumlah.getText().trim());
            int uid = (currentUser != null && currentUser.getId() > 0) ? currentUser.getId() : 1;

            PencatatanBiaya pb = new PencatatanBiaya();
            pb.setTanggal(LocalDate.now());
            pb.setPeriode(txtPeriode.getText().trim());
            pb.setProdukId(produk.getId());
            pb.setKomponenId(komponen.getId());
            pb.setTenagaKerjaId(null);
            pb.setNominal(nominal);
            pb.setUserId(uid);

            biayaDAO.simpan(pb);
            txtJumlah.clear();
            muatTabelBiaya();
            hitungHPPProduk();
            setStatus("Pencatatan biaya berhasil disimpan dan HPP diperbarui.", false);
        } catch (Exception ex) {
            showError("Gagal menyimpan biaya: " + ex.getMessage());
        }
    }

    private void hitungHPPProduk() {
        Produk produk = cmbProduk.getValue();
        if (produk == null) {
            return;
        }
        try {
            int volume = Integer.parseInt(txtVolume.getText().trim());
            String periode = txtPeriode.getText().trim();
            List<PencatatanBiaya> list = biayaDAO.ambilByProdukDanPeriode(produk.getId(), periode);

            List<Biaya> daftarBiaya = new ArrayList<>();
            for (PencatatanBiaya pb : list) {
                double val = pb.getNominal() != null ? pb.getNominal().doubleValue() : 0.0;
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
            String satuan = (produk.getSatuan() != null && !produk.getSatuan().isBlank())
                    ? produk.getSatuan() : "unit";

            lblHasilTotalBiaya.setText(rupiah.format(totalBiaya));
            lblHasilHPP.setText(rupiah.format(hpp) + " / " + satuan);
            setStatus("Perhitungan HPP selesai untuk volume " + volume + " " + satuan + ".", false);
        } catch (Exception ex) {
            showError("Gagal menghitung HPP: " + ex.getMessage());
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

    private static class BiayaRow {
        final int id;
        final int produkId;
        final String komponen;
        final String jenis;
        final String nominal;
        final String periode;

        BiayaRow(int id, int produkId, String komponen, String jenis, String nominal, String periode) {
            this.id = id;
            this.produkId = produkId;
            this.komponen = komponen;
            this.jenis = jenis;
            this.nominal = nominal;
            this.periode = periode;
        }
    }
}
