package com.comp306.project.service;

import com.comp306.project.db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public final class DonationService {

    private DonationService() {
    }

    public static int resolveDonorIdFromMemberId(int memberId) {
        String findDonorSql = """
                SELECT d.DonorID
                FROM donor d
                JOIN member m ON d.IDNumber = m.IDNumber
                WHERE m.MemberID = ?
                """;

        String findMemberSql = """
                SELECT IDNumber
                FROM member
                WHERE MemberID = ?
                """;

        String insertDonorSql = """
                INSERT INTO donor (IDNumber)
                VALUES (?)
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement stmt = conn.prepareStatement(findDonorSql)) {
                stmt.setInt(1, memberId);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("DonorID");
                    }
                }
            }

            String idNumber;

            try (PreparedStatement stmt = conn.prepareStatement(findMemberSql)) {
                stmt.setInt(1, memberId);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new RuntimeException("MemberID not found.");
                    }

                    idNumber = rs.getString("IDNumber");
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement(insertDonorSql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, idNumber);
                stmt.executeUpdate();

                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Could not resolve DonorID: " + e.getMessage());
        }

        throw new RuntimeException("Could not create donor.");
    }

    public static void recordBookDonationFromMember(int memberId,
                                                    String donationDate,
                                                    String description,
                                                    String isbn,
                                                    int branchId) {
        int donorId = resolveDonorIdFromMemberId(memberId);
        recordBookDonation(donorId, donationDate, description, isbn, branchId);
    }

    public static void recordMonetaryDonationFromMember(int memberId,
                                                        String donationDate,
                                                        String description,
                                                        double amount,
                                                        String purpose) {
        int donorId = resolveDonorIdFromMemberId(memberId);
        recordMonetaryDonation(donorId, donationDate, description, amount, purpose);
    }

    public static void recordBookDonation(int donorId,
                                          String donationDate,
                                          String description,
                                          String isbn,
                                          int branchId) {
        require(donationDate, "DonationDate");
        require(isbn, "ISBN");

        String donationSql = """
                INSERT INTO donation (DonorID, DonationDate, DonationType, Description)
                VALUES (?, ?, 'Book', ?)
                """;

        String bookDonationSql = """
                INSERT INTO bookdonation (DonationID, ISBN, BranchID)
                VALUES (?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            int donationId;

            try (PreparedStatement stmt = conn.prepareStatement(donationSql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, donorId);
                stmt.setString(2, donationDate.trim());
                stmt.setString(3, clean(description));
                stmt.executeUpdate();

                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new RuntimeException("DonationID was not generated.");
                    }

                    donationId = keys.getInt(1);
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement(bookDonationSql)) {
                stmt.setInt(1, donationId);
                stmt.setString(2, isbn.trim());
                stmt.setInt(3, branchId);
                stmt.executeUpdate();
            }

            conn.commit();

        } catch (Exception e) {
            throw new RuntimeException("Book donation failed: " + e.getMessage());
        }
    }

    public static void recordMonetaryDonation(int donorId,
                                              String donationDate,
                                              String description,
                                              double amount,
                                              String purpose) {
        require(donationDate, "DonationDate");

        if (amount <= 0) {
            throw new RuntimeException("Amount must be greater than zero.");
        }

        String donationSql = """
                INSERT INTO donation (DonorID, DonationDate, DonationType, Description)
                VALUES (?, ?, 'Monetary', ?)
                """;

        String monetarySql = """
                INSERT INTO monetarydonation (DonationID, Amount, Purpose)
                VALUES (?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            int donationId;

            try (PreparedStatement stmt = conn.prepareStatement(donationSql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, donorId);
                stmt.setString(2, donationDate.trim());
                stmt.setString(3, clean(description));
                stmt.executeUpdate();

                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new RuntimeException("DonationID was not generated.");
                    }

                    donationId = keys.getInt(1);
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement(monetarySql)) {
                stmt.setInt(1, donationId);
                stmt.setDouble(2, amount);
                stmt.setString(3, clean(purpose));
                stmt.executeUpdate();
            }

            conn.commit();

        } catch (Exception e) {
            throw new RuntimeException("Monetary donation failed: " + e.getMessage());
        }
    }

    public static void updateDonation(int donationId,
                                      String donationDate,
                                      String donationType,
                                      String description,
                                      String isbn,
                                      String branchId,
                                      String amount,
                                      String purpose) {
        require(donationType, "DonationType");

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            updateDonationBase(conn, donationId, donationDate, donationType, description);

            if ("Book".equalsIgnoreCase(donationType)) {
                require(isbn, "ISBN");
                require(branchId, "BranchID");

                deleteMonetaryDonation(conn, donationId);
                upsertBookDonation(conn, donationId, isbn, Integer.parseInt(branchId.trim()));

            } else if ("Monetary".equalsIgnoreCase(donationType)) {
                require(amount, "Amount");

                deleteBookDonation(conn, donationId);
                upsertMonetaryDonation(conn, donationId, Double.parseDouble(amount.trim()), purpose);

            } else {
                throw new RuntimeException("DonationType must be Book or Monetary.");
            }

            conn.commit();

        } catch (Exception e) {
            throw new RuntimeException("Could not update donation: " + e.getMessage());
        }
    }

    public static void deleteDonation(int donationId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            deleteBookDonation(conn, donationId);
            deleteMonetaryDonation(conn, donationId);

            try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM donation WHERE DonationID = ?")) {
                stmt.setInt(1, donationId);

                int rows = stmt.executeUpdate();

                if (rows == 0) {
                    throw new RuntimeException("DonationID not found.");
                }
            }

            conn.commit();

        } catch (Exception e) {
            throw new RuntimeException("Could not delete donation: " + e.getMessage());
        }
    }

    private static void updateDonationBase(Connection conn,
                                           int donationId,
                                           String donationDate,
                                           String donationType,
                                           String description) throws Exception {
        String sql = """
                UPDATE donation
                SET
                    DonationDate = COALESCE(NULLIF(?, ''), DonationDate),
                    DonationType = ?,
                    Description = COALESCE(NULLIF(?, ''), Description)
                WHERE DonationID = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, clean(donationDate));
            stmt.setString(2, donationType.trim());
            stmt.setString(3, clean(description));
            stmt.setInt(4, donationId);

            int rows = stmt.executeUpdate();

            if (rows == 0) {
                throw new RuntimeException("DonationID not found.");
            }
        }
    }

    private static void upsertBookDonation(Connection conn,
                                           int donationId,
                                           String isbn,
                                           int branchId) throws Exception {
        String sql = """
                INSERT INTO bookdonation (DonationID, ISBN, BranchID)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    ISBN = VALUES(ISBN),
                    BranchID = VALUES(BranchID)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, donationId);
            stmt.setString(2, isbn.trim());
            stmt.setInt(3, branchId);
            stmt.executeUpdate();
        }
    }

    private static void upsertMonetaryDonation(Connection conn,
                                               int donationId,
                                               double amount,
                                               String purpose) throws Exception {
        String sql = """
                INSERT INTO monetarydonation (DonationID, Amount, Purpose)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    Amount = VALUES(Amount),
                    Purpose = VALUES(Purpose)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, donationId);
            stmt.setDouble(2, amount);
            stmt.setString(3, clean(purpose));
            stmt.executeUpdate();
        }
    }

    private static void deleteBookDonation(Connection conn, int donationId) throws Exception {
        try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM bookdonation WHERE DonationID = ?")) {
            stmt.setInt(1, donationId);
            stmt.executeUpdate();
        }
    }

    private static void deleteMonetaryDonation(Connection conn, int donationId) throws Exception {
        try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM monetarydonation WHERE DonationID = ?")) {
            stmt.setInt(1, donationId);
            stmt.executeUpdate();
        }
    }

    private static String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static void require(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new RuntimeException(fieldName + " is required.");
        }
    }
}