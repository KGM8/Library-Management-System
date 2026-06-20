package com.comp306.project.service;

import com.comp306.project.db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class UserPortalService {

    private UserPortalService() {
    }

    public static List<Map<String, Object>> getAvailableBooks() {
        String sql = """
                SELECT
                    f.FormatID,
                    f.ISBN,
                    b.BookTitle,
                    b.Publisher,
                    b.YearPublished,
                    COALESCE(c.CategoryName, CAST(b.CategoryID AS CHAR)) AS Category,
                    f.BranchID,
                    CASE
                        WHEN dc.FormatID IS NULL THEN 'Physical'
                        ELSE 'Digital'
                    END AS CopyType,
                    COALESCE(dc.FileType, '-') AS FileType,
                    COALESCE(dc.MaxConcurrentUsers, 1) AS MaxConcurrentUsers,
                    COALESCE(activeLoans.ActiveLoans, 0) AS ActiveLoans,
                    CASE
                        WHEN dc.FormatID IS NULL THEN 1
                        ELSE GREATEST(dc.MaxConcurrentUsers - COALESCE(activeLoans.ActiveLoans, 0), 0)
                    END AS AvailableSlots,
                    f.AvailabilityStatus
                FROM format f
                JOIN book b ON f.ISBN = b.ISBN
                LEFT JOIN category c ON b.CategoryID = c.CategoryID
                LEFT JOIN digitalcopy dc ON f.FormatID = dc.FormatID
                LEFT JOIN (
                    SELECT FormatID, COUNT(*) AS ActiveLoans
                    FROM loan
                    WHERE LoanStatus IN ('Active', 'Overdue')
                    GROUP BY FormatID
                ) activeLoans ON activeLoans.FormatID = f.FormatID
                WHERE
                    (dc.FormatID IS NULL AND f.AvailabilityStatus = 'Available')
                    OR
                    (
                        dc.FormatID IS NOT NULL
                        AND f.AvailabilityStatus NOT IN ('Lost', 'Reserved')
                        AND COALESCE(activeLoans.ActiveLoans, 0) < dc.MaxConcurrentUsers
                    )
                ORDER BY CopyType, b.BookTitle, f.FormatID
                """;

        return fetchRows(sql, stmt -> {
        });
    }

    public static List<Map<String, Object>> getBorrowedBooks(int memberId) {
        String sql = """
                SELECT
                    l.LoanID,
                    f.FormatID,
                    b.BookTitle,
                    CASE
                        WHEN dc.FormatID IS NULL THEN 'Physical'
                        ELSE 'Digital'
                    END AS CopyType,
                    COALESCE(dc.FileType, '-') AS FileType,
                    l.IssueDate,
                    l.DueDate,
                    l.LoanStatus
                FROM loan l
                JOIN format f ON l.FormatID = f.FormatID
                JOIN book b ON f.ISBN = b.ISBN
                LEFT JOIN digitalcopy dc ON f.FormatID = dc.FormatID
                WHERE l.MemberID = ?
                  AND l.LoanStatus IN ('Active', 'Overdue')
                ORDER BY l.DueDate, l.LoanID
                """;

        return fetchRows(sql, stmt -> stmt.setInt(1, memberId));
    }

    public static List<Map<String, Object>> getLoanHistory(int memberId) {
        String sql = """
                SELECT
                    l.LoanID,
                    b.BookTitle,
                    CASE
                        WHEN dc.FormatID IS NULL THEN 'Physical'
                        ELSE 'Digital'
                    END AS CopyType,
                    l.IssueDate,
                    l.DueDate,
                    l.LoanStatus,
                    rr.ReturnDate,
                    rr.ItemCondition
                FROM loan l
                JOIN format f ON l.FormatID = f.FormatID
                JOIN book b ON f.ISBN = b.ISBN
                LEFT JOIN digitalcopy dc ON f.FormatID = dc.FormatID
                LEFT JOIN returnrecord rr ON l.LoanID = rr.LoanID
                WHERE l.MemberID = ?
                ORDER BY l.IssueDate DESC, l.LoanID DESC
                """;

        return fetchRows(sql, stmt -> stmt.setInt(1, memberId));
    }

    public static List<Map<String, Object>> getFines(int memberId) {
        String sql = """
                SELECT
                    fine.FineID,
                    fine.IssueDate,
                    fine.FineType,
                    book.BookTitle,
                    fine.Amount,
                    fine.PaymentStatus,
                    loan.LoanID,
                    rr.ReturnDate
                FROM fine
                JOIN returnrecord rr ON fine.ReturnID = rr.ReturnID
                JOIN loan ON rr.LoanID = loan.LoanID
                JOIN format fmt ON loan.FormatID = fmt.FormatID
                JOIN book ON fmt.ISBN = book.ISBN
                WHERE loan.MemberID = ?
                ORDER BY fine.IssueDate DESC, fine.FineID DESC
                """;

        return fetchRows(sql, stmt -> stmt.setInt(1, memberId));
    }

    public static List<Map<String, Object>> getPayments(int memberId) {
        String sql = """
                SELECT
                    p.PaymentID,
                    p.PaymentDate,
                    p.Amount,
                    p.PaymentMethod,
                    s.SettlementType,
                    s.FineID
                FROM payment p
                LEFT JOIN settlement s ON p.PaymentID = s.PaymentID
                WHERE p.MemberID = ?
                ORDER BY p.PaymentDate DESC, p.PaymentID DESC
                """;

        return fetchRows(sql, stmt -> stmt.setInt(1, memberId));
    }

    public static void recordPayment(int memberId, double amount, String paymentMethod) {
        if (amount <= 0) {
            throw new RuntimeException("Amount must be greater than zero.");
        }

        if (isBlank(paymentMethod)) {
            throw new RuntimeException("Payment method is required.");
        }

        String normalizedMethod = paymentMethod.trim();

        if (!"Cash".equalsIgnoreCase(normalizedMethod)
                && !"Card".equalsIgnoreCase(normalizedMethod)
                && !"EFT".equalsIgnoreCase(normalizedMethod)) {
            throw new RuntimeException("Payment method must be Cash, Card, or EFT.");
        }

        String finalMethod;
        if ("Card".equalsIgnoreCase(normalizedMethod)) {
            finalMethod = "Card";
        } else if ("EFT".equalsIgnoreCase(normalizedMethod)) {
            finalMethod = "EFT";
        } else {
            finalMethod = "Cash";
        }

        String insertPaymentSql = """
                INSERT INTO payment (PaymentDate, Amount, PaymentMethod, MemberID)
                VALUES (CURDATE(), ?, ?, ?)
                """;

        String unpaidFinesSql = """
                SELECT f.FineID, f.Amount
                FROM fine f
                JOIN returnrecord rr ON f.ReturnID = rr.ReturnID
                JOIN loan l ON rr.LoanID = l.LoanID
                WHERE l.MemberID = ? AND f.PaymentStatus = 'Unpaid'
                ORDER BY f.IssueDate ASC, f.FineID ASC
                """;

        String markFinePaidSql = "UPDATE fine SET PaymentStatus = 'Paid' WHERE FineID = ?";

        String insertSettlementSql = """
                INSERT INTO settlement (PaymentID, FineID, SettlementType)
                VALUES (?, ?, 'Fine')
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            int paymentId;
            try (PreparedStatement stmt = conn.prepareStatement(insertPaymentSql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setDouble(1, amount);
                stmt.setString(2, finalMethod);
                stmt.setInt(3, memberId);
                stmt.executeUpdate();

                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new RuntimeException("PaymentID was not generated.");
                    }
                    paymentId = keys.getInt(1);
                }
            }

            // Settle unpaid fines oldest-first until the payment amount is exhausted
            double remaining = amount;
            try (PreparedStatement stmt = conn.prepareStatement(unpaidFinesSql)) {
                stmt.setInt(1, memberId);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next() && remaining > 0) {
                        int fineId = rs.getInt("FineID");
                        double fineAmount = rs.getDouble("Amount");

                        if (remaining >= fineAmount) {
                            try (PreparedStatement upd = conn.prepareStatement(markFinePaidSql)) {
                                upd.setInt(1, fineId);
                                upd.executeUpdate();
                            }
                            try (PreparedStatement ins = conn.prepareStatement(insertSettlementSql)) {
                                ins.setInt(1, paymentId);
                                ins.setInt(2, fineId);
                                ins.executeUpdate();
                            }
                            remaining -= fineAmount;
                        }
                    }
                }
            }

            conn.commit();

        } catch (SQLException e) {
            throw new RuntimeException("Could not record payment: " + e.getMessage());
        }
    }

    public static Map<String, Object> getProfile(int memberId) {
        String sql = """
                SELECT
                    m.MemberID,
                    m.AccountStatus,
                    p.IDNumber,
                    p.FullName,
                    p.EmailAddress,
                    p.PhoneNumber,
                    p.DateOfBirth,
                    p.HomeAddress,
                    ms.MembershipTier,
                    ms.CurrentStatus AS MembershipStatus,
                    ms.ExpiryDate
                FROM member m
                JOIN person p ON m.IDNumber = p.IDNumber
                LEFT JOIN membership ms ON m.MemberID = ms.MemberID
                WHERE m.MemberID = ?
                ORDER BY ms.ExpiryDate DESC
                LIMIT 1
                """;

        List<Map<String, Object>> rows = fetchRows(sql, stmt -> stmt.setInt(1, memberId));
        return rows.isEmpty() ? Map.of() : rows.get(0);
    }

    public static void updateProfile(int memberId,
                                     String fullName,
                                     String emailAddress,
                                     String phoneNumber,
                                     String dateOfBirth,
                                     String homeAddress) {
        if (isBlank(fullName) || isBlank(emailAddress) || isBlank(phoneNumber)
                || isBlank(dateOfBirth) || isBlank(homeAddress)) {
            throw new RuntimeException("All profile fields are required.");
        }

        String sql = """
                UPDATE person p
                JOIN member m ON p.IDNumber = m.IDNumber
                SET
                    p.FullName = ?,
                    p.EmailAddress = ?,
                    p.PhoneNumber = ?,
                    p.DateOfBirth = ?,
                    p.HomeAddress = ?
                WHERE m.MemberID = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, fullName.trim());
            stmt.setString(2, emailAddress.trim());
            stmt.setString(3, phoneNumber.trim());
            stmt.setString(4, dateOfBirth.trim());
            stmt.setString(5, homeAddress.trim());
            stmt.setInt(6, memberId);

            int rows = stmt.executeUpdate();
            if (rows == 0) {
                throw new RuntimeException("Member profile was not found.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Could not update profile: " + e.getMessage());
        }
    }

    public static void updatePassword(int memberId, String password) {
        if (isBlank(password)) {
            throw new RuntimeException("New password is required.");
        }

        String sql = """
                UPDATE person p
                JOIN member m ON p.IDNumber = m.IDNumber
                SET p.PasswordHash = ?
                WHERE m.MemberID = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, AuthenticationService.hashPassword(password));
            stmt.setInt(2, memberId);

            int rows = stmt.executeUpdate();
            if (rows == 0) {
                throw new RuntimeException("Member profile was not found.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Could not update password: " + e.getMessage());
        }
    }
    public static Map<String, Object> getPaymentBalance(int memberId) {
        String totalOwedSql = """
            SELECT COALESCE(SUM(f.Amount), 0) AS TotalOwed
            FROM fine f
            JOIN returnrecord rr ON f.ReturnID = rr.ReturnID
            JOIN loan l ON rr.LoanID = l.LoanID
            WHERE l.MemberID = ?
            """;

        String totalPaidSql = """
            SELECT COALESCE(SUM(p.Amount), 0) AS TotalPaid
            FROM payment p
            WHERE p.MemberID = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection()) {
            double totalOwed = 0;
            double totalPaid = 0;

            try (PreparedStatement stmt = conn.prepareStatement(totalOwedSql)) {
                stmt.setInt(1, memberId);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        totalOwed = rs.getDouble("TotalOwed");
                    }
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement(totalPaidSql)) {
                stmt.setInt(1, memberId);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        totalPaid = rs.getDouble("TotalPaid");
                    }
                }
            }

            double balance = Math.max(0, totalOwed - totalPaid);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("TotalOwed", totalOwed);
            result.put("TotalPaid", totalPaid);
            result.put("Balance", balance);

            return result;

        } catch (SQLException e) {
            throw new RuntimeException("Could not load payment balance: " + e.getMessage());
        }
    }

    private static List<Map<String, Object>> fetchRows(String sql, SqlParameterizer parameterizer) {
        List<Map<String, Object>> rows = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            parameterizer.apply(stmt);

            try (ResultSet rs = stmt.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int columnCount = meta.getColumnCount();

                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();

                    for (int i = 1; i <= columnCount; i++) {
                        row.put(meta.getColumnLabel(i), rs.getObject(i));
                    }

                    rows.add(row);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Could not load user portal data: " + e.getMessage());
        }

        return rows;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    @FunctionalInterface
    private interface SqlParameterizer {
        void apply(PreparedStatement stmt) throws SQLException;
    }
}
