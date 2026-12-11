/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.view;

import com.smartcost.model.User;
import java.io.InputStream;
import java.net.URL;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class MainApp extends Application {

    private Stage primaryStage;
    private Scene mainScene;
    private LoginView loginView;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.loginView = new LoginView();
        this.loginView.setOnLoginSuccess(this::showMainApp);

        mainScene = new Scene(loginView.getRoot(), 1100, 680);

        URL cssUrl = getClass().getResource("/styles/smartcost.css");
        if (cssUrl != null) {
            mainScene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle("SmartCost - Login");
        primaryStage.setScene(mainScene);
        primaryStage.show();

        try (InputStream iconStream = getClass().getResourceAsStream("/images/SmartCost.png")) {
            if (iconStream != null) {
                primaryStage.getIcons().add(new Image(iconStream));
            } else {
                System.err.println("File SmartCost.png tidak ditemukan di classpath /images/SmartCost.png");
            }
        } catch (Exception e) {
            System.err.println("Gagal memuat logo aplikasi: " + e.getMessage());
        }
    }

    private void showMainApp(User user) {
        AppShell shell = new AppShell(user, this::showLoginScreen);
        DashboardView dashboardView = new DashboardView(user);
        MasterDataView masterDataView = new MasterDataView(user);
        TransaksiHppView transaksiHppView = new TransaksiHppView(user);
        SmartFeatureView smartFeatureView = new SmartFeatureView(user);
        LaporanExcelView laporanExcelView = new LaporanExcelView(user);
        TentangAplikasiView tentangAplikasiView = new TentangAplikasiView(user);

        shell.addMenuItem("Dashboard", () -> {
            dashboardView.muatDataRingkasan();
            shell.setContent(dashboardView.getRoot());
        });

        shell.addMenuItem("Master Data", () ->
                shell.setContent(masterDataView.getRoot()));

        shell.addMenuItem("Transaksi & HPP", () -> {
            transaksiHppView.muatDropdown();
            shell.setContent(transaksiHppView.getRoot());
        });

        shell.addMenuItem("Smart Feature", () -> {
            smartFeatureView.muatProduk();
            shell.setContent(smartFeatureView.getRoot());
        });

        shell.addMenuItem("Laporan & Excel", () -> {
            laporanExcelView.muatData();
            shell.setContent(laporanExcelView.getRoot());
        });

        shell.addMenuItem("Tentang Aplikasi", () ->
                shell.setContent(tentangAplikasiView.getRoot()));

        // Tampilkan halaman pertama secara default
        shell.setContent(dashboardView.getRoot());

        mainScene.setRoot(shell.getRoot());
        primaryStage.setTitle("SmartCost - " + user.getNama());
    }

    private void showLoginScreen() {
        loginView.resetForm();
        mainScene.setRoot(loginView.getRoot());
        primaryStage.setTitle("SmartCost - Login");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
