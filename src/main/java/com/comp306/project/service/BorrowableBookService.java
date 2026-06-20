package com.comp306.project.service;

import com.comp306.project.db.DatabaseConnection;
import com.comp306.project.model.BorrowableBookRow;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public final class BorrowableBookService {

    private BorrowableBookService() {
    }

    public static ObservableList<BorrowableBookRow> getAvailableBooks() {
        ObservableList<BorrowableBookRow> rows = FXCollections.observableArrayList();

        String sql = """
                SELECT
                    f.FormatID,
                    f.ISBN,
                    b.BookTitle,
                    b.Publisher,
                    b.YearPublished,
                    b.CategoryID,
                    f.BranchID,
                    f.AvailabilityStatus,
                    f.DateAcquired
                FROM format f
                JOIN book b ON f.ISBN = b.ISBN
                WHERE f.AvailabilityStatus = 'Available'
                ORDER BY b.BookTitle, f.FormatID
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                BorrowableBookRow row = new BorrowableBookRow();

                row.setFormatID(String.valueOf(rs.getInt("FormatID")));
                row.setISBN(rs.getString("ISBN"));
                row.setBookTitle(rs.getString("BookTitle"));
                row.setPublisher(rs.getString("Publisher"));
                row.setYearPublished(String.valueOf(rs.getInt("YearPublished")));
                row.setCategoryID(String.valueOf(rs.getInt("CategoryID")));
                row.setBranchID(String.valueOf(rs.getInt("BranchID")));
                row.setAvailabilityStatus(rs.getString("AvailabilityStatus"));
                row.setDateAcquired(String.valueOf(rs.getDate("DateAcquired")));

                rows.add(row);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return rows;
    }
}