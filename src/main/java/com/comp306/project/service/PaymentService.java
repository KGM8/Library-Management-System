package com.comp306.project.service;

import com.comp306.project.db.DatabaseConnection;

import java.sql.CallableStatement;
import java.sql.Connection;

public final class PaymentService {

    private PaymentService() {
    }

    public static void payFine(int memberId, int fineId, double amount) {
        String sql = "{CALL PayFine(?, ?, ?)}";

        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.setInt(1, memberId);
            stmt.setInt(2, fineId);
            stmt.setDouble(3, amount);

            stmt.execute();

        } catch (Exception e) {
            throw new RuntimeException("Payment failed: " + e.getMessage());
        }
    }
}