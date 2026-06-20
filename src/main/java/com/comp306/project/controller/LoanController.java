package com.comp306.project.controller;

import com.comp306.project.Session;
import com.comp306.project.db.DatabaseConnection;
import com.comp306.project.service.AdminSqlService;
import com.comp306.project.service.BorrowingService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.comp306.project.controller.FormDialog.FieldSpec.choice;
import static com.comp306.project.controller.FormDialog.FieldSpec.fixed;
import static com.comp306.project.controller.FormDialog.FieldSpec.text;

public class LoanController {

    @FXML private TextField loanSearchField;

    @FXML private TableView<Map<String, Object>> loanTable;

    @FXML private TableColumn<Map<String, Object>, String> loanIdColumn;
    @FXML private TableColumn<Map<String, Object>, String> memberIdColumn;
    @FXML private TableColumn<Map<String, Object>, String> formatIdColumn;
    @FXML private TableColumn<Map<String, Object>, String> resourceColumn;
    @FXML private TableColumn<Map<String, Object>, String> issueDateColumn;
    @FXML private TableColumn<Map<String, Object>, String> dueDateColumn;
    @FXML private TableColumn<Map<String, Object>, String> statusColumn;
    @FXML private TableColumn<Map<String, Object>, String> returnDateColumn;

    @FXML
    public void initialize() {
        loanIdColumn.setCellValueFactory(data -> new SimpleStringProperty(value(data.getValue(), "LoanID")));
        memberIdColumn.setCellValueFactory(data -> new SimpleStringProperty(value(data.getValue(), "MemberID")));
        formatIdColumn.setCellValueFactory(data -> new SimpleStringProperty(value(data.getValue(), "FormatID")));
        resourceColumn.setCellValueFactory(data -> new SimpleStringProperty(value(data.getValue(), "Resource")));
        issueDateColumn.setCellValueFactory(data -> new SimpleStringProperty(value(data.getValue(), "IssueDate")));
        dueDateColumn.setCellValueFactory(data -> new SimpleStringProperty(value(data.getValue(), "DueDate")));
        statusColumn.setCellValueFactory(data -> new SimpleStringProperty(value(data.getValue(), "DisplayStatus")));
        returnDateColumn.setCellValueFactory(data -> new SimpleStringProperty(value(data.getValue(), "ReturnDate")));

        loanTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        loadLoans();
    }

    @FXML
    private void searchLoans() {
        String search = loanSearchField == null ? "" : loanSearchField.getText();
        loadLoans(search);
    }

    @FXML
    private void refreshLoans() {
        if (loanSearchField != null) {
            loanSearchField.clear();
        }

        loanTable.getSelectionModel().clearSelection();
        BorrowingService.syncOverdueLoanStatuses();
        BorrowingService.syncReturnedLoanStatuses();
        loadLoans();
    }

    private void loadLoans() {
        loadLoans("");
    }

    private void loadLoans(String searchText) {
        BorrowingService.syncOverdueLoanStatuses();
        BorrowingService.syncReturnedLoanStatuses();

        String search = searchText == null ? "" : searchText.trim();

        String sql = """
                SELECT
                    l.LoanID,
                    l.MemberID,
                    l.FormatID,
                    CONCAT(l.FormatID, ' - ', b.BookTitle) AS Resource,
                    l.IssueDate,
                    l.DueDate,
                    l.LoanStatus,
                    rr.ReturnDate,
                    CASE
                        WHEN rr.ReturnID IS NOT NULL THEN 'Returned'
                        ELSE l.LoanStatus
                    END AS DisplayStatus
                FROM loan l
                JOIN format f ON l.FormatID = f.FormatID
                JOIN book b ON f.ISBN = b.ISBN
                LEFT JOIN returnrecord rr ON l.LoanID = rr.LoanID
                """;

        if (!search.isBlank()) {
            String safe = search.replace("'", "''");

            sql += """
                    WHERE CAST(l.LoanID AS CHAR) LIKE '%""" + safe + """
                    %'
                       OR CAST(l.MemberID AS CHAR) LIKE '%""" + safe + """
                    %'
                       OR CAST(l.FormatID AS CHAR) LIKE '%""" + safe + """
                    %'
                       OR b.BookTitle LIKE '%""" + safe + """
                    %'
                    """;
        }

        sql += """
                ORDER BY l.LoanID
                """;

        List<Map<String, Object>> rows = AdminSqlService.fetchCustomRows(sql);
        loanTable.setItems(FXCollections.observableArrayList(rows));
    }

    @FXML
    private void borrowCopy() {
        if (Session.isUser() && !Session.hasActiveMemberId()) {
            FormDialog.showMessage("MemberID Required", "Enter a MemberID before borrowing.");
            return;
        }

        List<FormDialog.FieldSpec> fields = new ArrayList<>();

        if (Session.isUser()) {
            fields.add(fixed("MemberID", Session.getActiveMemberId()));
        } else {
            fields.add(text("MemberID", "Existing MemberID"));
        }

        fields.add(text("FormatID", "Available format/copy ID"));

        Map<String, String> values = FormDialog.show("Borrow Copy", fields);

        if (values == null) {
            return;
        }

        try {
            int memberId = parseInt(values.get("MemberID"), "MemberID");
            int formatId = parseInt(values.get("FormatID"), "FormatID");

            BorrowingService.borrowBook(memberId, formatId);

            loadLoans();
            FormDialog.showMessage("Success", "Book borrowed successfully.");

        } catch (Exception e) {
            FormDialog.showMessage("Borrow Failed", e.getMessage());
        }
    }

    @FXML
    private void returnCopy() {
        Map<String, Object> selectedLoan = loanTable.getSelectionModel().getSelectedItem();

        String selectedLoanId = selectedLoan == null ? "" : value(selectedLoan, "LoanID");

        Map<String, String> values = FormDialog.show("Return Copy", List.of(
                text("LoanID", selectedLoanId.isBlank() ? "Loan to return" : selectedLoanId),
                text("ReturnDate", LocalDate.now().toString()),
                choice("ItemCondition", "Select condition", "Good", "Damaged", "Lost")
        ));

        if (values == null) {
            return;
        }

        try {
            int loanId = parseInt(values.get("LoanID"), "LoanID");

            BorrowingService.returnBook(
                    loanId,
                    values.get("ReturnDate"),
                    values.get("ItemCondition")
            );

            loadLoans();
            FormDialog.showMessage("Success", "Book returned successfully.");

        } catch (Exception e) {
            FormDialog.showMessage("Return Failed", e.getMessage());
        }
    }

    @FXML
    private void renewLoan() {
        Map<String, Object> selectedLoan = loanTable.getSelectionModel().getSelectedItem();

        String selectedLoanId = selectedLoan == null ? "" : value(selectedLoan, "LoanID");

        Map<String, String> values = FormDialog.show("Renew Borrowing", List.of(
                text("LoanID", selectedLoanId.isBlank() ? "Loan to renew" : selectedLoanId),
                text("NewDueDate", LocalDate.now().plusDays(14).toString())
        ));

        if (values == null) {
            return;
        }

        try {
            int loanId = parseInt(values.get("LoanID"), "LoanID");

            BorrowingService.renewLoan(
                    loanId,
                    values.get("NewDueDate")
            );

            loadLoans();
            FormDialog.showMessage("Success", "Loan renewed successfully.");

        } catch (Exception e) {
            FormDialog.showMessage("Renew Failed", e.getMessage());
        }
    }

    @FXML
    private void deleteLoan() {
        Map<String, Object> selectedLoan = loanTable.getSelectionModel().getSelectedItem();

        String selectedLoanId = selectedLoan == null ? "" : value(selectedLoan, "LoanID");

        Map<String, String> values = FormDialog.show("Delete Borrowing Record", List.of(
                text("LoanID", selectedLoanId.isBlank() ? "Record to remove" : selectedLoanId)
        ));

        if (values == null) {
            return;
        }

        try {
            int loanId = parseInt(values.get("LoanID"), "LoanID");
            deleteLoanCascade(loanId);
            loadLoans();
            FormDialog.showMessage("Success", "Loan deleted successfully.");

        } catch (Exception e) {
            FormDialog.showMessage("Delete Failed", e.getMessage());
        }
    }

    private void deleteLoanCascade(int loanId) throws Exception {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(
                    "DELETE s FROM settlement s JOIN fine f ON s.FineID = f.FineID JOIN returnrecord rr ON f.ReturnID = rr.ReturnID WHERE rr.LoanID = ?")) {
                stmt.setInt(1, loanId);
                stmt.executeUpdate();
            }

            try (PreparedStatement stmt = conn.prepareStatement(
                    "DELETE f FROM fine f JOIN returnrecord rr ON f.ReturnID = rr.ReturnID WHERE rr.LoanID = ?")) {
                stmt.setInt(1, loanId);
                stmt.executeUpdate();
            }

            try (PreparedStatement stmt = conn.prepareStatement(
                    "DELETE FROM returnrecord WHERE LoanID = ?")) {
                stmt.setInt(1, loanId);
                stmt.executeUpdate();
            }

            try (PreparedStatement stmt = conn.prepareStatement(
                    "DELETE FROM loan WHERE LoanID = ?")) {
                stmt.setInt(1, loanId);
                int rows = stmt.executeUpdate();
                if (rows == 0) {
                    throw new RuntimeException("LoanID not found.");
                }
            }

            conn.commit();
        }
    }

    private int parseInt(String value, String label) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            throw new RuntimeException(label + " must be a number.");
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