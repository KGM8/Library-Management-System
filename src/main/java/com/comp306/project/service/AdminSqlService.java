package com.comp306.project.service;

import com.comp306.project.db.DatabaseConnection;

import java.sql.*;
import java.util.*;

public final class AdminSqlService {

    private static final Set<String> ALLOWED_TABLES = Set.of(
            "adultmembership", "author", "book", "bookauthor", "bookdonation",
            "branch", "category", "childmembership", "damagefee", "digitalcopy",
            "donation", "donor", "fine", "format", "headlibrarian",
            "latereturnfee", "librarian", "loan", "lostfee", "member",
            "membership", "monetarydonation", "payment", "person",
            "physicalcopy", "returnrecord", "settlement", "staff"
    );

    private AdminSqlService() {
    }

    public static List<Map<String, Object>> fetchTableRows(String tableName) {
        validateTableNameOrThrow(tableName);

        List<Map<String, Object>> rows = new ArrayList<>();
        String sql = "SELECT * FROM `" + tableName + "`";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();

            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();

                for (int i = 1; i <= columnCount; i++) {
                    row.put(meta.getColumnName(i), rs.getObject(i));
                }

                rows.add(row);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return rows;
    }

    public static List<Map<String, Object>> fetchCustomRows(String sql) {
        List<Map<String, Object>> rows = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            ResultSetMetaData meta = rs.getMetaData();
            int cols = meta.getColumnCount();

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= cols; i++) {
                    row.put(meta.getColumnLabel(i), rs.getObject(i));
                }
                rows.add(row);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return rows;
    }

    public static Map<String, Object> createRecord(String tableName, Map<String, String> values) {
        Map<String, Object> validation = validateTableOperation(tableName, "CREATE", values);
        if (validation.containsKey("error")) {
            return validation;
        }

        Map<String, String> cleanedValues = removeEmptyAutoIncrementValues(tableName, values);

        if (cleanedValues.isEmpty()) {
            return Map.of("error", "No values supplied for insert.");
        }

        StringBuilder columns = new StringBuilder();
        StringBuilder placeholders = new StringBuilder();

        for (String column : cleanedValues.keySet()) {
            columns.append("`").append(column).append("`,");
            placeholders.append("?,");
        }

        columns.deleteCharAt(columns.length() - 1);
        placeholders.deleteCharAt(placeholders.length() - 1);

        String sql = "INSERT INTO `" + tableName + "` (" + columns + ") VALUES (" + placeholders + ")";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            int index = 1;

            for (String value : cleanedValues.values()) {
                stmt.setString(index++, value);
            }

            int affectedRows = stmt.executeUpdate();

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("status", "created");
            result.put("rowsAffected", affectedRows);

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    result.put("generatedKey", keys.getObject(1));
                }
            }

            return result;

        } catch (SQLException e) {
            return Map.of("error", e.getMessage());
        }
    }

    public static Map<String, Object> updateRecord(String tableName,
                                                   Map<String, String> primaryKeys,
                                                   Map<String, String> updatedValues) {
        Map<String, Object> validation = validateTableOperation(tableName, "UPDATE", updatedValues);
        if (validation.containsKey("error")) {
            return validation;
        }

        if (primaryKeys == null || primaryKeys.isEmpty()) {
            return Map.of("error", "Primary key value is required for update.");
        }

        Map<String, String> cleanedUpdates = removeBlankValues(updatedValues);

        if (cleanedUpdates.isEmpty()) {
            return Map.of("error", "No update values supplied.");
        }

        StringBuilder setClause = new StringBuilder();
        StringBuilder whereClause = new StringBuilder();

        for (String column : cleanedUpdates.keySet()) {
            setClause.append("`").append(column).append("`=?,");
        }

        for (String key : primaryKeys.keySet()) {
            whereClause.append("`").append(key).append("`=? AND ");
        }

        setClause.deleteCharAt(setClause.length() - 1);
        whereClause.delete(whereClause.length() - 5, whereClause.length());

        String sql = "UPDATE `" + tableName + "` SET " + setClause + " WHERE " + whereClause;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            int index = 1;

            for (String value : cleanedUpdates.values()) {
                stmt.setString(index++, value);
            }

            for (String value : primaryKeys.values()) {
                stmt.setString(index++, value);
            }

            int affectedRows = stmt.executeUpdate();

            return Map.of(
                    "status", "updated",
                    "rowsAffected", affectedRows
            );

        } catch (SQLException e) {
            return Map.of("error", e.getMessage());
        }
    }

    public static Map<String, Object> deleteRecord(String tableName, Map<String, String> primaryKeys) {
        Map<String, Object> validation = validateTableOperation(tableName, "DELETE", primaryKeys);
        if (validation.containsKey("error")) {
            return validation;
        }

        if (primaryKeys == null || primaryKeys.isEmpty()) {
            return Map.of("error", "Primary key value is required for delete.");
        }

        StringBuilder whereClause = new StringBuilder();

        for (String key : primaryKeys.keySet()) {
            whereClause.append("`").append(key).append("`=? AND ");
        }

        whereClause.delete(whereClause.length() - 5, whereClause.length());

        String sql = "DELETE FROM `" + tableName + "` WHERE " + whereClause;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            int index = 1;

            for (String value : primaryKeys.values()) {
                stmt.setString(index++, value);
            }

            int affectedRows = stmt.executeUpdate();

            return Map.of(
                    "status", "deleted",
                    "rowsAffected", affectedRows
            );

        } catch (SQLException e) {
            return Map.of("error", e.getMessage());
        }
    }

    public static Map<String, Object> validateTableOperation(String tableName,
                                                             String operation,
                                                             Map<String, String> values) {
        if (tableName == null || tableName.isBlank()) {
            return Map.of("error", "Table name is required.");
        }

        if (!ALLOWED_TABLES.contains(tableName.toLowerCase())) {
            return Map.of("error", "Table is not allowed: " + tableName);
        }

        if (operation == null || operation.isBlank()) {
            return Map.of("error", "Operation is required.");
        }

        if (!List.of("CREATE", "UPDATE", "DELETE").contains(operation.toUpperCase())) {
            return Map.of("error", "Unsupported operation: " + operation);
        }

        if (values == null) {
            return Map.of("error", "Values cannot be null.");
        }

        return Map.of("status", "valid");
    }

    private static void validateTableNameOrThrow(String tableName) {
        if (tableName == null || tableName.isBlank()) {
            throw new IllegalArgumentException("Table name is required.");
        }

        if (!ALLOWED_TABLES.contains(tableName.toLowerCase())) {
            throw new IllegalArgumentException("Table is not allowed: " + tableName);
        }
    }

    private static Map<String, String> removeBlankValues(Map<String, String> values) {
        Map<String, String> cleaned = new LinkedHashMap<>();

        for (Map.Entry<String, String> entry : values.entrySet()) {
            String value = entry.getValue();

            if (value != null && !value.isBlank()) {
                cleaned.put(entry.getKey(), value.trim());
            }
        }

        return cleaned;
    }

    private static Map<String, String> removeEmptyAutoIncrementValues(String tableName, Map<String, String> values) {
        Map<String, String> cleaned = removeBlankValues(values);

        Map<String, String> autoIncrementKeys = Map.ofEntries(
                Map.entry("author", "AuthorID"),
                Map.entry("branch", "BranchID"),
                Map.entry("category", "CategoryID"),
                Map.entry("donation", "DonationID"),
                Map.entry("donor", "DonorID"),
                Map.entry("fine", "FineID"),
                Map.entry("format", "FormatID"),
                Map.entry("loan", "LoanID"),
                Map.entry("member", "MemberID"),
                Map.entry("membership", "MembershipID"),
                Map.entry("payment", "PaymentID"),
                Map.entry("returnrecord", "ReturnID"),
                Map.entry("settlement", "SettlementID"),
                Map.entry("staff", "StaffID")
        );

        String autoKey = autoIncrementKeys.get(tableName.toLowerCase());

        if (autoKey != null) {
            String value = cleaned.get(autoKey);

            if (value == null || value.isBlank()) {
                cleaned.remove(autoKey);
            }
        }

        return cleaned;
    }
}