/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.view;

import com.smartcost.model.User;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class AppShell {

    private final BorderPane root;
    private final VBox navMenu;
    private final List<Button> menuButtons = new ArrayList<>();
    private final Runnable onLogout;

    private static final String STYLE_NORMAL =
            "-fx-background-color: transparent;"
            + "-fx-text-fill: #e2e8f0;"
            + "-fx-alignment: CENTER_LEFT;"
            + "-fx-padding: 10 14;"
            + "-fx-font-size: 13px;"
            + "-fx-background-radius: 8;"
            + "-fx-cursor: hand;";

    private static final String STYLE_ACTIVE =
            "-fx-background-color: #2c5282;"
            + "-fx-text-fill: #ffffff;"
            + "-fx-font-weight: bold;"
            + "-fx-alignment: CENTER_LEFT;"
            + "-fx-padding: 10 14;"
            + "-fx-font-size: 13px;"
            + "-fx-background-radius: 8;"
            + "-fx-cursor: hand;";

    public AppShell(User currentUser, Runnable onLogout) {
        this.onLogout = onLogout;
        this.root = new BorderPane();
        this.root.setStyle("-fx-background-color: #f5f7fa;");

        // Header info user di sidebar
        Label lblBrand = new Label("SMARTCOST");
        lblBrand.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 18px; -fx-font-weight: bold;");

        String namaUser = (currentUser != null && currentUser.getNama() != null)
                ? currentUser.getNama() : "Pengguna";
        String roleUser = (currentUser != null && currentUser.getRole() != null)
                ? currentUser.getRole().toString() : "";

        Label lblUser = new Label(namaUser + (roleUser.isEmpty() ? "" : "\n" + roleUser));
        lblUser.setStyle("-fx-text-fill: #cbd5e1; -fx-font-size: 12px;");
        lblUser.setWrapText(true);

        VBox userBox = new VBox(4, lblBrand, lblUser);
        userBox.setPadding(new Insets(0, 0, 12, 4));

        // Daftar tombol menu
        navMenu = new VBox(6);

        // Spacer agar tombol Logout terdorong ke bawah
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button btnLogout = new Button("Logout");
        btnLogout.setMaxWidth(Double.MAX_VALUE);
        btnLogout.setStyle(
                "-fx-background-color: #9b2c2c;"
                + "-fx-text-fill: #ffffff;"
                + "-fx-font-weight: bold;"
                + "-fx-alignment: CENTER;"
                + "-fx-padding: 10 14;"
                + "-fx-background-radius: 8;"
                + "-fx-cursor: hand;"
        );
        btnLogout.setOnAction(e -> {
            if (this.onLogout != null) {
                this.onLogout.run();
            }
        });

        VBox sidebar = new VBox(10, userBox, navMenu, spacer, btnLogout);
        sidebar.setPrefWidth(230);
        sidebar.setPadding(new Insets(18, 14, 18, 14));
        sidebar.setStyle("-fx-background-color: #19376d;");

        root.setLeft(sidebar);
    }

    public void addMenuItem(String label, Runnable onSelect) {
        Button btn = new Button(label);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle(STYLE_NORMAL);

        btn.setOnAction(e -> {
            setActiveButton(btn);
            if (onSelect != null) {
                onSelect.run();
            }
        });

        menuButtons.add(btn);
        navMenu.getChildren().add(btn);

        // Otomatis tandai menu pertama sebagai aktif
        if (menuButtons.size() == 1) {
            setActiveButton(btn);
        }
    }

    private void setActiveButton(Button active) {
        for (Button btn : menuButtons) {
            btn.setStyle(btn == active ? STYLE_ACTIVE : STYLE_NORMAL);
        }
    }

    public void setContent(Parent content) {
        if (content != null) {
            BorderPane.setMargin(content, new Insets(20));
            root.setCenter(content);
        }
    }

    public Parent getRoot() {
        return root;
    }

    public static Parent createPlaceholder(String judul, String deskripsi) {
        Label title = new Label(judul);
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #19376d;");

        Label desc = new Label(deskripsi);
        desc.setStyle("-fx-font-size: 13px; -fx-text-fill: #646e7d;");

        VBox box = new VBox(8, title, desc);
        box.setAlignment(Pos.TOP_LEFT);
        return box;
    }
}

