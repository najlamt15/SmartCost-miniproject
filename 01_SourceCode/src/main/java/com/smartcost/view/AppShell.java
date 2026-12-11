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
import javafx.scene.control.Separator;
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
            + "-fx-text-fill: #D6EFF6;"
            + "-fx-alignment: CENTER_LEFT;"
            + "-fx-padding: 10 14;"
            + "-fx-font-size: 13px;"
            + "-fx-background-radius: 8;"
            + "-fx-cursor: hand;";

    private static final String STYLE_HOVER =
            "-fx-background-color: rgba(159, 231, 245, 0.12);"
            + "-fx-text-fill: #FFFFFF;"
            + "-fx-alignment: CENTER_LEFT;"
            + "-fx-padding: 10 14;"
            + "-fx-font-size: 13px;"
            + "-fx-background-radius: 8;"
            + "-fx-cursor: hand;";

    private static final String STYLE_ACTIVE =
            "-fx-background-color: #297E9E;"
            + "-fx-text-fill: #FFFFFF;"
            + "-fx-font-weight: bold;"
            + "-fx-alignment: CENTER_LEFT;"
            + "-fx-padding: 10 14;"
            + "-fx-font-size: 13px;"
            + "-fx-background-radius: 8;"
            + "-fx-border-color: transparent transparent transparent #F7AD19;"
            + "-fx-border-width: 0 0 0 3;"
            + "-fx-cursor: hand;";

    private static final String STYLE_LOGOUT_NORMAL =
            "-fx-background-color: #B84343;"
            + "-fx-text-fill: #FFFFFF;"
            + "-fx-font-weight: bold;"
            + "-fx-alignment: CENTER;"
            + "-fx-padding: 10 14;"
            + "-fx-background-radius: 8;"
            + "-fx-border-color: rgba(255, 255, 255, 0.14);"
            + "-fx-border-radius: 8;"
            + "-fx-cursor: hand;";

    private static final String STYLE_LOGOUT_HOVER =
            "-fx-background-color: #9E3434;"
            + "-fx-text-fill: #FFFFFF;"
            + "-fx-font-weight: bold;"
            + "-fx-alignment: CENTER;"
            + "-fx-padding: 10 14;"
            + "-fx-background-radius: 8;"
            + "-fx-border-color: rgba(255, 255, 255, 0.22);"
            + "-fx-border-radius: 8;"
            + "-fx-cursor: hand;";

    private Button activeButton;

    public AppShell(User currentUser, Runnable onLogout) {
        this.onLogout = onLogout;
        this.root = new BorderPane();
        this.root.setStyle("-fx-background-color: #F4F8FB;");

        // Header info user di sidebar
        Label lblBrand = new Label("SMARTCOST");
        lblBrand.setStyle(
                "-fx-text-fill: #FFFFFF;"
                + "-fx-font-size: 18px;"
                + "-fx-font-weight: bold;"
        );

        String namaUser = (currentUser != null && currentUser.getNama() != null)
                ? currentUser.getNama() : "Pengguna";
        String roleUser = (currentUser != null && currentUser.getRole() != null)
                ? currentUser.getRole().toString() : "";

        Label lblUser = new Label(namaUser + (roleUser.isEmpty() ? "" : "\n" + roleUser));
        lblUser.setStyle(
                "-fx-text-fill: #B7E2EE;"
                + "-fx-font-size: 12px;"
                + "-fx-line-spacing: 2;"
        );
        lblUser.setWrapText(true);

        VBox userBox = new VBox(4, lblBrand, lblUser);
        userBox.setPadding(new Insets(0, 0, 10, 4));

        Separator topDivider = new Separator();
        topDivider.setStyle("-fx-background-color: rgba(159, 231, 245, 0.18);");

        // Daftar tombol menu
        navMenu = new VBox(6);
        navMenu.setPadding(new Insets(6, 0, 0, 0));

        // Spacer agar tombol Logout terdorong ke bawah
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Separator bottomDivider = new Separator();
        bottomDivider.setStyle("-fx-background-color: rgba(159, 231, 245, 0.18);");

        Button btnLogout = new Button("Logout");
        btnLogout.setMaxWidth(Double.MAX_VALUE);
        btnLogout.setStyle(STYLE_LOGOUT_NORMAL);
        btnLogout.setOnMouseEntered(e -> btnLogout.setStyle(STYLE_LOGOUT_HOVER));
        btnLogout.setOnMouseExited(e -> btnLogout.setStyle(STYLE_LOGOUT_NORMAL));
        btnLogout.setOnAction(e -> {
            if (this.onLogout != null) {
                this.onLogout.run();
            }
        });

        VBox sidebar = new VBox(
                10,
                userBox,
                topDivider,
                navMenu,
                spacer,
                bottomDivider,
                btnLogout
        );
        sidebar.setPrefWidth(235);
        sidebar.setPadding(new Insets(18, 14, 18, 14));
        sidebar.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #053F5C, #075378);"
                + "-fx-border-color: transparent #CFE4EE transparent transparent;"
                + "-fx-border-width: 0 1 0 0;"
        );

        root.setLeft(sidebar);
    }

    public void addMenuItem(String label, Runnable onSelect) {
        Button btn = new Button(label);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle(STYLE_NORMAL);

        btn.setOnMouseEntered(e -> {
            if (btn != activeButton) {
                btn.setStyle(STYLE_HOVER);
            }
        });
        btn.setOnMouseExited(e -> {
            if (btn != activeButton) {
                btn.setStyle(STYLE_NORMAL);
            }
        });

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
        this.activeButton = active;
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
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #053F5C;");

        Label desc = new Label(deskripsi);
        desc.setStyle("-fx-font-size: 13px; -fx-text-fill: #4A7086;");

        VBox box = new VBox(8, title, desc);
        box.setAlignment(Pos.TOP_LEFT);
        return box;
    }
}