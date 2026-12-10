/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.view;

import com.smartcost.model.User;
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
        primaryStage.setTitle("SmartCost - Login");
        primaryStage.setScene(mainScene);
        primaryStage.show();
    }

    private void showMainApp(User user) {
        AppShell shell = new AppShell(user, this::showLoginScreen);

        shell.addMenuItem("Dashboard", () ->
                shell.setContent(AppShell.createPlaceholder("Dashboard", "Ringkasan HPP & profitabilitas.")));

        shell.addMenuItem("Master Data", () ->
                shell.setContent(AppShell.createPlaceholder("Master Data", "Kelola data produk, bahan, dan biaya.")));

        shell.addMenuItem("Transaksi & HPP", () ->
                shell.setContent(AppShell.createPlaceholder("Transaksi & HPP", "Pencatatan biaya dan perhitungan HPP.")));

        shell.addMenuItem("Smart Feature", () ->
                shell.setContent(AppShell.createPlaceholder("Smart Feature", "Simulasi harga dan analisis lanjutan.")));

        shell.addMenuItem("Laporan & Excel", () ->
                shell.setContent(AppShell.createPlaceholder("Laporan & Excel", "Ekspor/impor laporan dengan Apache POI.")));

        // Tampilkan halaman pertama secara default
        shell.setContent(AppShell.createPlaceholder("Dashboard", "Ringkasan HPP & profitabilitas."));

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




