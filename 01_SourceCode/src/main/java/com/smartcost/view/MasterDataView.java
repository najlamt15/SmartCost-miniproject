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
import com.smartcost.model.User;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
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
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class MasterDataView {

    private static final Locale ID_LOCALE = new Locale("id", "ID");

    private final User currentUser;
    private final ProdukDAO produkDAO = new ProdukDAO();
    private final BahanDAO bahanDAO = new BahanDAO();
    private final TenagaKerjaDAO tenagaKerjaDAO = new TenagaKerjaDAO();
    private final KomponenBiayaDAO komponenDAO = new KomponenBiayaDAO();

    private final VBox root;
    private Label lblStatus;

    public MasterDataView(User currentUser) {
        this.currentUser = currentUser;
        this.root = buildView();
    }

    public Parent getRoot() {
        return root;
    }

    private VBox buildView() {
        VBox container = new VBox(14);
        container.setPadding(new Insets(24));
        container.getStyleClass().add("root-dashboard");

        Label title = new Label("Manajemen Master Data");
        title.getStyleClass().add("page-title");

        String infoUser = (currentUser != null && currentUser.getNama() != null)
                ? " — " + currentUser.getNama() : "";
        Label subtitle = new Label("Kelola data Produk, Bahan Baku, Tenaga Kerja, dan Komponen Biaya" + infoUser);
        subtitle.getStyleClass().add("page-subtitle");

        lblStatus = new Label("Siap mengelola master data.");
        lblStatus.setStyle("-fx-font-size: 12px; -fx-text-fill: #1A6E91; -fx-font-weight: bold;");

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        Tab tabProduk = new Tab("1. Data Produk", buatPanelProduk());
        Tab tabBahan = new Tab("2. Bahan Baku", buatPanelBahan());
        Tab tabTenaga = new Tab("3. Tenaga Kerja", buatPanelTenagaKerja());
        Tab tabKomponen = new Tab("4. Komponen Biaya", buatPanelKomponen());

        tabPane.getTabs().addAll(tabProduk, tabBahan, tabTenaga, tabKomponen);

        container.getChildren().addAll(title, subtitle, lblStatus, tabPane);
        return container;
    }

    // ==================== TAB 1: PRODUK ====================
    @SuppressWarnings("unchecked")
    private VBox buatPanelProduk() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(14));
        panel.getStyleClass().add("panel-box");

        TableView<Produk> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Belum ada data produk."));
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Produk, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()).asObject());

        TableColumn<Produk, String> colKode = new TableColumn<>("Kode");
        colKode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKode()));

        TableColumn<Produk, String> colNama = new TableColumn<>("Nama Produk");
        colNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));

        TableColumn<Produk, String> colSatuan = new TableColumn<>("Satuan");
        colSatuan.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSatuan()));

        TableColumn<Produk, Integer> colVol = new TableColumn<>("Volume/Bulan");
        colVol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getVolumeBulanan()).asObject());

        table.getColumns().addAll(colId, colKode, colNama, colSatuan, colVol);

        TextField txtId = new TextField();
        txtId.setVisible(false);
        txtId.setManaged(false);

        TextField txtKode = createField("Kode", 90);
        TextField txtNama = createField("Nama produk", 160);
        TextField txtSatuan = createField("Satuan (pcs/kg)", 100);
        TextField txtVol = createField("Vol/Bln", 85);
        TextField txtCari = createField("Cari kode/nama...", 150);

        ComboBox<String> cmbUrut = new ComboBox<>(
                FXCollections.observableArrayList("id", "kode", "nama", "volume_bulanan")
        );
        cmbUrut.setValue("id");

        Runnable loadTable = () -> {
            try {
                String kw = txtCari.getText().trim();
                List<Produk> list = kw.isEmpty()
                        ? produkDAO.ambilSemuaUrut(cmbUrut.getValue(), true)
                        : produkDAO.cari(kw);
                table.setItems(FXCollections.observableArrayList(list));
                setStatus("Memuat " + list.size() + " data produk.", false);
            } catch (Exception ex) {
                setStatus("Gagal memuat produk: " + ex.getMessage(), true);
                showError("Gagal memuat produk: " + ex.getMessage());
            }
        };

        Runnable resetForm = () -> {
            txtId.clear();
            txtKode.clear();
            txtNama.clear();
            txtSatuan.clear();
            txtVol.clear();
            table.getSelectionModel().clearSelection();
        };

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, p) -> {
            if (p != null) {
                txtId.setText(String.valueOf(p.getId()));
                txtKode.setText(safeStr(p.getKode()));
                txtNama.setText(safeStr(p.getNama()));
                txtSatuan.setText(safeStr(p.getSatuan()));
                txtVol.setText(String.valueOf(p.getVolumeBulanan()));
            }
        });

        Button btnSimpan = createButton("Simpan Baru", "btn-primary");
        Button btnUpdate = createButton("Update", "btn-success");
        Button btnHapus = createButton("Hapus", "btn-danger");
        Button btnReset = createButton("Reset", "btn-secondary");
        Button btnCari = createButton("Cari / Refresh", "btn-secondary");

        btnSimpan.setOnAction(e -> {
            try {
                Produk p = new Produk(
                        0,
                        txtKode.getText().trim(),
                        txtNama.getText().trim(),
                        txtSatuan.getText().trim(),
                        Integer.parseInt(txtVol.getText().trim())
                );
                produkDAO.simpan(p);
                resetForm.run();
                loadTable.run();
                setStatus("Produk baru berhasil disimpan.", false);
            } catch (Exception ex) {
                showError("Input tidak valid / gagal simpan: " + ex.getMessage());
            }
        });

        btnUpdate.setOnAction(e -> {
            try {
                if (txtId.getText().isBlank()) {
                    showError("Pilih data produk di tabel terlebih dahulu.");
                    return;
                }
                Produk p = new Produk(
                        Integer.parseInt(txtId.getText().trim()),
                        txtKode.getText().trim(),
                        txtNama.getText().trim(),
                        txtSatuan.getText().trim(),
                        Integer.parseInt(txtVol.getText().trim())
                );
                produkDAO.update(p);
                loadTable.run();
                setStatus("Data produk berhasil diperbarui.", false);
            } catch (Exception ex) {
                showError("Gagal memperbarui produk: " + ex.getMessage());
            }
        });

        btnHapus.setOnAction(e -> {
            try {
                if (txtId.getText().isBlank()) {
                    return;
                }
                if (confirm("Hapus produk ini?")) {
                    produkDAO.hapus(Integer.parseInt(txtId.getText().trim()));
                    resetForm.run();
                    loadTable.run();
                    setStatus("Produk berhasil dihapus.", false);
                }
            } catch (Exception ex) {
                showError("Gagal menghapus produk: " + ex.getMessage());
            }
        });

        btnReset.setOnAction(e -> resetForm.run());
        btnCari.setOnAction(e -> loadTable.run());
        cmbUrut.setOnAction(e -> loadTable.run());

        FlowPane formBar = new FlowPane(8, 8);
        formBar.setPadding(new Insets(10));
        formBar.getStyleClass().add("form-bar");
        formBar.getChildren().addAll(
                new Label("Kode:"), txtKode,
                new Label("Nama:"), txtNama,
                new Label("Satuan:"), txtSatuan,
                new Label("Vol/Bln:"), txtVol,
                btnSimpan, btnUpdate, btnHapus, btnReset
        );

        HBox filterBar = new HBox(8,
                new Label("Urutkan:"), cmbUrut,
                new Label("Cari:"), txtCari, btnCari
        );
        filterBar.setAlignment(Pos.CENTER_RIGHT);

        panel.getChildren().addAll(formBar, filterBar, table);
        loadTable.run();
        return panel;
    }

    // ==================== TAB 2: BAHAN BAKU ====================
    @SuppressWarnings("unchecked")
    private VBox buatPanelBahan() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(14));
        panel.getStyleClass().add("panel-box");

        TableView<BahanBaku> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Belum ada data bahan baku."));
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<BahanBaku, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()).asObject());

        TableColumn<BahanBaku, String> colKode = new TableColumn<>("Kode");
        colKode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKode()));

        TableColumn<BahanBaku, String> colNama = new TableColumn<>("Nama Bahan");
        colNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));

        TableColumn<BahanBaku, String> colSatuan = new TableColumn<>("Satuan");
        colSatuan.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSatuan()));

        TableColumn<BahanBaku, String> colHarga = new TableColumn<>("Harga Satuan");
        colHarga.setCellValueFactory(d -> new SimpleStringProperty(formatRupiah(d.getValue().getHargaSatuan())));

        table.getColumns().addAll(colId, colKode, colNama, colSatuan, colHarga);

        TextField txtId = new TextField();
        txtId.setVisible(false);
        txtId.setManaged(false);

        TextField txtKode = createField("Kode", 90);
        TextField txtNama = createField("Nama bahan", 160);
        TextField txtSatuan = createField("Satuan", 95);
        TextField txtHarga = createField("Harga (Rp)", 110);
        TextField txtCari = createField("Cari bahan...", 150);

        Runnable loadTable = () -> {
            try {
                String kw = txtCari.getText().trim();
                List<BahanBaku> list = kw.isEmpty() ? bahanDAO.ambilSemua() : bahanDAO.cari(kw);
                table.setItems(FXCollections.observableArrayList(list));
                setStatus("Memuat " + list.size() + " data bahan baku.", false);
            } catch (Exception ex) {
                setStatus("Gagal memuat bahan baku: " + ex.getMessage(), true);
                showError("Gagal memuat bahan baku: " + ex.getMessage());
            }
        };

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, b) -> {
            if (b != null) {
                txtId.setText(String.valueOf(b.getId()));
                txtKode.setText(safeStr(b.getKode()));
                txtNama.setText(safeStr(b.getNama()));
                txtSatuan.setText(safeStr(b.getSatuan()));
                txtHarga.setText(b.getHargaSatuan() != null ? b.getHargaSatuan().toPlainString() : "0");
            }
        });

        Button btnSimpan = createButton("Simpan Baru", "btn-primary");
        Button btnHapus = createButton("Hapus", "btn-danger");
        Button btnCari = createButton("Cari", "btn-secondary");

        btnSimpan.setOnAction(e -> {
            try {
                BahanBaku b = new BahanBaku();
                b.setKode(txtKode.getText().trim());
                b.setNama(txtNama.getText().trim());
                b.setSatuan(txtSatuan.getText().trim());
                b.setHargaSatuan(new BigDecimal(txtHarga.getText().trim()));
                bahanDAO.simpan(b);
                txtKode.clear();
                txtNama.clear();
                txtSatuan.clear();
                txtHarga.clear();
                loadTable.run();
                setStatus("Bahan baku berhasil disimpan.", false);
            } catch (Exception ex) {
                showError("Gagal simpan bahan baku: " + ex.getMessage());
            }
        });

        btnHapus.setOnAction(e -> {
            try {
                if (txtId.getText().isBlank()) {
                    return;
                }
                if (confirm("Hapus bahan baku ini?")) {
                    bahanDAO.hapus(Integer.parseInt(txtId.getText().trim()));
                    txtId.clear();
                    loadTable.run();
                    setStatus("Bahan baku berhasil dihapus.", false);
                }
            } catch (Exception ex) {
                showError("Gagal menghapus bahan: " + ex.getMessage());
            }
        });

        btnCari.setOnAction(e -> loadTable.run());

        FlowPane formBar = new FlowPane(8, 8);
        formBar.setPadding(new Insets(10));
        formBar.getStyleClass().add("form-bar");
        formBar.getChildren().addAll(
                new Label("Kode:"), txtKode,
                new Label("Nama:"), txtNama,
                new Label("Satuan:"), txtSatuan,
                new Label("Harga:"), txtHarga,
                btnSimpan, btnHapus,
                new Label("Cari:"), txtCari, btnCari
        );

        panel.getChildren().addAll(formBar, table);
        loadTable.run();
        return panel;
    }

    // ==================== TAB 3: TENAGA KERJA ====================
    @SuppressWarnings("unchecked")
    private VBox buatPanelTenagaKerja() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(14));
        panel.getStyleClass().add("panel-box");

        TableView<TenagaKerja> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Belum ada data tenaga kerja."));
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<TenagaKerja, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()).asObject());

        TableColumn<TenagaKerja, String> colNama = new TableColumn<>("Nama");
        colNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));

        TableColumn<TenagaKerja, String> colPosisi = new TableColumn<>("Posisi");
        colPosisi.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPosisi()));

        TableColumn<TenagaKerja, String> colJenis = new TableColumn<>("Jenis");
        colJenis.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getJenis()));

        TableColumn<TenagaKerja, String> colUpah = new TableColumn<>("Upah / Bulan");
        colUpah.setCellValueFactory(d -> new SimpleStringProperty(formatRupiah(d.getValue().getUpahPerBulan())));

        table.getColumns().addAll(colId, colNama, colPosisi, colJenis, colUpah);

        TextField txtId = new TextField();
        txtId.setVisible(false);
        txtId.setManaged(false);

        TextField txtNama = createField("Nama pegawai", 150);
        TextField txtPosisi = createField("Posisi/bagian", 130);
        ComboBox<String> cmbJenis = new ComboBox<>(FXCollections.observableArrayList("TETAP", "HARIAN"));
        cmbJenis.setValue("TETAP");
        TextField txtUpah = createField("Upah/bulan (Rp)", 120);

        Runnable loadTable = () -> {
            try {
                List<TenagaKerja> list = tenagaKerjaDAO.ambilSemua();
                table.setItems(FXCollections.observableArrayList(list));
                setStatus("Memuat " + list.size() + " data tenaga kerja.", false);
            } catch (Exception ex) {
                setStatus("Gagal memuat tenaga kerja: " + ex.getMessage(), true);
                showError("Gagal memuat tenaga kerja: " + ex.getMessage());
            }
        };

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, tk) -> {
            if (tk != null) {
                txtId.setText(String.valueOf(tk.getId()));
            }
        });

        Button btnSimpan = createButton("Simpan Baru", "btn-primary");
        Button btnHapus = createButton("Hapus", "btn-danger");

        btnSimpan.setOnAction(e -> {
            try {
                TenagaKerja tk = new TenagaKerja();
                tk.setNama(txtNama.getText().trim());
                tk.setPosisi(txtPosisi.getText().trim());
                tk.setJenis(cmbJenis.getValue());
                tk.setUpahPerBulan(new BigDecimal(txtUpah.getText().trim()));
                tenagaKerjaDAO.simpan(tk);
                txtNama.clear();
                txtPosisi.clear();
                txtUpah.clear();
                loadTable.run();
                setStatus("Data tenaga kerja berhasil disimpan.", false);
            } catch (Exception ex) {
                showError("Gagal simpan tenaga kerja: " + ex.getMessage());
            }
        });

        btnHapus.setOnAction(e -> {
            try {
                if (txtId.getText().isBlank()) {
                    return;
                }
                if (confirm("Hapus data tenaga kerja ini?")) {
                    tenagaKerjaDAO.hapus(Integer.parseInt(txtId.getText().trim()));
                    txtId.clear();
                    loadTable.run();
                    setStatus("Data tenaga kerja berhasil dihapus.", false);
                }
            } catch (Exception ex) {
                showError("Gagal menghapus data: " + ex.getMessage());
            }
        });

        FlowPane formBar = new FlowPane(8, 8);
        formBar.setPadding(new Insets(10));
        formBar.getStyleClass().add("form-bar");
        formBar.getChildren().addAll(
                new Label("Nama:"), txtNama,
                new Label("Posisi:"), txtPosisi,
                new Label("Jenis:"), cmbJenis,
                new Label("Upah/Bln:"), txtUpah,
                btnSimpan, btnHapus
        );

        panel.getChildren().addAll(formBar, table);
        loadTable.run();
        return panel;
    }

    // ==================== TAB 4: KOMPONEN BIAYA ====================
    @SuppressWarnings("unchecked")
    private VBox buatPanelKomponen() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(14));
        panel.getStyleClass().add("panel-box");

        TableView<KomponenBiaya> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Belum ada data komponen biaya."));
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<KomponenBiaya, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()).asObject());

        TableColumn<KomponenBiaya, String> colNama = new TableColumn<>("Nama Komponen");
        colNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));

        TableColumn<KomponenBiaya, String> colJenis = new TableColumn<>("Jenis Biaya");
        colJenis.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getJenis()));

        TableColumn<KomponenBiaya, String> colKet = new TableColumn<>("Keterangan");
        colKet.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKeterangan()));

        table.getColumns().addAll(colId, colNama, colJenis, colKet);

        TextField txtId = new TextField();
        txtId.setVisible(false);
        txtId.setManaged(false);

        TextField txtNama = createField("Nama komponen", 160);
        ComboBox<String> cmbJenis = new ComboBox<>(FXCollections.observableArrayList("TETAP", "VARIABEL"));
        cmbJenis.setValue("TETAP");
        TextField txtKet = createField("Keterangan", 180);

        Runnable loadTable = () -> {
            try {
                List<KomponenBiaya> list = komponenDAO.ambilSemua();
                table.setItems(FXCollections.observableArrayList(list));
                setStatus("Memuat " + list.size() + " data komponen biaya.", false);
            } catch (Exception ex) {
                setStatus("Gagal memuat komponen biaya: " + ex.getMessage(), true);
                showError("Gagal memuat komponen biaya: " + ex.getMessage());
            }
        };

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, kb) -> {
            if (kb != null) {
                txtId.setText(String.valueOf(kb.getId()));
            }
        });

        Button btnSimpan = createButton("Simpan Baru", "btn-primary");
        Button btnHapus = createButton("Hapus", "btn-danger");

        btnSimpan.setOnAction(e -> {
            try {
                KomponenBiaya kb = new KomponenBiaya();
                kb.setNama(txtNama.getText().trim());
                kb.setJenis(cmbJenis.getValue());
                kb.setKeterangan(txtKet.getText().trim());
                komponenDAO.simpan(kb);
                txtNama.clear();
                txtKet.clear();
                loadTable.run();
                setStatus("Komponen biaya berhasil disimpan.", false);
            } catch (Exception ex) {
                showError("Gagal simpan komponen biaya: " + ex.getMessage());
            }
        });

        btnHapus.setOnAction(e -> {
            try {
                if (txtId.getText().isBlank()) {
                    return;
                }
                if (confirm("Hapus komponen biaya ini?")) {
                    komponenDAO.hapus(Integer.parseInt(txtId.getText().trim()));
                    txtId.clear();
                    loadTable.run();
                    setStatus("Komponen biaya berhasil dihapus.", false);
                }
            } catch (Exception ex) {
                showError("Gagal menghapus komponen biaya: " + ex.getMessage());
            }
        });

        FlowPane formBar = new FlowPane(8, 8);
        formBar.setPadding(new Insets(10));
        formBar.getStyleClass().add("form-bar");
        formBar.getChildren().addAll(
                new Label("Nama:"), txtNama,
                new Label("Jenis:"), cmbJenis,
                new Label("Keterangan:"), txtKet,
                btnSimpan, btnHapus
        );

        panel.getChildren().addAll(formBar, table);
        loadTable.run();
        return panel;
    }

    // ==================== HELPER ====================
    private TextField createField(String prompt, double prefWidth) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setPrefWidth(prefWidth);
        return tf;
    }

    private Button createButton(String text, String styleClass) {
        Button btn = new Button(text);
        btn.getStyleClass().add(styleClass);
        return btn;
    }

    private String formatRupiah(BigDecimal nilai) {
        BigDecimal aman = nilai != null ? nilai : BigDecimal.ZERO;
        NumberFormat nf = NumberFormat.getCurrencyInstance(ID_LOCALE);
        nf.setMaximumFractionDigits(0);
        return nf.format(aman);
    }

    private String safeStr(String s) {
        return s != null ? s : "";
    }

    private void setStatus(String pesan, boolean isError) {
        lblStatus.setText(pesan);
        lblStatus.setStyle(isError
                ? "-fx-font-size: 12px; -fx-text-fill: #C44536; -fx-font-weight: bold;"
                : "-fx-font-size: 12px; -fx-text-fill: #1A6E91; -fx-font-weight: bold;");
    }

    private void attachIcon(Alert alert) {
        if (alert != null && alert.getDialogPane().getScene() != null
                && alert.getDialogPane().getScene().getWindow() instanceof javafx.stage.Stage dialogStage) {
            try (var stream = getClass().getResourceAsStream("/images/SmartCost.png")) {
                if (stream != null) {
                    dialogStage.getIcons().add(new javafx.scene.image.Image(stream));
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

    private boolean confirm(String pesan) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, pesan, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText("Konfirmasi");
        attachIcon(alert);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

}