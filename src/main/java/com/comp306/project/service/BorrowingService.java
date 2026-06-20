package com.comp306.project.service;

import com.comp306.project.db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class BorrowingService {

    private BorrowingService() {
    }

    public static void borrowBook(int memberId, int formatId) {
        String checkFormatSql = """
                SELECT AvailabilityStatus
                FROM format
                WHERE FormatID = ?
                """;

        String insertLoanSql = """
                INSERT INTO loan (IssueDate, DueDate, LoanStatus, FormatID, MemberID)
                VALUES (CURDATE(), DATE_ADD(CURDATE(), INTERVAL 14 DAY), 'Active', ?, ?)
                """;

        String updateFormatSql = """
                UPDATE format
                SET AvailabilityStatus = 'Borrowed'
                WHERE FormatID = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(checkFormatSql)) {
                stmt.setInt(1, formatId);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new RuntimeException("FormatID does not exist.");
                    }

                    if (!"Available".equalsIgnoreCase(rs.getString("AvailabilityStatus"))) {
                        throw new RuntimeException("This copy is not available.");
                    }
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement(insertLoanSql)) {
                stmt.setInt(1, formatId);
                stmt.setInt(2, memberId);
                stmt.executeUpdate();
            }

            try (PreparedStatement stmt = conn.prepareStatement(updateFormatSql)) {
                stmt.setInt(1, formatId);
                stmt.executeUpdate();
            }

            conn.commit();

        } catch (Exception e) {
            throw new RuntimeException("Borrow failed: " + e.getMessage());
        }
    }

    public static void borrowDigitalBook(int memberId, int formatId) {
        String checkDigitalSql = """
                SELECT
                    f.AvailabilityStatus,
                    dc.MaxConcurrentUsers,
                    COALESCE(activeLoans.ActiveLoans, 0) AS ActiveLoans,
                    COALESCE(memberLoans.MemberLoans, 0) AS MemberLoans
                FROM format f
                JOIN digitalcopy dc ON f.FormatID = dc.FormatID
                LEFT JOIN (
                    SELECT FormatID, COUNT(*) AS ActiveLoans
                    FROM loan
                    WHERE LoanStatus IN ('Active', 'Overdue')
                    GROUP BY FormatID
                ) activeLoans ON activeLoans.FormatID = f.FormatID
                LEFT JOIN (
                    SELECT FormatID, COUNT(*) AS MemberLoans
                    FROM loan
                    WHERE MemberID = ?
                      AND LoanStatus IN ('Active', 'Overdue')
                    GROUP BY FormatID
                ) memberLoans ON memberLoans.FormatID = f.FormatID
                WHERE f.FormatID = ?
                FOR UPDATE
                """;

        String insertLoanSql = """
                INSERT INTO loan (IssueDate, DueDate, LoanStatus, FormatID, MemberID)
                VALUES (CURDATE(), DATE_ADD(CURDATE(), INTERVAL 14 DAY), 'Active', ?, ?)
                """;

        String updateFormatSql = """
                UPDATE format
                SET AvailabilityStatus = ?
                WHERE FormatID = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                int maxConcurrentUsers;
                int activeLoans;

                try (PreparedStatement stmt = conn.prepareStatement(checkDigitalSql)) {
                    stmt.setInt(1, memberId);
                    stmt.setInt(2, formatId);

                    try (ResultSet rs = stmt.executeQuery()) {
                        if (!rs.next()) {
                            throw new RuntimeException("Select a digital book to borrow online.");
                        }

                        String status = rs.getString("AvailabilityStatus");
                        if ("Lost".equalsIgnoreCase(status) || "Reserved".equalsIgnoreCase(status)) {
                            throw new RuntimeException("This digital book is not available.");
                        }

                        if (rs.getInt("MemberLoans") > 0) {
                            throw new RuntimeException("You already have this digital book on loan.");
                        }

                        maxConcurrentUsers = rs.getInt("MaxConcurrentUsers");
                        activeLoans = rs.getInt("ActiveLoans");

                        if (activeLoans >= maxConcurrentUsers) {
                            throw new RuntimeException("All online copies are currently in use.");
                        }
                    }
                }

                try (PreparedStatement stmt = conn.prepareStatement(insertLoanSql)) {
                    stmt.setInt(1, formatId);
                    stmt.setInt(2, memberId);
                    stmt.executeUpdate();
                }

                try (PreparedStatement stmt = conn.prepareStatement(updateFormatSql)) {
                    stmt.setString(1, activeLoans + 1 >= maxConcurrentUsers ? "Borrowed" : "Available");
                    stmt.setInt(2, formatId);
                    stmt.executeUpdate();
                }

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }

        } catch (Exception e) {
            throw new RuntimeException("Digital borrow failed: " + e.getMessage());
        }
    }

    public static void returnBook(int loanId, String returnDate, String itemCondition) {
        String checkLoanSql = """
                SELECT
                    l.LoanID,
                    l.LoanStatus,
                    l.FormatID,
                    rr.ReturnID
                FROM loan l
                LEFT JOIN returnrecord rr ON l.LoanID = rr.LoanID
                WHERE l.LoanID = ?
                """;

        String insertReturnSql = """
                INSERT INTO returnrecord (ReturnDate, ItemCondition, StaffID, LoanID)
                VALUES (?, ?, ?, ?)
                """;

        String updateLoanSql = """
                UPDATE loan
                SET LoanStatus = 'Returned'
                WHERE LoanID = ?
                """;

        String updateFormatSql = """
                UPDATE format
                SET AvailabilityStatus =
                    CASE
                        WHEN ? = 'Lost' THEN 'Lost'
                        ELSE 'Available'
                    END
                WHERE FormatID = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                int formatId;

                try (PreparedStatement stmt = conn.prepareStatement(checkLoanSql)) {
                    stmt.setInt(1, loanId);

                    try (ResultSet rs = stmt.executeQuery()) {
                        if (!rs.next()) {
                            throw new RuntimeException("LoanID not found.");
                        }

                        if (rs.getObject("ReturnID") != null) {
                            throw new RuntimeException("This loan already has a return record. It cannot be returned again.");
                        }

                        String loanStatus = rs.getString("LoanStatus");
                        if (!"Active".equalsIgnoreCase(loanStatus) && !"Overdue".equalsIgnoreCase(loanStatus)) {
                            throw new RuntimeException("Only active or overdue loans can be returned.");
                        }

                        formatId = rs.getInt("FormatID");
                    }
                }

                int librarianId = getAnyLibrarianId(conn);

                try (PreparedStatement stmt = conn.prepareStatement(insertReturnSql)) {
                    stmt.setString(1, returnDate);
                    stmt.setString(2, itemCondition);
                    stmt.setInt(3, librarianId);
                    stmt.setInt(4, loanId);
                    stmt.executeUpdate();
                }

                try (PreparedStatement stmt = conn.prepareStatement(updateLoanSql)) {
                    stmt.setInt(1, loanId);
                    stmt.executeUpdate();
                }

                try (PreparedStatement stmt = conn.prepareStatement(updateFormatSql)) {
                    stmt.setString(1, itemCondition);
                    stmt.setInt(2, formatId);
                    stmt.executeUpdate();
                }

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }

        } catch (Exception e) {
            throw new RuntimeException("Return failed: " + e.getMessage());
        }
    }

    public static void returnDigitalBook(int memberId, int loanId) {
        String checkLoanSql = """
                SELECT
                    l.LoanID,
                    l.LoanStatus,
                    l.FormatID,
                    dc.MaxConcurrentUsers,
                    rr.ReturnID
                FROM loan l
                JOIN digitalcopy dc ON l.FormatID = dc.FormatID
                LEFT JOIN returnrecord rr ON l.LoanID = rr.LoanID
                WHERE l.LoanID = ?
                  AND l.MemberID = ?
                FOR UPDATE
                """;

        String insertReturnSql = """
                INSERT INTO returnrecord (ReturnDate, ItemCondition, StaffID, LoanID)
                VALUES (CURDATE(), 'Good', ?, ?)
                """;

        String updateLoanSql = """
                UPDATE loan
                SET LoanStatus = 'Returned'
                WHERE LoanID = ?
                """;

        String activeLoansSql = """
                SELECT COUNT(*) AS ActiveLoans
                FROM loan
                WHERE FormatID = ?
                  AND LoanStatus IN ('Active', 'Overdue')
                """;

        String updateFormatSql = """
                UPDATE format
                SET AvailabilityStatus = ?
                WHERE FormatID = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                int formatId;
                int maxConcurrentUsers;

                try (PreparedStatement stmt = conn.prepareStatement(checkLoanSql)) {
                    stmt.setInt(1, loanId);
                    stmt.setInt(2, memberId);

                    try (ResultSet rs = stmt.executeQuery()) {
                        if (!rs.next()) {
                            throw new RuntimeException("Select one of your digital loans to return online.");
                        }

                        if (rs.getObject("ReturnID") != null) {
                            throw new RuntimeException("This loan has already been returned.");
                        }

                        String status = rs.getString("LoanStatus");
                        if (!"Active".equalsIgnoreCase(status) && !"Overdue".equalsIgnoreCase(status)) {
                            throw new RuntimeException("Only active digital loans can be returned online.");
                        }

                        formatId = rs.getInt("FormatID");
                        maxConcurrentUsers = rs.getInt("MaxConcurrentUsers");
                    }
                }

                int librarianId = getAnyLibrarianId(conn);

                try (PreparedStatement stmt = conn.prepareStatement(insertReturnSql)) {
                    stmt.setInt(1, librarianId);
                    stmt.setInt(2, loanId);
                    stmt.executeUpdate();
                }

                try (PreparedStatement stmt = conn.prepareStatement(updateLoanSql)) {
                    stmt.setInt(1, loanId);
                    stmt.executeUpdate();
                }

                int activeLoans;
                try (PreparedStatement stmt = conn.prepareStatement(activeLoansSql)) {
                    stmt.setInt(1, formatId);

                    try (ResultSet rs = stmt.executeQuery()) {
                        rs.next();
                        activeLoans = rs.getInt("ActiveLoans");
                    }
                }

                try (PreparedStatement stmt = conn.prepareStatement(updateFormatSql)) {
                    stmt.setString(1, activeLoans >= maxConcurrentUsers ? "Borrowed" : "Available");
                    stmt.setInt(2, formatId);
                    stmt.executeUpdate();
                }

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }

        } catch (Exception e) {
            throw new RuntimeException("Digital return failed: " + e.getMessage());
        }
    }

    public static void renewLoan(int loanId, String newDueDate) {
        String checkSql = """
                SELECT
                    l.LoanID,
                    l.LoanStatus,
                    rr.ReturnID
                FROM loan l
                LEFT JOIN returnrecord rr ON l.LoanID = rr.LoanID
                WHERE l.LoanID = ?
                """;

        String updateSql = """
                UPDATE loan
                SET DueDate = ?, LoanStatus = 'Active'
                WHERE LoanID = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            try (PreparedStatement stmt = conn.prepareStatement(checkSql)) {
                stmt.setInt(1, loanId);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new RuntimeException("LoanID not found.");
                    }

                    if (rs.getObject("ReturnID") != null) {
                        throw new RuntimeException("Returned loans cannot be renewed.");
                    }

                    String renewStatus = rs.getString("LoanStatus");
                    if (!"Active".equalsIgnoreCase(renewStatus) && !"Overdue".equalsIgnoreCase(renewStatus)) {
                        throw new RuntimeException("Only active or overdue loans can be renewed.");
                    }
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement(updateSql)) {
                stmt.setString(1, newDueDate);
                stmt.setInt(2, loanId);

                int rows = stmt.executeUpdate();

                if (rows == 0) {
                    throw new RuntimeException("LoanID not found.");
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Renew failed: " + e.getMessage());
        }
    }

    public static void syncReturnedLoanStatuses() {
        String sql = """
                UPDATE loan l
                JOIN returnrecord rr ON l.LoanID = rr.LoanID
                SET l.LoanStatus = 'Returned'
                WHERE l.LoanStatus IN ('Active', 'Overdue')
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Could not sync returned loan statuses: " + e.getMessage());
        }
    }

    public static void syncOverdueLoanStatuses() {
        String sql = """
                UPDATE loan
                SET LoanStatus = 'Overdue'
                WHERE LoanStatus = 'Active'
                  AND DueDate < CURDATE()
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Could not sync overdue loan statuses: " + e.getMessage());
        }
    }

    private static int getAnyLibrarianId(Connection conn) throws SQLException {
        String sql = """
                SELECT StaffID
                FROM librarian
                ORDER BY StaffID
                LIMIT 1
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("StaffID");
            }
        }

        throw new RuntimeException("No librarian exists. Add a librarian before processing returns.");
    }
}
