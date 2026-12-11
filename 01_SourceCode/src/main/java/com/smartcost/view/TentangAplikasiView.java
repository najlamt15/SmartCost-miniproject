/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.view;

import com.smartcost.model.User;
import java.io.InputStream;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class TentangAplikasiView {

    private final User currentUser;
    private final ScrollPane root;

    public TentangAplikasiView(User currentUser) {
        this.currentUser = currentUser;
        this.root = buildView();
    }

    public Parent getRoot() {
        return root;
    }

    private ScrollPane buildView() {
        VBox container = new VBox(16);
        container.setPadding(new Insets(24));
        container.getStyleClass().add("root-dashboard");

        Label title = new Label("Tentang Aplikasi SmartCost");
        title.getStyleClass().add("page-title");

        String namaUser = (currentUser != null && currentUser.getNama() != null)
                ? currentUser.getNama() : "Pengguna";
        Label subtitle = new Label("Informasi sistem, ringkasan fitur, dan panduan singkat penggunaan — " + namaUser);
        subtitle.getStyleClass().add("page-subtitle");

        VBox headerBox = new VBox(4, title, subtitle);

        // Kartu Profil Utama Aplikasi
        ImageView logoView = new ImageView();
        try (InputStream stream = getClass().getResourceAsStream("/images/SmartCost.png")) {
            if (stream != null) {
                logoView.setImage(new Image(stream));
                logoView.setFitWidth(76);
                logoView.setPreserveRatio(true);
                logoView.setSmooth(true);
            }
        } catch (Exception ignored) {
        }

        Label lblAppName = new Label("SMARTCOST");
        lblAppName.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");

        Label lblAppDesc = new Label(
                "Aplikasi desktop analisis Harga Pokok Produksi (HPP), penetapan strategi harga jual, "
                + "perhitungan Break-Even Point (BEP), simulasi kenaikan biaya (What-If), serta ekspor/impor data Excel "
                + "untuk mendukung pengambilan keputusan usaha UMKM."
        );
        lblAppDesc.setStyle("-fx-font-size: 13px; -fx-text-fill: #E3F4F9;");
        lblAppDesc.setWrapText(true);

        Label lblMeta = new Label("Versi 1.0  |  JavaFX & MySQL  |  Sistem Informasi Biaya & Profitabilitas UMKM");
        lblMeta.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #FFB703;");
        lblMeta.setWrapText(true);

        VBox infoText = new VBox(6, lblAppName, lblAppDesc, lblMeta);
        HBox.setHgrow(infoText, Priority.ALWAYS);

        HBox heroCard = new HBox(18, logoView, infoText);
        heroCard.setAlignment(Pos.CENTER_LEFT);
        heroCard.setPadding(new Insets(20));
        heroCard.getStyleClass().add("kpi-card-accent");

        // Kartu Ringkasan Modul & Panduan Singkat
        VBox fiturCard = new VBox(10);
        fiturCard.setPadding(new Insets(18));
        fiturCard.getStyleClass().add("panel-box");

        Label lblFiturTitle = new Label("Modul & Fitur Utama");
        lblFiturTitle.getStyleClass().add("section-title");

        fiturCard.getChildren().addAll(
                lblFiturTitle,
                createItemRow("Dashboard", "Ringkasan kondisi usaha dan akses cepat pemantauan data."),
                createItemRow("Master Data", "Kelola data Produk, Bahan Baku, Tenaga Kerja, dan Komponen Biaya."),
                createItemRow("Transaksi & HPP", "Catat biaya produksi per periode dan hitung total biaya serta HPP per unit."),
                createItemRow("Smart Feature", "Bandingkan kondisi normal dengan simulasi kenaikan biaya, BEP, dan target penjualan minimal."),
                createItemRow("Laporan & Excel", "Lihat riwayat simulasi, ekspor laporan ke .xlsx, dan impor master produk dari Excel.")
        );

        VBox panduanCard = new VBox(10);
        panduanCard.setPadding(new Insets(18));
        panduanCard.getStyleClass().add("panel-box");

        Label lblPanduanTitle = new Label("Alur Penggunaan Singkat");
        lblPanduanTitle.getStyleClass().add("section-title");

        panduanCard.getChildren().addAll(
                lblPanduanTitle,
                createItemRow("1. Lengkapi Master Data", "Masukkan produk, satuan, volume bulanan, serta komponen biaya tetap/variabel."),
                createItemRow("2. Catat Biaya & Hitung HPP", "Pilih produk dan periode (YYYY-MM), input nominal biaya, lalu hitung HPP."),
                createItemRow("3. Jalankan Simulasi", "Atur strategi harga, target laba, dan persentase kenaikan biaya untuk melihat skenario What-If."),
                createItemRow("4. Simpan & Ekspor Laporan", "Simpan hasil simulasi ke riwayat lalu ekspor ke file Excel (.xlsx) bila diperlukan.")
        );

        container.getChildren().addAll(headerBox, heroCard, fiturCard, panduanCard);

        ScrollPane scrollPane = new ScrollPane(container);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: #F4F8FB;");
        return scrollPane;
    }

    private VBox createItemRow(String judul, String keterangan) {
        Label lblJudul = new Label(judul);
        lblJudul.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #022334;");

        Label lblKet = new Label(keterangan);
        lblKet.setStyle("-fx-font-size: 12px; -fx-text-fill: #4B6E82;");
        lblKet.setWrapText(true);

        return new VBox(2, lblJudul, lblKet);
    }
}
