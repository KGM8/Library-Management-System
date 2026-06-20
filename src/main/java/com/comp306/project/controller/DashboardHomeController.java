package com.comp306.project.controller;

import com.comp306.project.db.DatabaseConnection;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardHomeController {

    @FXML private Label totalMembersLabel;
    @FXML private Label totalStaffLabel;
    @FXML private Label totalBooksLabel;
    @FXML private Label activeLoansLabel;
    @FXML private Label availableCopiesLabel;
    @FXML private Label unpaidFinesLabel;
    @FXML private Label totalDonationsLabel;
    @FXML private Label totalPaymentsLabel;
    @FXML private Label outstandingFineAmountLabel;
    @FXML private Label recentLoanLabel;
    @FXML private Label recentReturnLabel;
    @FXML private Label recentDonationLabel;

    @FXML
    public void initialize() {
        loadStats();
        loadRecentActivity();
    }

    private void loadStats() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            totalMembersLabel.setText(queryCount(conn, "SELECT COUNT(*) FROM member"));
            totalStaffLabel.setText(queryCount(conn, "SELECT COUNT(*) FROM staff"));
            totalBooksLabel.setText(queryCount(conn, "SELECT COUNT(*) FROM book"));
            activeLoansLabel.setText(queryCount(conn,
                    "SELECT COUNT(*) FROM loan WHERE LoanStatus IN ('Active','Overdue')"));
            availableCopiesLabel.setText(queryCount(conn,
                    "SELECT COUNT(*) FROM format WHERE AvailabilityStatus = 'Available'"));
            unpaidFinesLabel.setText(queryCount(conn,
                    "SELECT COUNT(*) FROM fine WHERE PaymentStatus = 'Unpaid'"));
            totalDonationsLabel.setText(queryCount(conn, "SELECT COUNT(*) FROM donation"));
            totalPaymentsLabel.setText("R " + queryDecimal(conn,
                    "SELECT COALESCE(SUM(Amount),0) FROM payment"));
            outstandingFineAmountLabel.setText("R " + queryDecimal(conn,
                    "SELECT COALESCE(SUM(Amount),0) FROM fine WHERE PaymentStatus = 'Unpaid'"));
        } catch (SQLException e) {
            // leave labels at their default values
        }
    }

    private void loadRecentActivity() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String loanSql = """
                    SELECT p.FullName, b.BookTitle, l.IssueDate
                    FROM loan l
                    JOIN member m ON l.MemberID = m.MemberID
                    JOIN person p ON m.IDNumber = p.IDNumber
                    JOIN format f ON l.FormatID = f.FormatID
                    JOIN book b ON f.ISBN = b.ISBN
                    ORDER BY l.LoanID DESC LIMIT 1
                    """;
            try (PreparedStatement stmt = conn.prepareStatement(loanSql);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    recentLoanLabel.setText(rs.getString("FullName")
                            + " borrowed \"" + rs.getString("BookTitle")
                            + "\" on " + rs.getDate("IssueDate"));
                } else {
                    recentLoanLabel.setText("No loan records found.");
                }
            }

            String returnSql = """
                    SELECT p.FullName, b.BookTitle, rr.ReturnDate
                    FROM returnrecord rr
                    JOIN loan l ON rr.LoanID = l.LoanID
                    JOIN member m ON l.MemberID = m.MemberID
                    JOIN person p ON m.IDNumber = p.IDNumber
                    JOIN format f ON l.FormatID = f.FormatID
                    JOIN book b ON f.ISBN = b.ISBN
                    ORDER BY rr.ReturnID DESC LIMIT 1
                    """;
            try (PreparedStatement stmt = conn.prepareStatement(returnSql);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    recentReturnLabel.setText(rs.getString("FullName")
                            + " returned \"" + rs.getString("BookTitle")
                            + "\" on " + rs.getDate("ReturnDate"));
                } else {
                    recentReturnLabel.setText("No return records found.");
                }
            }

            String donationSql = """
                    SELECT p.FullName, d.DonationType, d.DonationDate
                    FROM donation d
                    JOIN donor don ON d.DonorID = don.DonorID
                    JOIN person p ON don.IDNumber = p.IDNumber
                    ORDER BY d.DonationID DESC LIMIT 1
                    """;
            try (PreparedStatement stmt = conn.prepareStatement(donationSql);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    recentDonationLabel.setText(rs.getString("FullName")
                            + " made a " + rs.getString("DonationType")
                            + " donation on " + rs.getDate("DonationDate"));
                } else {
                    recentDonationLabel.setText("No donation records found.");
                }
            }

        } catch (SQLException e) {
            recentLoanLabel.setText("Could not load recent activity.");
        }
    }

    private String queryCount(Connection conn, String sql) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? String.valueOf(rs.getLong(1)) : "0";
        }
    }

    private String queryDecimal(Connection conn, String sql) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? String.format("%.2f", rs.getDouble(1)) : "0.00";
        }
    }
}
