package com.comp306.project.controller;

import com.comp306.project.service.AdminSqlService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.List;
import java.util.Map;

import static com.comp306.project.controller.FormDialog.FieldSpec.text;

public class BranchController {

    @FXML private TableView<Map<String, Object>> branchTable;

    @FXML private TableColumn<Map<String, Object>, String> branchIdColumn;
    @FXML private TableColumn<Map<String, Object>, String> headStaffIdColumn;
    @FXML private TableColumn<Map<String, Object>, String> addressColumn;
    @FXML private TableColumn<Map<String, Object>, String> emailColumn;
    @FXML private TableColumn<Map<String, Object>, String> contactColumn;

    @FXML private TableView<Map<String, Object>> staffTable;

    @FXML private TableColumn<Map<String, Object>, String> staffIdColumn;
    @FXML private TableColumn<Map<String, Object>, String> staffNameColumn;
    @FXML private TableColumn<Map<String, Object>, String> staffRoleColumn;

    @FXML private TableView<Map<String, Object>> copiesTable;

    @FXML private TableColumn<Map<String, Object>, String> copyIdColumn;
    @FXML private TableColumn<Map<String, Object>, String> resourceColumn;
    @FXML private TableColumn<Map<String, Object>, String> statusColumn;

    @FXML
    public void initialize() {
        branchIdColumn.setCellValueFactory(data ->
                new SimpleStringProperty(value(data.getValue(), "BranchID")));

        headStaffIdColumn.setCellValueFactory(data ->
                new SimpleStringProperty(value(data.getValue(), "HStaffID")));

        addressColumn.setCellValueFactory(data ->
                new SimpleStringProperty(value(data.getValue(), "PhysicalAddress")));

        emailColumn.setCellValueFactory(data ->
                new SimpleStringProperty(value(data.getValue(), "EmailAddress")));

        contactColumn.setCellValueFactory(data ->
                new SimpleStringProperty(value(data.getValue(), "ContactNumber")));

        staffIdColumn.setCellValueFactory(data ->
                new SimpleStringProperty(value(data.getValue(), "StaffID")));

        staffNameColumn.setCellValueFactory(data ->
                new SimpleStringProperty(value(data.getValue(), "FullName")));

        staffRoleColumn.setCellValueFactory(data ->
                new SimpleStringProperty(value(data.getValue(), "JobTitle")));

        copyIdColumn.setCellValueFactory(data ->
                new SimpleStringProperty(value(data.getValue(), "FormatID")));

        resourceColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        value(data.getValue(), "ISBN") + " - " + value(data.getValue(), "BookTitle")
                ));

        statusColumn.setCellValueFactory(data ->
                new SimpleStringProperty(value(data.getValue(), "AvailabilityStatus")));

        branchTable.getSelectionModel().selectedItemProperty().addListener((obs, oldRow, selectedRow) -> {
            if (selectedRow != null) {
                String branchId = value(selectedRow, "BranchID");
                loadBranchStaff(branchId);
                loadBranchCopies(branchId);
            }
        });

        loadBranches();

    }

    private void loadBranches() {
        List<Map<String, Object>> rows = AdminSqlService.fetchCustomRows("""
                SELECT
                    BranchID,
                    HStaffID,
                    PhysicalAddress,
                    EmailAddress,
                    ContactNumber
                FROM branch
                ORDER BY BranchID
                """);

        branchTable.setItems(FXCollections.observableArrayList(rows));

        if (!rows.isEmpty()) {
            branchTable.getSelectionModel().selectFirst();

            String branchId = value(rows.get(0), "BranchID");
            loadBranchStaff(branchId);
            loadBranchCopies(branchId);
        } else {
            staffTable.getItems().clear();
            copiesTable.getItems().clear();
        }
    }

    private void loadBranchStaff(String branchId) {
        int id;
        try {
            id = Integer.parseInt(branchId.trim());
        } catch (NumberFormatException e) {
            staffTable.getItems().clear();
            return;
        }

        List<Map<String, Object>> rows = AdminSqlService.fetchCustomRows("""
                SELECT
                    s.StaffID,
                    p.FullName,
                    s.JobTitle
                FROM librarian l
                JOIN staff s ON l.StaffID = s.StaffID
                JOIN person p ON s.IDNumber = p.IDNumber
                WHERE l.BranchID = """ + id + """

                UNION

                SELECT
                    s.StaffID,
                    p.FullName,
                    s.JobTitle
                FROM branch b
                JOIN headlibrarian h ON b.HStaffID = h.StaffID
                JOIN staff s ON h.StaffID = s.StaffID
                JOIN person p ON s.IDNumber = p.IDNumber
                WHERE b.BranchID = """ + id + """

                ORDER BY StaffID
                """);

        staffTable.setItems(FXCollections.observableArrayList(rows));
    }


    private void loadBranchCopies(String branchId) {
        if (branchId == null || branchId.isBlank()) {
            copiesTable.getItems().clear();
            return;
        }

        int id;
        try {
            id = Integer.parseInt(branchId.trim());
        } catch (NumberFormatException e) {
            copiesTable.getItems().clear();
            return;
        }

        List<Map<String, Object>> rows = AdminSqlService.fetchCustomRows("""
            SELECT
                f.FormatID,
                b.BookTitle,
                f.AvailabilityStatus
            FROM format f
            JOIN book b ON f.ISBN = b.ISBN
            WHERE f.BranchID = """ + id + """

            ORDER BY f.FormatID
            """);

        copiesTable.setItems(FXCollections.observableArrayList(rows));
    }

    @FXML
    private void addBranch() {
        Map<String, String> values = FormDialog.show("Add Branch", List.of(
                text("HStaffID", "Existing Head Librarian StaffID"),
                text("PhysicalAddress", "Street address"),
                text("EmailAddress", "branch@email.com"),
                text("ContactNumber", "Phone number")
        ));

        if (values == null) return;

        Map<String, Object> result = AdminSqlService.createRecord("branch", Map.of(
                "HStaffID", values.get("HStaffID"),
                "PhysicalAddress", values.get("PhysicalAddress"),
                "EmailAddress", values.get("EmailAddress"),
                "ContactNumber", values.get("ContactNumber")
        ));

        showResult("Add Branch", result);
        loadBranches();
    }

    @FXML
    private void modifyBranch() {
        Map<String, String> values = FormDialog.show("Modify Branch", List.of(
                text("BranchID", "Branch to update"),
                text("HStaffID", "Updated Head Librarian StaffID"),
                text("PhysicalAddress", "Updated address"),
                text("EmailAddress", "Updated email"),
                text("ContactNumber", "Updated contact")
        ));

        if (values == null) return;

        Map<String, Object> result = AdminSqlService.updateRecord(
                "branch",
                Map.of("BranchID", values.get("BranchID")),
                Map.of(
                        "HStaffID", values.get("HStaffID"),
                        "PhysicalAddress", values.get("PhysicalAddress"),
                        "EmailAddress", values.get("EmailAddress"),
                        "ContactNumber", values.get("ContactNumber")
                )
        );

        showResult("Modify Branch", result);
        loadBranches();
    }

    @FXML
    private void assignStaff() {
        Map<String, String> values = FormDialog.show("Assign Staff to Branch", List.of(
                text("StaffID", "Librarian StaffID"),
                text("BranchID", "Assigned BranchID")
        ));

        if (values == null) return;

        Map<String, Object> result = AdminSqlService.createRecord("librarian", Map.of(
                "StaffID", values.get("StaffID"),
                "BranchID", values.get("BranchID")
        ));

        showResult("Assign Staff", result);
        loadBranches();
    }

    @FXML
    private void deleteBranch() {
        Map<String, String> values = FormDialog.show("Delete Branch", List.of(
                text("BranchID", "Branch to delete")
        ));

        if (values == null) return;

        Map<String, Object> result = AdminSqlService.deleteRecord("branch", Map.of(
                "BranchID", values.get("BranchID")
        ));

        showResult("Delete Branch", result);
        loadBranches();
    }

    private void showResult(String title, Map<String, Object> result) {
        if (result.containsKey("error")) {
            FormDialog.showMessage(title + " Failed", result.get("error").toString());
        } else {
            FormDialog.showMessage("Success", title + " completed successfully.");
        }
    }

    private String value(Map<String, Object> row, String key) {
        Object value = row.get(key);
        return value == null ? "" : value.toString();
    }
}