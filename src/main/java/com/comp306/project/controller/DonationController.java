package com.comp306.project.controller;

import com.comp306.project.Session;
import com.comp306.project.service.AdminSqlService;
import com.comp306.project.service.DonationService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.comp306.project.controller.FormDialog.FieldSpec.choice;
import static com.comp306.project.controller.FormDialog.FieldSpec.fixed;
import static com.comp306.project.controller.FormDialog.FieldSpec.text;

public class DonationController {

    @FXML private TextField donationSearchField;

    @FXML private TableView<Map<String, Object>> donationTable;

    @FXML private TableColumn<Map<String, Object>, String> donationIdColumn;
    @FXML private TableColumn<Map<String, Object>, String> donorIdColumn;
    @FXML private TableColumn<Map<String, Object>, String> donationTypeColumn;
    @FXML private TableColumn<Map<String, Object>, String> descriptionColumn;
    @FXML private TableColumn<Map<String, Object>, String> donationDateColumn;

    @FXML
    public void initialize() {
        donationIdColumn.setCellValueFactory(data ->
                new SimpleStringProperty(value(data.getValue(), "DonationID")));

        donorIdColumn.setCellValueFactory(data ->
                new SimpleStringProperty(value(data.getValue(), "DonorID")));

        donationTypeColumn.setCellValueFactory(data ->
                new SimpleStringProperty(value(data.getValue(), "DonationType")));

        descriptionColumn.setCellValueFactory(data ->
                new SimpleStringProperty(value(data.getValue(), "Description")));

        donationDateColumn.setCellValueFactory(data ->
                new SimpleStringProperty(value(data.getValue(), "DonationDate")));

        donationTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        loadDonations();
    }

    @FXML
    private void searchDonations() {
        String search = donationSearchField == null ? "" : donationSearchField.getText();
        loadDonations(search);
    }

    private void loadDonations() {
        loadDonations("");
    }

    private void loadDonations(String searchText) {
        String search = searchText == null ? "" : searchText.trim();

        String sql = """
                SELECT
                    d.DonationID,
                    d.DonorID,
                    d.DonationType,
                    d.Description,
                    d.DonationDate
                FROM donation d
                """;

        if (!search.isBlank()) {
            String safe = search.replace("'", "''");

            sql += """
                    WHERE CAST(d.DonationID AS CHAR) LIKE '%""" + safe + """
                    %'
                       OR CAST(d.DonorID AS CHAR) LIKE '%""" + safe + """
                    %'
                       OR d.DonationType LIKE '%""" + safe + """
                    %'
                       OR d.Description LIKE '%""" + safe + """
                    %'
                       OR d.DonationDate LIKE '%""" + safe + """
                    %'
                    """;
        }

        sql += " ORDER BY d.DonationID";

        donationTable.setItems(FXCollections.observableArrayList(
                AdminSqlService.fetchCustomRows(sql)
        ));
    }

    @FXML
    private void recordDonation() {
        if (Session.isUser() && !Session.hasActiveMemberId()) {
            FormDialog.showMessage("MemberID Required", "Enter a MemberID before recording a donation.");
            return;
        }

        List<FormDialog.FieldSpec> fields = new ArrayList<>();

        if (Session.isUser()) {
            fields.add(fixed("MemberID", Session.getActiveMemberId()));
        } else {
            fields.add(text("DonorID", "Existing DonorID"));
        }

        fields.add(choice("DonationType", "Book or Monetary", "Book", "Monetary"));
        fields.add(text("DonationDate", LocalDate.now().toString()));
        fields.add(text("Description", "Donation details"));
        fields.add(text("ISBN", "Required for Book donation only"));
        fields.add(text("BranchID", "Required for Book donation only"));
        fields.add(text("Amount", "Required for Monetary donation only"));
        fields.add(text("Purpose", "Required for Monetary donation only"));

        Map<String, String> values = FormDialog.show("Record Donation", fields);

        if (values == null) {
            return;
        }

        try {
            int donorId;

            if (Session.isUser()) {
                donorId = DonationService.resolveDonorIdFromMemberId(
                        Integer.parseInt(Session.getActiveMemberId())
                );
            } else {
                donorId = parseInt(values.get("DonorID"), "DonorID");
            }

            if ("Book".equalsIgnoreCase(values.get("DonationType"))) {
                DonationService.recordBookDonation(
                        donorId,
                        values.get("DonationDate"),
                        values.get("Description"),
                        values.get("ISBN"),
                        parseInt(values.get("BranchID"), "BranchID")
                );
            } else {
                DonationService.recordMonetaryDonation(
                        donorId,
                        values.get("DonationDate"),
                        values.get("Description"),
                        parseDouble(values.get("Amount"), "Amount"),
                        values.get("Purpose")
                );
            }

            loadDonations();
            FormDialog.showMessage("Success", "Donation recorded successfully.");

        } catch (Exception e) {
            FormDialog.showMessage("Donation Failed", e.getMessage());
        }
    }

    @FXML
    private void modifyDonation() {
        Map<String, Object> selectedDonation = donationTable.getSelectionModel().getSelectedItem();
        String selectedDonationId = selectedDonation == null ? "" : value(selectedDonation, "DonationID");

        Map<String, String> values = FormDialog.show("Modify Donation", List.of(
                text("DonationID", selectedDonationId.isBlank() ? "Donation to update" : selectedDonationId),
                text("DonationDate", "YYYY-MM-DD"),
                choice("DonationType", "Book or Monetary", "Book", "Monetary"),
                text("Description", "Updated description"),
                text("ISBN", "For Book donation only"),
                text("BranchID", "For Book donation only"),
                text("Amount", "For Monetary donation only"),
                text("Purpose", "For Monetary donation only")
        ));

        if (values == null) {
            return;
        }

        try {
            DonationService.updateDonation(
                    parseInt(values.get("DonationID"), "DonationID"),
                    values.get("DonationDate"),
                    values.get("DonationType"),
                    values.get("Description"),
                    values.get("ISBN"),
                    values.get("BranchID"),
                    values.get("Amount"),
                    values.get("Purpose")
            );

            loadDonations();
            FormDialog.showMessage("Success", "Donation updated successfully.");

        } catch (Exception e) {
            FormDialog.showMessage("Modify Failed", e.getMessage());
        }
    }

    @FXML
    private void deleteDonation() {
        Map<String, Object> selectedDonation = donationTable.getSelectionModel().getSelectedItem();
        String selectedDonationId = selectedDonation == null ? "" : value(selectedDonation, "DonationID");

        Map<String, String> values = FormDialog.show("Delete Donation", List.of(
                text("DonationID", selectedDonationId.isBlank() ? "Donation to remove" : selectedDonationId)
        ));

        if (values == null) {
            return;
        }

        try {
            DonationService.deleteDonation(parseInt(values.get("DonationID"), "DonationID"));

            loadDonations();
            FormDialog.showMessage("Success", "Donation deleted successfully.");

        } catch (Exception e) {
            FormDialog.showMessage("Delete Failed", e.getMessage());
        }
    }

    private int parseInt(String value, String label) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            throw new RuntimeException(label + " must be a number.");
        }
    }

    private double parseDouble(String value, String label) {
        try {
            return Double.parseDouble(value.trim());
        } catch (Exception e) {
            throw new RuntimeException(label + " must be a valid amount.");
        }
    }

    private String value(Map<String, Object> row, String key) {
        if (row == null) {
            return "";
        }

        Object value = row.get(key);
        return value == null ? "" : value.toString();
    }
}