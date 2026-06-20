package com.comp306.project;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.List;

public class AdminDashboardController {

    @FXML
    private StackPane contentArea;

    @FXML
    private Label loggedInLabel;

    @FXML
    private Button peopleButton;

    @FXML
    private Button resourcesButton;

    @FXML
    private Button borrowingButton;

    @FXML
    private Button donationsButton;

    @FXML
    private Button branchesButton;

    @FXML
    private Button adminTablesButton;

    @FXML
    public void initialize() {
        applyRoleAccess();
        openDashboard();
    }

    private void loadView(String fxml) {
        try {
            String resourcePath = "/com/comp306/project/views/" + fxml;
            URL resource = HelloApplication.class.getResource(resourcePath);

            if (resource == null) {
                System.err.println("FXML not found: " + resourcePath);
                return;
            }

            FXMLLoader loader = new FXMLLoader(resource);
            Node view = loader.load();

            contentArea.getChildren().setAll(view);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void applyRoleAccess() {
        String memberText = "";

        if (Session.hasActiveMemberId()) {
            memberText = " | MemberID: " + Session.getActiveMemberId();
        }

        loggedInLabel.setText("Mode: " + Session.getRole() + memberText);

        List<Button> adminOnlyButtons = List.of(
                peopleButton,
                resourcesButton,
                borrowingButton,
                donationsButton,
                branchesButton,
                adminTablesButton
        );

        boolean admin = Session.isAdmin();

        for (Button button : adminOnlyButtons) {
            button.setVisible(admin);
            button.setManaged(admin);
        }
    }

    @FXML
    private void openDashboard() {
        if (Session.isUser()) {
            loadView("UserDashboard.fxml");
        } else {
            loadView("DashboardHome.fxml");
        }
    }

    @FXML
    private void openPeople() {
        loadView("MemberView.fxml");
    }

    @FXML
    private void openResources() {
        loadView("BookView.fxml");
    }

    @FXML
    private void openBorrowing() {
        loadView("LoanView.fxml");
    }

    @FXML
    private void openDonations() {
        loadView("DonationView.fxml");
    }

    @FXML
    private void openBranches() {
        loadView("BranchView.fxml");
    }

    @FXML
    private void openAdminTables() {
        loadView("AdminTablesView.fxml");
    }

    @FXML
    private void logout() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                HelloApplication.class.getResource("/com/comp306/project/views/Login.fxml")
        );

        Scene scene = new Scene(loader.load(), 1000, 650);

        scene.getStylesheets().add(
                HelloApplication.class.getResource("/com/comp306/project/styles.css").toExternalForm()
        );

        Stage stage = (Stage) contentArea.getScene().getWindow();
        stage.setScene(scene);
        stage.setTitle("Library Management System");
    }
}