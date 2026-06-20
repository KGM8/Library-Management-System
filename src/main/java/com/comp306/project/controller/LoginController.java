package com.comp306.project.controller;

import com.comp306.project.HelloApplication;
import com.comp306.project.Session;
import com.comp306.project.service.AuthenticationService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private RadioButton adminRole;

    @FXML
    private Label loginIdLabel;

    @FXML
    private TextField loginIdField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label statusLabel;

    @FXML
    public void initialize() {
        updateLoginLabel();
    }

    @FXML
    private void updateLoginLabel() {
        if (adminRole.isSelected()) {
            loginIdLabel.setText("Admin / Staff ID");
            loginIdField.setPromptText("e.g. 123");
        } else {
            loginIdLabel.setText("MemberID");
            loginIdField.setPromptText("e.g. 123");
        }
    }

    @FXML
    private void handleHotkey(KeyEvent event) throws IOException {
        if (!event.isAltDown()) return;
        if (event.getCode() == KeyCode.A) {
            adminRole.setSelected(true);
            updateLoginLabel();
            loginIdField.setText("4");
            passwordField.setText("default123");
            login();
        } else if (event.getCode() == KeyCode.U) {
            adminRole.setSelected(false);
            updateLoginLabel();
            loginIdField.setText("1");
            passwordField.setText("default123");
            login();
        }
    }

    @FXML
    private void login() throws IOException {
        String loginId = loginIdField.getText() == null ? "" : loginIdField.getText().trim();
        String password = passwordField.getText();
        boolean authenticated;

        if (loginId.isBlank() || password == null || password.isBlank()) {
            statusLabel.setText("Enter an ID and password.");
            return;
        }

        if (adminRole.isSelected()) {
            authenticated = AuthenticationService.authenticateAdmin(loginId, password);
            if (authenticated) {
                Session.startAdminSession(loginId);
            }
        } else {
            authenticated = AuthenticationService.authenticateMember(loginId, password);
            if (authenticated) {
                Session.startUserSession(loginId);
            }
        }

        if (!authenticated) {
            statusLabel.setText("Invalid ID or password.");
            return;
        }

        String fxmlFile = Session.isAdmin() ? "Dashboard.fxml" : "UserDashboard.fxml";
        int width = Session.isAdmin() ? 1100 : 1200;
        int height = Session.isAdmin() ? 700 : 780;

        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("/com/comp306/project/views/" + fxmlFile));
        Scene scene = new Scene(loader.load(), width, height);
        scene.getStylesheets().add(HelloApplication.class.getResource("/com/comp306/project/styles.css").toExternalForm());

        Stage stage = (Stage) loginIdField.getScene().getWindow();
        stage.setScene(scene);
        stage.setTitle("Library Management System - " + Session.getRole());
    }
}
