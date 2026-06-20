package com.comp306.project.controller;

import com.comp306.project.service.AdminSqlService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.comp306.project.controller.FormDialog.FieldSpec.text;

public class AdminTablesController {

    private static final Map<String, List<String>> TABLE_COLUMNS = createTableColumns();
    private static final Map<String, List<String>> TABLE_PRIMARY_KEYS = createPrimaryKeys();

    @FXML
    private ComboBox<String> tableSelector;

    @FXML
    private TableView<Map<String, Object>> tableView;

    @FXML
    public void initialize(){
        tableSelector.getItems().setAll(TABLE_COLUMNS.keySet());
        tableSelector.setValue("person");
        rebuildPlaceholderColumns();
    }

    @FXML
    private void rebuildPlaceholderColumns() {
        tableView.getColumns().clear();

        for (String columnName : columnsForSelectedTable()) {
            TableColumn<Map<String, Object>, String> column = new TableColumn<>(columnName);
            column.setPrefWidth(140);

            column.setCellValueFactory(data -> {
                Object value = data.getValue().get(columnName);
                return new SimpleStringProperty(value == null ? "" : value.toString());
            });

            tableView.getColumns().add(column);
        }

        loadSelectedTableRows();
    }

    private void loadSelectedTableRows() {
        List<Map<String, Object>> rows = AdminSqlService.fetchTableRows(selectedTable());
        tableView.setItems(FXCollections.observableArrayList(rows));
    }

    @FXML
    private void addRecord() {
        List<FormDialog.FieldSpec> fields = new ArrayList<>();

        for (String column : columnsForSelectedTable()) {
            fields.add(text(column, "Value for " + selectedTable() + "." + column));
        }

        Map<String, String> values = FormDialog.show("Add " + selectedTable() + " Record", fields);

        if (values == null) {
            return;
        }

        Map<String, Object> result = AdminSqlService.createRecord(selectedTable(), values);

        if (result.containsKey("error")) {
            FormDialog.showMessage("Add Failed", result.get("error").toString());
        } else {
            FormDialog.showMessage("Success", "Record added successfully.");
            loadSelectedTableRows();
        }
    }

    @FXML
    private void modifyRecord() {
        List<FormDialog.FieldSpec> fields = new ArrayList<>();

        for (String key : primaryKeysForSelectedTable()) {
            fields.add(text(key, "Primary key value"));
        }

        for (String column : columnsForSelectedTable()) {
            if (!primaryKeysForSelectedTable().contains(column)) {
                fields.add(text(column, "Updated value, leave blank to keep unchanged"));
            }
        }

        Map<String, String> values = FormDialog.show("Modify " + selectedTable() + " Record", fields);

        if (values == null) {
            return;
        }

        Map<String, String> primaryKeys = new LinkedHashMap<>();
        Map<String, String> updates = new LinkedHashMap<>();

        for (String key : primaryKeysForSelectedTable()) {
            primaryKeys.put(key, values.get(key));
        }

        for (String column : columnsForSelectedTable()) {
            if (!primaryKeysForSelectedTable().contains(column)) {
                String value = values.get(column);

                if (value != null && !value.isBlank()) {
                    updates.put(column, value);
                }
            }
        }

        Map<String, Object> result = AdminSqlService.updateRecord(selectedTable(), primaryKeys, updates);

        if (result.containsKey("error")) {
            FormDialog.showMessage("Modify Failed", result.get("error").toString());
        } else {
            FormDialog.showMessage("Success", "Record updated successfully.");
            loadSelectedTableRows();
        }
    }

    @FXML
    private void deleteRecord() {
        List<FormDialog.FieldSpec> fields = new ArrayList<>();

        for (String key : primaryKeysForSelectedTable()) {
            fields.add(text(key, "Primary key value"));
        }

        Map<String, String> values = FormDialog.show("Delete " + selectedTable() + " Record", fields);

        if (values == null) {
            return;
        }

        Map<String, String> primaryKeys = new LinkedHashMap<>();

        for (String key : primaryKeysForSelectedTable()) {
            primaryKeys.put(key, values.get(key));
        }

        Map<String, Object> result = AdminSqlService.deleteRecord(selectedTable(), primaryKeys);

        if (result.containsKey("error")) {
            FormDialog.showMessage("Delete Failed", result.get("error").toString());
        } else {
            FormDialog.showMessage("Success", "Record deleted successfully.");
            loadSelectedTableRows();
        }
    }

    private String selectedTable() {
        return tableSelector.getValue() == null ? "person" : tableSelector.getValue();
    }

    private List<String> columnsForSelectedTable() {
        return TABLE_COLUMNS.getOrDefault(selectedTable(), List.of());
    }

    private List<String> primaryKeysForSelectedTable() {
        return TABLE_PRIMARY_KEYS.getOrDefault(selectedTable(), List.of());
    }

    private static Map<String, List<String>> createTableColumns() {
        Map<String, List<String>> columns = new LinkedHashMap<>();

        columns.put("adultmembership", List.of("MembershipID", "EmploymentStatus"));
        columns.put("author", List.of("AuthorID", "FullName", "Nationality", "DateOfBirth"));
        columns.put("book", List.of("ISBN", "BookTitle", "Publisher", "YearPublished", "CategoryID"));
        columns.put("bookauthor", List.of("AuthorID", "ISBN"));
        columns.put("bookdonation", List.of("DonationID", "ISBN", "BranchID"));
        columns.put("branch", List.of("BranchID", "HStaffID", "PhysicalAddress", "EmailAddress", "ContactNumber"));
        columns.put("category", List.of("CategoryID", "CategoryName", "Description", "Genre"));
        columns.put("childmembership", List.of("MembershipID", "GuardianMemberID"));
        columns.put("damagefee", List.of("FineID", "DamageSeverity"));
        columns.put("digitalcopy", List.of("FormatID", "FileType", "MaxConcurrentUsers"));
        columns.put("donation", List.of("DonationID", "DonorID", "DonationDate", "DonationType", "Description"));
        columns.put("donor", List.of("DonorID", "IDNumber"));
        columns.put("fine", List.of("FineID", "IssueDate", "FineType", "Amount", "PaymentStatus", "ReturnID"));
        columns.put("format", List.of("FormatID", "AvailabilityStatus", "DateAcquired", "BranchID", "ISBN"));
        columns.put("headlibrarian", List.of("StaffID", "ClearanceLevel"));
        columns.put("latereturnfee", List.of("FineID", "DaysOverdue"));
        columns.put("librarian", List.of("StaffID", "BranchID"));
        columns.put("loan", List.of("LoanID", "IssueDate", "DueDate", "LoanStatus", "FormatID", "MemberID"));
        columns.put("lostfee", List.of("FineID", "ReplacementCost"));
        columns.put("member", List.of("MemberID", "IDNumber", "AccountStatus"));
        columns.put("membership", List.of("MembershipID", "MemberID", "MembershipTier", "StartDate", "ExpiryDate", "CurrentStatus"));
        columns.put("monetarydonation", List.of("DonationID", "Amount", "Purpose"));
        columns.put("payment", List.of("PaymentID", "PaymentDate", "Amount", "PaymentMethod", "MemberID"));
        columns.put("person", List.of("IDNumber", "FullName", "EmailAddress", "PhoneNumber", "DateOfBirth", "HomeAddress", "PasswordHash"));
        columns.put("physicalcopy", List.of("FormatID", "ShelfLocation", "ItemCondition"));
        columns.put("returnrecord", List.of("ReturnID", "ReturnDate", "ItemCondition", "Overdue", "StaffID", "LoanID"));
        columns.put("settlement", List.of("SettlementID", "PaymentID", "FineID", "MembershipID", "SettlementType"));
        columns.put("staff", List.of("StaffID", "IDNumber", "EmplStartDate", "Salary", "JobTitle"));

        return columns;
    }

    private static Map<String, List<String>> createPrimaryKeys() {
        Map<String, List<String>> keys = new LinkedHashMap<>();

        keys.put("adultmembership", List.of("MembershipID"));
        keys.put("author", List.of("AuthorID"));
        keys.put("book", List.of("ISBN"));
        keys.put("bookauthor", List.of("AuthorID", "ISBN"));
        keys.put("bookdonation", List.of("DonationID"));
        keys.put("branch", List.of("BranchID"));
        keys.put("category", List.of("CategoryID"));
        keys.put("childmembership", List.of("MembershipID"));
        keys.put("damagefee", List.of("FineID"));
        keys.put("digitalcopy", List.of("FormatID"));
        keys.put("donation", List.of("DonationID"));
        keys.put("donor", List.of("DonorID"));
        keys.put("fine", List.of("FineID"));
        keys.put("format", List.of("FormatID"));
        keys.put("headlibrarian", List.of("StaffID"));
        keys.put("latereturnfee", List.of("FineID"));
        keys.put("librarian", List.of("StaffID"));
        keys.put("loan", List.of("LoanID"));
        keys.put("lostfee", List.of("FineID"));
        keys.put("member", List.of("MemberID"));
        keys.put("membership", List.of("MembershipID"));
        keys.put("monetarydonation", List.of("DonationID"));
        keys.put("payment", List.of("PaymentID"));
        keys.put("person", List.of("IDNumber"));
        keys.put("physicalcopy", List.of("FormatID"));
        keys.put("returnrecord", List.of("ReturnID"));
        keys.put("settlement", List.of("SettlementID"));
        keys.put("staff", List.of("StaffID"));

        return keys;
    }
}
