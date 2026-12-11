/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.view;

import com.smartcost.model.User;
import java.net.URL;
import javafx.application.Application;
import javafx.scene.Scene;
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
    }

    private void showMainApp(User user) {
        AppShell shell = new AppShell(user, this::showLoginScreen);
        DashboardView dashboardView = new DashboardView(user);
        MasterDataView masterDataView = new MasterDataView(user);
        TransaksiHppView transaksiHppView = new TransaksiHppView(user);
        SmartFeatureView smartFeatureView = new SmartFeatureView(user);
        LaporanExcelView laporanExcelView = new LaporanExcelView(user);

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