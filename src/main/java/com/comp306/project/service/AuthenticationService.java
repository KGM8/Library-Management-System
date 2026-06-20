package com.comp306.project.service;

import com.comp306.project.db.DatabaseConnection;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public final class AuthenticationService {

    private AuthenticationService() {}

    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest((password == null ? "" : password).getBytes(StandardCharsets.UTF_8));

            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }

            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Password hashing failed", e);
        }
    }

    public static boolean authenticateAdmin(String staffId, String password) {
        String sql = """
                SELECT p.PasswordHash
                FROM staff s
                JOIN person p ON s.IDNumber = p.IDNumber
                WHERE s.StaffID = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, Integer.parseInt(staffId));

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return hashPassword(password).equals(rs.getString("PasswordHash"));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public static boolean authenticateMember(String memberId, String password) {
        String sql = """
                SELECT p.PasswordHash
                FROM member m
                JOIN person p ON m.IDNumber = p.IDNumber
                WHERE m.MemberID = ?
                AND m.AccountStatus = 'Active'
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, Integer.parseInt(memberId));

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return hashPassword(password).equals(rs.getString("PasswordHash"));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}
