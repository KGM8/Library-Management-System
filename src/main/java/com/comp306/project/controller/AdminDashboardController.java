package com.comp306.project.controller;

import com.comp306.project.HelloApplication;
import com.comp306.project.Session;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class AdminDashboardController {

    @FXML private StackPane contentArea;
    @FXML private Label loggedInLabel;

    @FXML
    public void initialize() {
        loggedInLabel.setText("Admin: " + Session.getLoginId());
        openDashboard();
    }

private void loadView(String fxml) {
    try {
        String resourcePath = "/com/comp306/project/views/" + fxml;
        var resource = getClass().getResource(resourcePath);
        
        if (resource == null) {
            System.err.println("Resource not found: " + resourcePath);
            return;
        }
        
        contentArea.getChildren().setAll(
            (javafx.scene.Node) FXMLLoader.load(resource)
        );
    } catch (IOException e) {
        e.printStackTrace();
    }
}

@FXML private void openDashboard()   { loadView("AdminDashboard.fxml"); }
@FXML private void openPeople()      { loadView("MemberView.fxml"); }
@FXML private void openResources()   { loadView("BookView.fxml"); }
@FXML private void openBorrowing()   { loadView("LoanView.fxml"); }
@FXML private void openDonations()   { loadView("DonationView.fxml"); }
@FXML private void openBranches()    { loadView("BranchView.fxml"); }
@FXML private void openReports()     { loadView("ReportsView.fxml"); }
@FXML private void openAdminTables() { loadView("AdminTablesView.fxml"); }

    @FXML
    private void logout() throws IOException {
        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("/com/comp306/project/views/Login.fxml"));
        Scene scene = new Scene(loader.load(), 1000, 650);
        scene.getStylesheets().add(HelloApplication.class.getResource("/com/comp306/project/styles.css").toExternalForm());
        Stage stage = (Stage) contentArea.getScene().getWindow();
        stage.setScene(scene);
        stage.setTitle("Library Management System");
    }
}
