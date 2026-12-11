/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.view;

import com.smartcost.model.User;
import com.smartcost.service.AuthService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import java.util.function.Consumer;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

public class LoginView {

    private final AuthService authService = new AuthService();
    private final VBox root;
    private final TextField txtUsername;
    private final PasswordField txtPassword;
    private final Button btnLogin;
    private final Label lblStatus;

    private Consumer<User> onLoginSuccess;

    public LoginView() {
        ImageView logoView = new ImageView();
        try (var stream = getClass().getResourceAsStream("/images/SmartCost.png")) {
            if (stream != null) {
                logoView.setImage(new Image(stream));
                logoView.setFitWidth(56); // Pas untuk sejajar dengan tinggi 2 baris teks
                logoView.setPreserveRatio(true);
                logoView.setSmooth(true);
            }
        } catch (Exception ignored) {
        }

        Label lblTitle = new Label("SMARTCOST");
        lblTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #19376d;");

        Label lblSub = new Label("Sistem Analisis HPP & Profitabilitas UMKM");
        lblSub.setStyle("-fx-font-size: 12px; -fx-text-fill: #646e7d;");

        VBox titleBox = new VBox(2, lblTitle, lblSub);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        HBox headerBox = new HBox(12, logoView, titleBox);
        headerBox.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username");
        lblUser.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");

        txtUsername = new TextField();
        txtUsername.setPromptText("Masukkan username");

        Label lblPass = new Label("Password");
        lblPass.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");

        txtPassword = new PasswordField();
        txtPassword.setPromptText("Masukkan password");

        btnLogin = new Button("MASUK");
        btnLogin.setDefaultButton(true);
        btnLogin.setMaxWidth(Double.MAX_VALUE);
        btnLogin.setPrefHeight(38);
        btnLogin.setStyle(
                "-fx-background-color: #19376d;"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-font-size: 13px;"
                + "-fx-background-radius: 8;"
                + "-fx-cursor: hand;"
        );

        lblStatus = new Label();
        lblStatus.setStyle("-fx-text-fill: #c62828; -fx-font-size: 12px;");
        lblStatus.setWrapText(true);

        VBox card = new VBox(
                10,
                headerBox,
                lblUser,
                txtUsername,
                lblPass,
                txtPassword,
                btnLogin,
                lblStatus
        );
        card.setPadding(new Insets(25, 35, 25, 35));
        card.setMaxWidth(400);
        card.setStyle(
                "-fx-background-color: #ffffff;"
                + "-fx-background-radius: 12;"
                + "-fx-border-color: #e2e8f0;"
                + "-fx-border-radius: 12;"
        );

        root = new VBox(card);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: #f5f7fa;");

        btnLogin.setOnAction(e -> prosesLogin());
        txtPassword.setOnAction(e -> prosesLogin());
    }

    private void prosesLogin() {
        String username = txtUsername.getText() == null ? "" : txtUsername.getText().trim();
        String password = txtPassword.getText() == null ? "" : txtPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Username dan password wajib diisi!");
            return;
        }
        if (password.length() < 8) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Password minimal 8 karakter!");
            return;
        }

        lblStatus.setText("");

        try {
            User user = authService.login(username, password);
            if (user != null) {
                showAlert(Alert.AlertType.INFORMATION, "Login Berhasil",
                        "Selamat datang, " + user.getNama() + " (" + user.getRole() + ")");
                if (onLoginSuccess != null) {
                    onLoginSuccess.accept(user);
                }
            } else {
                showAlert(Alert.AlertType.ERROR, "Login Gagal", "Username atau password salah!");
            }
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal koneksi database:\n" + ex.getMessage());
        }
    }

    private void attachIcon(Alert alert) {
        if (alert == null || alert.getDialogPane().getScene() == null) {
            return;
        }
        if (alert.getDialogPane().getScene().getWindow() instanceof javafx.stage.Stage dialogStage) {
            try (var stream = getClass().getResourceAsStream("/images/SmartCost.png")) {
                if (stream != null) {
                    dialogStage.getIcons().add(new javafx.scene.image.Image(stream));
                }
            } catch (Exception ignored) {
            }
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        attachIcon(alert);
        alert.showAndWait();
    }


    public Parent getRoot() {
        return root;
    }

    public void setOnLoginSuccess(Consumer<User> onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;
    }

    public void resetForm() {
        txtUsername.clear();
        txtPassword.clear();
        lblStatus.setText("");
    }
}

