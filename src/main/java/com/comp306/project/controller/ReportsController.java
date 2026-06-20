package com.comp306.project.controller;

import com.comp306.project.service.AdminSqlService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.Map;

public class ReportsController {

    @FXML private TableView<Map<String, Object>> report1Table;
    @FXML private TableColumn<Map<String, Object>, String> r1MemberIdCol;
    @FXML private TableColumn<Map<String, Object>, String> r1NameCol;
    @FXML private TableColumn<Map<String, Object>, String> r1TierCol;
    @FXML private TableColumn<Map<String, Object>, String> r1StatusCol;
    @FXML private TableColumn<Map<String, Object>, String> r1TotalCol;
    @FXML private TableColumn<Map<String, Object>, String> r1ActiveCol;
    @FXML private TableColumn<Map<String, Object>, String> r1OverdueCol;
    @FXML private TableColumn<Map<String, Object>, String> r1ReturnedCol;

    @FXML private TableView<Map<String, Object>> report2Table;
    @FXML private TableColumn<Map<String, Object>, String> r2LoanIdCol;
    @FXML private TableColumn<Map<String, Object>, String> r2MemberCol;
    @FXML private TableColumn<Map<String, Object>, String> r2TitleCol;
    @FXML private TableColumn<Map<String, Object>, String> r2IssuedCol;
    @FXML private TableColumn<Map<String, Object>, String> r2DueCol;
    @FXML private TableColumn<Map<String, Object>, String> r2StatusCol;
    @FXML private TableColumn<Map<String, Object>, String> r2DaysCol;
    @FXML private TableColumn<Map<String, Object>, String> r2FinesCol;
    @FXML private TableColumn<Map<String, Object>, String> r2FineTypesCol;

    @FXML private TableView<Map<String, Object>> report3Table;
    @FXML private TableColumn<Map<String, Object>, String> r3BranchIdCol;
    @FXML private TableColumn<Map<String, Object>, String> r3AddressCol;
    @FXML private TableColumn<Map<String, Object>, String> r3ContactCol;
    @FXML private TableColumn<Map<String, Object>, String> r3TotalCopiesCol;
    @FXML private TableColumn<Map<String, Object>, String> r3AvailCol;
    @FXML private TableColumn<Map<String, Object>, String> r3BorrowedCol;
    @FXML private TableColumn<Map<String, Object>, String> r3StaffCol;
    @FXML private TableColumn<Map<String, Object>, String> r3LoansCol;

    @FXML
    public void initialize() {
        map(r1MemberIdCol, "MemberID");
        map(r1NameCol, "FullName");
        map(r1TierCol, "MembershipTier");
        map(r1StatusCol, "AccountStatus");
        map(r1TotalCol, "TotalLoans");
        map(r1ActiveCol, "ActiveLoans");
        map(r1OverdueCol, "OverdueLoans");
        map(r1ReturnedCol, "ReturnedLoans");
        report1Table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        map(r2LoanIdCol, "LoanID");
        map(r2MemberCol, "MemberName");
        map(r2TitleCol, "BookTitle");
        map(r2IssuedCol, "IssueDate");
        map(r2DueCol, "DueDate");
        map(r2StatusCol, "LoanStatus");
        map(r2DaysCol, "DaysOverdue");
        map(r2FinesCol, "TotalFines");
        map(r2FineTypesCol, "FineTypes");
        report2Table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        map(r3BranchIdCol, "BranchID");
        map(r3AddressCol, "PhysicalAddress");
        map(r3ContactCol, "ContactNumber");
        map(r3TotalCopiesCol, "TotalCopies");
        map(r3AvailCol, "AvailableCopies");
        map(r3BorrowedCol, "BorrowedCopies");
        map(r3StaffCol, "StaffCount");
        map(r3LoansCol, "TotalActiveLoans");
        report3Table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        loadAllReports();
    }

    @FXML
    private void refreshReport1() {
        loadReport1();
    }

    @FXML
    private void refreshReport2() {
        loadReport2();
    }

    @FXML
    private void refreshReport3() {
        loadReport3();
    }

    private void loadAllReports() {
        loadReport1();
        loadReport2();
        loadReport3();
    }

    private void loadReport1() {
        String sql = """
                SELECT
                    m.MemberID,
                    p.FullName,
                    COALESCE(ms.MembershipTier, 'None') AS MembershipTier,
                    m.AccountStatus,
                    COUNT(l.LoanID) AS TotalLoans,
                    SUM(CASE WHEN l.LoanStatus = 'Active'   THEN 1 ELSE 0 END) AS ActiveLoans,
                    SUM(CASE WHEN l.LoanStatus = 'Overdue'  THEN 1 ELSE 0 END) AS OverdueLoans,
                    SUM(CASE WHEN l.LoanStatus = 'Returned' THEN 1 ELSE 0 END) AS ReturnedLoans
                FROM member m
                JOIN person p ON m.IDNumber = p.IDNumber
                LEFT JOIN loan l ON m.MemberID = l.MemberID
                LEFT JOIN membership ms ON m.MemberID = ms.MemberID
                GROUP BY m.MemberID, p.FullName, ms.MembershipTier, m.AccountStatus
                ORDER BY TotalLoans DESC, OverdueLoans DESC
                """;

        report1Table.setItems(FXCollections.observableArrayList(AdminSqlService.fetchCustomRows(sql)));
    }

    private void loadReport2() {
        String sql = """
                SELECT
                    l.LoanID,
                    p.FullName AS MemberName,
                    b.BookTitle,
                    l.IssueDate,
                    l.DueDate,
                    l.LoanStatus,
                    GREATEST(DATEDIFF(CURDATE(), l.DueDate), 0) AS DaysOverdue,
                    COALESCE(SUM(f.Amount), 0) AS TotalFines,
                    COALESCE(GROUP_CONCAT(DISTINCT f.FineType SEPARATOR ', '), 'None') AS FineTypes
                FROM loan l
                JOIN member m ON l.MemberID = m.MemberID
                JOIN person p ON m.IDNumber = p.IDNumber
                JOIN format fmt ON l.FormatID = fmt.FormatID
                JOIN book b ON fmt.ISBN = b.ISBN
                LEFT JOIN returnrecord rr ON l.LoanID = rr.LoanID
                LEFT JOIN fine f ON rr.ReturnID = f.ReturnID
                WHERE l.LoanStatus IN ('Active', 'Overdue')
                GROUP BY l.LoanID, p.FullName, b.BookTitle, l.IssueDate, l.DueDate, l.LoanStatus
                ORDER BY l.LoanStatus DESC, DaysOverdue DESC
                """;

        report2Table.setItems(FXCollections.observableArrayList(AdminSqlService.fetchCustomRows(sql)));
    }

    private void loadReport3() {
        String sql = """
                SELECT
                    br.BranchID,
                    br.PhysicalAddress,
                    br.ContactNumber,
                    COUNT(DISTINCT f.FormatID) AS TotalCopies,
                    SUM(CASE WHEN f.AvailabilityStatus = 'Available' THEN 1 ELSE 0 END) AS AvailableCopies,
                    SUM(CASE WHEN f.AvailabilityStatus = 'Borrowed'  THEN 1 ELSE 0 END) AS BorrowedCopies,
                    COUNT(DISTINCT ls.StaffID) AS StaffCount,
                    COUNT(DISTINCT al.LoanID)  AS TotalActiveLoans
                FROM branch br
                LEFT JOIN format f ON br.BranchID = f.BranchID
                LEFT JOIN librarian ls ON br.BranchID = ls.BranchID
                LEFT JOIN loan al ON f.FormatID = al.FormatID
                    AND al.LoanStatus IN ('Active', 'Overdue')
                GROUP BY br.BranchID, br.PhysicalAddress, br.ContactNumber
                ORDER BY br.BranchID
                """;

        report3Table.setItems(FXCollections.observableArrayList(AdminSqlService.fetchCustomRows(sql)));
    }

    private void map(TableColumn<Map<String, Object>, String> col, String key) {
        if (col != null) {
            col.setCellValueFactory(data -> {
                Object value = data.getValue().get(key);
                return new SimpleStringProperty(value == null ? "" : value.toString());
            });
        }
    }
}
