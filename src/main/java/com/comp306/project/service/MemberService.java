package com.comp306.project.service;

import com.comp306.project.db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MemberService {

    public boolean memberExists(int memberId) {
        String sql = """
                SELECT COUNT(*) AS count
                FROM member
                WHERE MemberID = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count") > 0;
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Could not check member existence: " + e.getMessage());
        }

        return false;
    }

    public String getPasswordHash(int memberId) {
        String sql = """
                SELECT p.PasswordHash
                FROM member m
                JOIN person p ON m.IDNumber = p.IDNumber
                WHERE m.MemberID = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("PasswordHash");
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Could not get member password hash: " + e.getMessage());
        }

        return null;
    }

    public int getMemberIdByIdNumber(String idNumber) {
        String sql = """
                SELECT MemberID
                FROM member
                WHERE IDNumber = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, idNumber);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("MemberID");
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Could not get MemberID: " + e.getMessage());
        }

        return -1;
    }

    public boolean memberHasActiveLoans(int memberId) {
        String sql = """
                SELECT COUNT(*) AS count
                FROM loan
                WHERE MemberID = ?
                  AND LoanStatus IN ('Active', 'Overdue')
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count") > 0;
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Could not check active loans: " + e.getMessage());
        }

        return false;
    }

    public int countActiveLoans(int memberId) {
        String sql = """
                SELECT COUNT(*) AS count
                FROM loan
                WHERE MemberID = ?
                  AND LoanStatus IN ('Active', 'Overdue')
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count");
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Could not count active loans: " + e.getMessage());
        }

        return 0;
    }
}