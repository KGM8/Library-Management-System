package com.comp306.project.controller;

import com.comp306.project.HelloApplication;
import com.comp306.project.Session;
import com.comp306.project.service.UserPortalService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Map;

public class UserDashboardController {

    @FXML
    private Label memberLabel;

    @FXML
    private StackPane contentArea;

    @FXML
    public void initialize() {

        String memberText = "MemberID: " + Session.getActiveMemberId();

        try {
            Map<String, Object> profile =
                    UserPortalService.getProfile(
                            Integer.parseInt(Session.getActiveMemberId())
                    );

            Object fullName = profile.get("FullName");

            if (fullName != null && !fullName.toString().isBlank()) {
                memberText = fullName + " - MemberID: " + Session.getActiveMemberId();
            }

        } catch (Exception ignored) {
        }

        memberLabel.setText(memberText);

        openAvailableBooks();
    }

    @FXML
    private void openAvailableBooks() {
        loadView("UserAvailableBooksView.fxml");
    }

    @FXML
    private void openBorrowedBooks() {
        loadView("UserBorrowedBooksView.fxml");
    }

    @FXML
    private void openLoanHistory() {
        loadView("UserLoanHistoryView.fxml");
    }

    @FXML
    private void openFines() {
        loadView("UserFinesView.fxml");
    }

    @FXML
    private void openPayments() {
        loadView("UserPaymentsView.fxml");
    }

    @FXML
    private void openProfile() {
        loadView("UserProfileView.fxml");
    }

    private void loadView(String fxml) {

        try {

            String resourcePath =
                    "/com/comp306/project/views/" + fxml;

            var resource = getClass().getResource(resourcePath);

            if (resource == null) {
                System.out.println("FXML not found: " + resourcePath);
                return;
            }

            Node view = FXMLLoader.load(resource);

            contentArea.getChildren().setAll(view);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void logout() throws IOException {

        FXMLLoader loader = new FXMLLoader(
                HelloApplication.class.getResource(
                        "/com/comp306/project/views/Login.fxml"
                )
        );

        Scene scene = new Scene(loader.load(), 1000, 650);

        scene.getStylesheets().add(
                HelloApplication.class.getResource(
                        "/com/comp306/project/styles.css"
                ).toExternalForm()
        );

        Stage stage =
                (Stage) memberLabel.getScene().getWindow();

        stage.setScene(scene);

        stage.setTitle("Library Management System");
    }
}
