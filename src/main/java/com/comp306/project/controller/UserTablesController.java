package com.comp306.project.controller;

import com.comp306.project.Session;
import com.comp306.project.service.AuthenticationService;
import com.comp306.project.service.BorrowingService;
import com.comp306.project.service.UserPortalService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;


import static com.comp306.project.controller.FormDialog.FieldSpec.choice;
import static com.comp306.project.controller.FormDialog.FieldSpec.fixed;
import static com.comp306.project.controller.FormDialog.FieldSpec.text;
import static javafx.scene.control.TableView.CONSTRAINED_RESIZE_POLICY;

public class UserTablesController {

    @FXML private Label portalStatusLabel;

    @FXML private Label totalOwedLabel;
    @FXML private Label totalPaidLabel;
    @FXML private Label balanceLabel;


    @FXML private TableView<Map<String, Object>> availableBooksTable;
    @FXML private TableColumn<Map<String, Object>, String> availableFormatIdColumn;
    @FXML private TableColumn<Map<String, Object>, String> availableTitleColumn;
    @FXML private TableColumn<Map<String, Object>, String> availableCopyTypeColumn;
    @FXML private TableColumn<Map<String, Object>, String> availableFileTypeColumn;
    @FXML private TableColumn<Map<String, Object>, String> availablePublisherColumn;
    @FXML private TableColumn<Map<String, Object>, String> availableYearColumn;
    @FXML private TableColumn<Map<String, Object>, String> availableCategoryColumn;
    @FXML private TableColumn<Map<String, Object>, String> availableSlotsColumn;
    @FXML private TableColumn<Map<String, Object>, String> availableStatusColumn;

    @FXML private TableView<Map<String, Object>> borrowedBooksTable;
    @FXML private TableColumn<Map<String, Object>, String> borrowedLoanIdColumn;
    @FXML private TableColumn<Map<String, Object>, String> borrowedTitleColumn;
    @FXML private TableColumn<Map<String, Object>, String> borrowedCopyTypeColumn;
    @FXML private TableColumn<Map<String, Object>, String> borrowedFileTypeColumn;
    @FXML private TableColumn<Map<String, Object>, String> borrowedIssueDateColumn;
    @FXML private TableColumn<Map<String, Object>, String> borrowedDueDateColumn;
    @FXML private TableColumn<Map<String, Object>, String> borrowedStatusColumn;

    @FXML private TableView<Map<String, Object>> loanHistoryTable;
    @FXML private TableColumn<Map<String, Object>, String> loanHistoryLoanIdColumn;
    @FXML private TableColumn<Map<String, Object>, String> loanHistoryTitleColumn;
    @FXML private TableColumn<Map<String, Object>, String> loanHistoryCopyTypeColumn;
    @FXML private TableColumn<Map<String, Object>, String> loanHistoryIssueDateColumn;
    @FXML private TableColumn<Map<String, Object>, String> loanHistoryDueDateColumn;
    @FXML private TableColumn<Map<String, Object>, String> loanHistoryStatusColumn;
    @FXML private TableColumn<Map<String, Object>, String> loanHistoryReturnDateColumn;
    @FXML private TableColumn<Map<String, Object>, String> loanHistoryConditionColumn;

    @FXML private TableView<Map<String, Object>> finesTable;
    @FXML private TableColumn<Map<String, Object>, String> fineIdColumn;
    @FXML private TableColumn<Map<String, Object>, String> fineIssueDateColumn;
    @FXML private TableColumn<Map<String, Object>, String> fineTypeColumn;
    @FXML private TableColumn<Map<String, Object>, String> fineBookTitleColumn;
    @FXML private TableColumn<Map<String, Object>, String> fineAmountColumn;
    @FXML private TableColumn<Map<String, Object>, String> fineStatusColumn;

    @FXML private TableView<Map<String, Object>> paymentsTable;
    @FXML private TableColumn<Map<String, Object>, String> paymentIdColumn;
    @FXML private TableColumn<Map<String, Object>, String> paymentDateColumn;
    @FXML private TableColumn<Map<String, Object>, String> paymentAmountColumn;
    @FXML private TableColumn<Map<String, Object>, String> paymentMethodColumn;
    @FXML private TableColumn<Map<String, Object>, String> paymentTypeColumn;
    @FXML private TableColumn<Map<String, Object>, String> paymentFineIdColumn;

    @FXML private TextField memberIdField;
    @FXML private TextField accountStatusField;
    @FXML private TextField idNumberField;
    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField dobField;
    @FXML private TextField addressField;
    @FXML private TextField membershipTierField;
    @FXML private TextField membershipStatusField;
    @FXML private TextField membershipExpiryField;
    @FXML private PasswordField currentPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;

    @FXML
    public void initialize() {
        mapColumnIfPresent(availableFormatIdColumn, "FormatID");
        mapColumnIfPresent(availableTitleColumn, "BookTitle");
        mapColumnIfPresent(availableCopyTypeColumn, "CopyType");
        mapColumnIfPresent(availableFileTypeColumn, "FileType");
        mapColumnIfPresent(availablePublisherColumn, "Publisher");
        mapColumnIfPresent(availableYearColumn, "YearPublished");
        mapColumnIfPresent(availableCategoryColumn, "Category");
        mapColumnIfPresent(availableSlotsColumn, "AvailableSlots");
        mapColumnIfPresent(availableStatusColumn, "AvailabilityStatus");

        mapColumnIfPresent(borrowedLoanIdColumn, "LoanID");
        mapColumnIfPresent(borrowedTitleColumn, "BookTitle");
        mapColumnIfPresent(borrowedCopyTypeColumn, "CopyType");
        mapColumnIfPresent(borrowedFileTypeColumn, "FileType");
        mapColumnIfPresent(borrowedIssueDateColumn, "IssueDate");
        mapColumnIfPresent(borrowedDueDateColumn, "DueDate");
        mapColumnIfPresent(borrowedStatusColumn, "LoanStatus");

        mapColumnIfPresent(loanHistoryLoanIdColumn, "LoanID");
        mapColumnIfPresent(loanHistoryTitleColumn, "BookTitle");
        mapColumnIfPresent(loanHistoryCopyTypeColumn, "CopyType");
        mapColumnIfPresent(loanHistoryIssueDateColumn, "IssueDate");
        mapColumnIfPresent(loanHistoryDueDateColumn, "DueDate");
        mapColumnIfPresent(loanHistoryStatusColumn, "LoanStatus");
        mapColumnIfPresent(loanHistoryReturnDateColumn, "ReturnDate");
        mapColumnIfPresent(loanHistoryConditionColumn, "ItemCondition");

        mapColumnIfPresent(fineIdColumn, "FineID");
        mapColumnIfPresent(fineIssueDateColumn, "IssueDate");
        mapColumnIfPresent(fineTypeColumn, "FineType");
        mapColumnIfPresent(fineBookTitleColumn, "BookTitle");
        mapColumnIfPresent(fineAmountColumn, "Amount");
        mapColumnIfPresent(fineStatusColumn, "PaymentStatus");

        mapColumnIfPresent(paymentIdColumn, "PaymentID");
        mapColumnIfPresent(paymentDateColumn, "PaymentDate");
        mapColumnIfPresent(paymentAmountColumn, "Amount");
        mapColumnIfPresent(paymentMethodColumn, "PaymentMethod");
        mapColumnIfPresent(paymentTypeColumn, "SettlementType");
        mapColumnIfPresent(paymentFineIdColumn, "FineID");

        if (availableBooksTable != null) availableBooksTable.setColumnResizePolicy(CONSTRAINED_RESIZE_POLICY);
        if (borrowedBooksTable != null) borrowedBooksTable.setColumnResizePolicy(CONSTRAINED_RESIZE_POLICY);
        if (loanHistoryTable != null) loanHistoryTable.setColumnResizePolicy(CONSTRAINED_RESIZE_POLICY);
        if (finesTable != null) finesTable.setColumnResizePolicy(CONSTRAINED_RESIZE_POLICY);
        if (paymentsTable != null) paymentsTable.setColumnResizePolicy(CONSTRAINED_RESIZE_POLICY);

        if (memberIdField != null) {
            loadProfile();
        }

        refreshUserTables();
    }

    @FXML
    private void refreshUserTables() {
        try {
            BorrowingService.syncOverdueLoanStatuses();
            BorrowingService.syncReturnedLoanStatuses();

            int memberId = activeMemberId();

            if (availableBooksTable != null) {
                availableBooksTable.setItems(FXCollections.observableArrayList(UserPortalService.getAvailableBooks()));
            }

            if (borrowedBooksTable != null) {
                borrowedBooksTable.setItems(FXCollections.observableArrayList(UserPortalService.getBorrowedBooks(memberId)));
            }

            if (loanHistoryTable != null) {
                loanHistoryTable.setItems(FXCollections.observableArrayList(UserPortalService.getLoanHistory(memberId)));
            }

            if (finesTable != null) {
                finesTable.setItems(FXCollections.observableArrayList(UserPortalService.getFines(memberId)));
            }

            if (paymentsTable != null) {
                paymentsTable.setItems(FXCollections.observableArrayList(UserPortalService.getPayments(memberId)));
                loadPaymentBalance();
            }


            setStatus("Dashboard refreshed.");

        } catch (Exception e) {
            setStatus(e.getMessage());
        }
    }

    @FXML
    private void refreshPortal() {
        if (memberIdField != null) {
            loadProfile();
        }

        refreshUserTables();
    }

    @FXML
    private void borrowSelectedDigitalBook() {
        Map<String, Object> selectedBook = availableBooksTable.getSelectionModel().getSelectedItem();

        if (selectedBook == null) {
            FormDialog.showMessage("Select Book", "Select a digital book first.");
            return;
        }

        if (!"Digital".equalsIgnoreCase(value(selectedBook, "CopyType"))) {
            FormDialog.showMessage("Digital Borrowing", "Only digital books can be borrowed online.");
            return;
        }

        try {
            BorrowingService.borrowDigitalBook(
                    activeMemberId(),
                    parseInt(value(selectedBook, "FormatID"), "FormatID")
            );

            refreshUserTables();
            setStatus("Borrowed " + value(selectedBook, "BookTitle") + ".");

        } catch (Exception e) {
            FormDialog.showMessage("Borrow Failed", e.getMessage());
            setStatus(e.getMessage());
        }
    }

    @FXML
    private void returnSelectedDigitalBook() {
        Map<String, Object> selectedLoan = borrowedBooksTable.getSelectionModel().getSelectedItem();

        if (selectedLoan == null) {
            FormDialog.showMessage("Select Loan", "Select one of your borrowed books first.");
            return;
        }

        if (!"Digital".equalsIgnoreCase(value(selectedLoan, "CopyType"))) {
            FormDialog.showMessage("Branch Return Required", "Physical books must be returned at a branch.");
            return;
        }

        try {
            BorrowingService.returnDigitalBook(
                    activeMemberId(),
                    parseInt(value(selectedLoan, "LoanID"), "LoanID")
            );

            refreshUserTables();
            setStatus("Returned " + value(selectedLoan, "BookTitle") + ".");

        } catch (Exception e) {
            FormDialog.showMessage("Return Failed", e.getMessage());
            setStatus(e.getMessage());
        }
    }

    @FXML
    private void renewSelectedLoan() {
        Map<String, Object> selectedLoan = borrowedBooksTable.getSelectionModel().getSelectedItem();

        if (selectedLoan == null) {
            FormDialog.showMessage("Select Loan", "Select a borrowed book first.");
            return;
        }

        Map<String, String> values = FormDialog.show("Renew Loan", List.of(
                fixed("LoanID", value(selectedLoan, "LoanID")),
                text("NewDueDate", LocalDate.now().plusDays(14).toString())
        ));

        if (values == null) {
            return;
        }

        try {
            BorrowingService.renewLoan(
                    parseInt(value(selectedLoan, "LoanID"), "LoanID"),
                    values.get("NewDueDate")
            );

            refreshUserTables();
            setStatus("Loan renewed until " + values.get("NewDueDate") + ".");

        } catch (Exception e) {
            FormDialog.showMessage("Renew Failed", e.getMessage());
            setStatus(e.getMessage());
        }
    }

    @FXML
    private void savePersonalInfo() {
        try {
            UserPortalService.updateProfile(
                    activeMemberId(),
                    fullNameField.getText(),
                    emailField.getText(),
                    phoneField.getText(),
                    dobField.getText(),
                    addressField.getText()
            );

            loadProfile();
            setStatus("Personal information updated.");

        } catch (Exception e) {
            FormDialog.showMessage("Profile Update Failed", e.getMessage());
            setStatus(e.getMessage());
        }
    }

    @FXML
    private void changePassword() {
        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (currentPassword == null || currentPassword.isBlank()) {
            FormDialog.showMessage("Password Not Changed", "Current password is required.");
            return;
        }

        if (newPassword == null || newPassword.length() < 6) {
            FormDialog.showMessage("Password Not Changed", "New password must be at least 6 characters.");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            FormDialog.showMessage("Password Not Changed", "New password and confirmation do not match.");
            return;
        }

        if (!AuthenticationService.authenticateMember(Session.getActiveMemberId(), currentPassword)) {
            FormDialog.showMessage("Password Not Changed", "Current password is incorrect.");
            return;
        }

        try {
            UserPortalService.updatePassword(activeMemberId(), newPassword);

            currentPasswordField.clear();
            newPasswordField.clear();
            confirmPasswordField.clear();

            setStatus("Password updated.");

        } catch (Exception e) {
            FormDialog.showMessage("Password Update Failed", e.getMessage());
            setStatus(e.getMessage());
        }
    }

    @FXML
    private void makePayment() {
        Map<String, String> values = FormDialog.show("Make Payment", List.of(
                choice("PaymentMethod", "Cash, Card, or EFT", "Cash", "Card", "EFT"),
                text("Amount", "Payment amount")
        ));

        if (values == null) {
            return;
        }

        String paymentMethod = values.get("PaymentMethod");
        String amountText = values.get("Amount");

        if (paymentMethod == null || paymentMethod.isBlank()) {
            FormDialog.showMessage("Payment Failed", "Choose a payment method.");
            return;
        }

        double amount;

        try {
            amount = Double.parseDouble(amountText);

            if (amount <= 0) {
                throw new NumberFormatException();
            }

        } catch (Exception ignored) {
            FormDialog.showMessage("Payment Failed", "Amount must be a number greater than zero.");
            return;
        }

        try {
            UserPortalService.recordPayment(activeMemberId(), amount, paymentMethod);
            refreshUserTables();
            setStatus("Payment recorded.");

        } catch (Exception e) {
            FormDialog.showMessage("Payment Failed", e.getMessage());
            setStatus(e.getMessage());
        }
    }

    private void loadPaymentBalance() {
        try {
            Map<String, Object> balance = UserPortalService.getPaymentBalance(activeMemberId());

            double totalOwed = toDouble(balance.get("TotalOwed"));
            double totalPaid = toDouble(balance.get("TotalPaid"));
            double remaining = toDouble(balance.get("Balance"));

            if (totalOwedLabel != null) {
                totalOwedLabel.setText(String.format("R %.2f", totalOwed));
            }

            if (totalPaidLabel != null) {
                totalPaidLabel.setText(String.format("R %.2f", totalPaid));
            }

            if (balanceLabel != null) {
                balanceLabel.setText(String.format("R %.2f", remaining));
            }

        } catch (Exception e) {
            setStatus(e.getMessage());
        }
    }

    private void loadProfile() {
        try {
            Map<String, Object> profile = UserPortalService.getProfile(activeMemberId());

            memberIdField.setText(value(profile, "MemberID"));
            accountStatusField.setText(value(profile, "AccountStatus"));
            idNumberField.setText(value(profile, "IDNumber"));
            fullNameField.setText(value(profile, "FullName"));
            emailField.setText(value(profile, "EmailAddress"));
            phoneField.setText(value(profile, "PhoneNumber"));
            dobField.setText(value(profile, "DateOfBirth"));
            addressField.setText(value(profile, "HomeAddress"));
            membershipTierField.setText(value(profile, "MembershipTier"));
            membershipStatusField.setText(value(profile, "MembershipStatus"));
            membershipExpiryField.setText(value(profile, "ExpiryDate"));

        } catch (Exception e) {
            setStatus(e.getMessage());
        }
    }

    private void mapColumnIfPresent(TableColumn<Map<String, Object>, String> column, String key) {
        if (column != null) {
            column.setCellValueFactory(data -> new SimpleStringProperty(value(data.getValue(), key)));
        }
    }

    private int activeMemberId() {
        return parseInt(Session.getActiveMemberId(), "MemberID");
    }

    private int parseInt(String value, String label) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            throw new RuntimeException(label + " must be a number.");
        }
    }

    private double toDouble(Object value) {
        if (value == null) {
            return 0;
        }

        try {
            return Double.parseDouble(value.toString());
        } catch (Exception e) {
            return 0;
        }
    }

    private void setStatus(String message) {
        if (portalStatusLabel != null) {
            portalStatusLabel.setText(message == null ? "" : message);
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