package com.comp306.project.controller;

import com.comp306.project.db.DatabaseConnection;
import com.comp306.project.service.AdminSqlService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static com.comp306.project.controller.FormDialog.FieldSpec.choice;
import static com.comp306.project.controller.FormDialog.FieldSpec.text;

public class BookController {

    @FXML private TextField bookSearchField;

    @FXML private TableView<Map<String, Object>> bookTable;
    @FXML private TableColumn<Map<String, Object>, String> titleColumn;
    @FXML private TableColumn<Map<String, Object>, String> authorColumn;
    @FXML private TableColumn<Map<String, Object>, String> categoryColumn;

    @FXML private TableView<Map<String, Object>> copyTable;
    @FXML private TableColumn<Map<String, Object>, String> formatIdColumn;
    @FXML private TableColumn<Map<String, Object>, String> branchIdColumn;
    @FXML private TableColumn<Map<String, Object>, String> availabilityColumn;

    @FXML
    public void initialize() {
        titleColumn.setCellValueFactory(data -> new SimpleStringProperty(value(data.getValue(), "Title")));
        authorColumn.setCellValueFactory(data -> new SimpleStringProperty(value(data.getValue(), "Author")));
        categoryColumn.setCellValueFactory(data -> new SimpleStringProperty(value(data.getValue(), "Category")));

        formatIdColumn.setCellValueFactory(data -> new SimpleStringProperty(value(data.getValue(), "FormatID")));
        branchIdColumn.setCellValueFactory(data -> new SimpleStringProperty(value(data.getValue(), "BranchID")));
        availabilityColumn.setCellValueFactory(data -> new SimpleStringProperty(value(data.getValue(), "Availability")));

        bookTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        copyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        bookTable.getSelectionModel().selectedItemProperty().addListener((obs, oldRow, newRow) -> {
            if (newRow != null) {
                loadCopiesForBook(value(newRow, "ISBN"));
            }
        });

        loadBooks();
        loadCopies();
    }

    @FXML
    private void searchBooks() {
        String search = bookSearchField == null ? "" : bookSearchField.getText();
        loadBooks(search);
    }

    @FXML
    private void refreshBooks() {
        if (bookSearchField != null) {
            bookSearchField.clear();
        }

        bookTable.getSelectionModel().clearSelection();
        copyTable.getSelectionModel().clearSelection();

        loadBooks();
        loadCopies();
    }

    private void loadBooks() {
        loadBooks("");
    }

    private void loadBooks(String searchText) {
        String search = searchText == null ? "" : searchText.trim();

        String sql = """
                SELECT
                    b.ISBN AS ISBN,
                    b.BookTitle AS Title,
                    COALESCE(GROUP_CONCAT(a.FullName SEPARATOR ', '), '') AS Author,
                    c.CategoryName AS Category
                FROM book b
                JOIN category c ON b.CategoryID = c.CategoryID
                LEFT JOIN bookauthor ba ON b.ISBN = ba.ISBN
                LEFT JOIN author a ON ba.AuthorID = a.AuthorID
                """;

        if (!search.isBlank()) {
            String safe = search.replace("'", "''");

            sql += """
                    WHERE b.BookTitle LIKE '%""" + safe + """
                    %'
                       OR b.ISBN LIKE '%""" + safe + """
                    %'
                       OR c.CategoryName LIKE '%""" + safe + """
                    %'
                       OR a.FullName LIKE '%""" + safe + """
                    %'
                    """;
        }

        sql += """
                GROUP BY b.ISBN, b.BookTitle, c.CategoryName
                ORDER BY b.BookTitle
                """;

        List<Map<String, Object>> rows = AdminSqlService.fetchCustomRows(sql);
        bookTable.setItems(FXCollections.observableArrayList(rows));
    }

    private void loadCopies() {
        List<Map<String, Object>> rows = AdminSqlService.fetchCustomRows("""
                SELECT
                    f.FormatID,
                    f.BranchID,
                    f.AvailabilityStatus AS Availability,
                    f.ISBN
                FROM format f
                ORDER BY f.FormatID
                """);

        copyTable.setItems(FXCollections.observableArrayList(rows));
    }

    private void loadCopiesForBook(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            loadCopies();
            return;
        }

        String safeIsbn = isbn.replace("'", "''");

        List<Map<String, Object>> rows = AdminSqlService.fetchCustomRows("""
                SELECT
                    f.FormatID,
                    f.BranchID,
                    f.AvailabilityStatus AS Availability,
                    f.ISBN
                FROM format f
                WHERE f.ISBN = '""" + safeIsbn + """
                '
                ORDER BY f.FormatID
                """);

        copyTable.setItems(FXCollections.observableArrayList(rows));
    }

    @FXML
    private void addResource() {
        Map<String, String> values = FormDialog.show("Add Resource", List.of(
                text("ISBN", "e.g. ISBN011"),
                text("BookTitle", "Resource title"),
                text("Publisher", "Publisher"),
                text("YearPublished", "e.g. 2024"),
                text("CategoryName", "e.g. Mystery, Science, History"),
                choice("Genre", "Genre (required if new category)", "Fiction", "Non-Fiction", "Educational", "Children"),
                text("AuthorName", "Author full name")
        ));

        if (values == null) {
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            int categoryId = findOrCreateCategory(conn, values.get("CategoryName"), values.get("Genre"));
            insertBook(conn, values, categoryId);

            if (!isBlank(values.get("AuthorName"))) {
                int authorId = findOrCreateAuthor(conn, values.get("AuthorName"));
                linkBookAuthor(conn, authorId, values.get("ISBN"));
            }

            conn.commit();

            loadBooks();
            FormDialog.showMessage("Success", "Resource added successfully.");

        } catch (Exception e) {
            FormDialog.showMessage("Add Resource Failed", e.getMessage());
        }
    }

    @FXML
    private void modifyResource() {
        Map<String, Object> selectedBook = bookTable.getSelectionModel().getSelectedItem();

        String selectedIsbn = selectedBook == null ? "" : value(selectedBook, "ISBN");

        Map<String, String> values = FormDialog.show("Modify Resource", List.of(
                text("ISBN", selectedIsbn.isBlank() ? "Existing ISBN" : selectedIsbn),
                text("BookTitle", "Updated title"),
                text("Publisher", "Updated publisher"),
                text("YearPublished", "Updated year"),
                text("CategoryName", "Updated category name (leave blank to keep)"),
                choice("Genre", "Genre (if creating new category)", "Fiction", "Non-Fiction", "Educational", "Children"),
                text("AuthorName", "Replace author with this name")
        ));

        if (values == null) {
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            Integer resolvedCategoryId = null;
            if (!isBlank(values.get("CategoryName"))) {
                resolvedCategoryId = findOrCreateCategory(conn, values.get("CategoryName"), values.get("Genre"));
            }

            updateBook(conn, values, resolvedCategoryId);

            if (!isBlank(values.get("AuthorName"))) {
                replaceBookAuthor(conn, values.get("ISBN"), values.get("AuthorName"));
            }

            conn.commit();

            loadBooks();
            loadCopiesForBook(values.get("ISBN"));
            FormDialog.showMessage("Success", "Resource modified successfully.");

        } catch (Exception e) {
            FormDialog.showMessage("Modify Resource Failed", e.getMessage());
        }
    }

    @FXML
    private void deleteResource() {
        Map<String, Object> selectedBook = bookTable.getSelectionModel().getSelectedItem();

        String selectedIsbn = selectedBook == null ? "" : value(selectedBook, "ISBN");

        Map<String, String> values = FormDialog.show("Delete Resource", List.of(
                text("ISBN", selectedIsbn.isBlank() ? "ISBN to delete" : selectedIsbn)
        ));

        if (values == null) {
            return;
        }

        try {
            Map<String, Object> result = AdminSqlService.deleteRecord(
                    "book",
                    Map.of("ISBN", values.get("ISBN"))
            );

            showResult("Delete Resource", result);

            loadBooks();
            loadCopies();

        } catch (Exception e) {
            FormDialog.showMessage("Delete Resource Failed", e.getMessage());
        }
    }

    @FXML
    private void addCopy() {
        Map<String, Object> selectedBook = bookTable.getSelectionModel().getSelectedItem();

        String selectedIsbn = selectedBook == null ? "" : value(selectedBook, "ISBN");

        Map<String, String> values = FormDialog.show("Add Copy", List.of(
                text("ISBN", selectedIsbn.isBlank() ? "Book ISBN" : selectedIsbn),
                text("BranchID", "Branch holding this copy"),
                text("DateAcquired", "YYYY-MM-DD, leave blank for today"),
                choice("AvailabilityStatus", "Select status", "Available", "Borrowed", "Reserved", "Lost"),
                choice("CopyType", "Select type", "Physical", "Digital"),
                text("ShelfLocation", "Physical only, e.g. A1"),
                choice("ItemCondition", "Physical only", "New", "Good", "Damaged", "Lost"),
                choice("FileType", "Digital only", "PDF", "EPUB", "MOBI"),
                text("MaxConcurrentUsers", "Digital only, e.g. 3")
        ));

        if (values == null) {
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            int formatId = insertFormat(conn, values);

            if ("Digital".equalsIgnoreCase(values.get("CopyType"))) {
                insertDigitalCopy(conn, formatId, values);
            } else {
                insertPhysicalCopy(conn, formatId, values);
            }

            conn.commit();

            loadCopiesForBook(values.get("ISBN"));
            FormDialog.showMessage("Success", "Copy added successfully.");

        } catch (Exception e) {
            FormDialog.showMessage("Add Copy Failed", e.getMessage());
        }
    }

    @FXML
    private void assignBranch() {
        Map<String, Object> selectedCopy = copyTable.getSelectionModel().getSelectedItem();

        String selectedFormatId = selectedCopy == null ? "" : value(selectedCopy, "FormatID");

        Map<String, String> values = FormDialog.show("Assign Copy to Branch", List.of(
                text("FormatID", selectedFormatId.isBlank() ? "Copy to move" : selectedFormatId),
                text("BranchID", "New branch ID")
        ));

        if (values == null) {
            return;
        }

        Map<String, Object> result = AdminSqlService.updateRecord(
                "format",
                Map.of("FormatID", values.get("FormatID")),
                Map.of("BranchID", values.get("BranchID"))
        );

        showResult("Assign Branch", result);
        reloadCopiesAfterCopyAction();
    }

    @FXML
    private void modifyCopy() {
        Map<String, Object> selectedCopy = copyTable.getSelectionModel().getSelectedItem();

        String selectedFormatId = selectedCopy == null ? "" : value(selectedCopy, "FormatID");

        Map<String, String> values = FormDialog.show("Modify Copy", List.of(
                text("FormatID", selectedFormatId.isBlank() ? "Copy to update" : selectedFormatId),
                text("BranchID", "Updated branch ID"),
                choice("AvailabilityStatus", "Updated status", "Available", "Borrowed", "Reserved", "Lost"),
                text("ShelfLocation", "Physical only, optional"),
                choice("ItemCondition", "Physical only", "New", "Good", "Damaged", "Lost"),
                choice("FileType", "Digital only", "PDF", "EPUB", "MOBI"),
                text("MaxConcurrentUsers", "Digital only, optional")
        ));

        if (values == null) {
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            updateFormat(conn, values);
            updatePhysicalCopyIfExists(conn, values);
            updateDigitalCopyIfExists(conn, values);

            conn.commit();

            reloadCopiesAfterCopyAction();
            FormDialog.showMessage("Success", "Copy modified successfully.");

        } catch (Exception e) {
            FormDialog.showMessage("Modify Copy Failed", e.getMessage());
        }
    }

    @FXML
    private void deleteCopy() {
        Map<String, Object> selectedCopy = copyTable.getSelectionModel().getSelectedItem();

        String selectedFormatId = selectedCopy == null ? "" : value(selectedCopy, "FormatID");

        Map<String, String> values = FormDialog.show("Delete Copy", List.of(
                text("FormatID", selectedFormatId.isBlank() ? "Copy to delete" : selectedFormatId)
        ));

        if (values == null) {
            return;
        }

        Map<String, Object> result = AdminSqlService.deleteRecord(
                "format",
                Map.of("FormatID", values.get("FormatID"))
        );

        showResult("Delete Copy", result);
        reloadCopiesAfterCopyAction();
    }

    private void insertBook(Connection conn, Map<String, String> values, int categoryId) throws Exception {
        require(values.get("ISBN"), "ISBN");
        require(values.get("BookTitle"), "BookTitle");
        require(values.get("YearPublished"), "YearPublished");

        String sql = """
                INSERT INTO book (ISBN, BookTitle, Publisher, YearPublished, CategoryID)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, values.get("ISBN").trim());
            stmt.setString(2, values.get("BookTitle").trim());
            stmt.setString(3, blankToNull(values.get("Publisher")));
            stmt.setString(4, values.get("YearPublished").trim());
            stmt.setInt(5, categoryId);
            stmt.executeUpdate();
        }
    }

    private int findOrCreateCategory(Connection conn, String categoryName, String genre) throws Exception {
        require(categoryName, "CategoryName");

        String findSql = """
                SELECT CategoryID
                FROM category
                WHERE CategoryName = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(findSql)) {
            stmt.setString(1, categoryName.trim());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("CategoryID");
                }
            }
        }

        require(genre, "Genre (required when creating a new category)");

        String insertSql = """
                INSERT INTO category (CategoryName, Genre)
                VALUES (?, ?)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, categoryName.trim());
            stmt.setString(2, genre.trim());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new RuntimeException("CategoryID was not generated.");
    }

    private void updateBook(Connection conn, Map<String, String> values, Integer categoryId) throws Exception {
        require(values.get("ISBN"), "ISBN");

        StringBuilder sql = new StringBuilder("UPDATE book SET ");
        StringBuilder fields = new StringBuilder();

        if (!isBlank(values.get("BookTitle"))) {
            fields.append("BookTitle = ?, ");
        }

        if (!isBlank(values.get("Publisher"))) {
            fields.append("Publisher = ?, ");
        }

        if (!isBlank(values.get("YearPublished"))) {
            fields.append("YearPublished = ?, ");
        }

        if (categoryId != null) {
            fields.append("CategoryID = ?, ");
        }

        if (fields.isEmpty()) {
            return;
        }

        fields.delete(fields.length() - 2, fields.length());

        sql.append(fields);
        sql.append(" WHERE ISBN = ?");

        try (PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            int index = 1;

            if (!isBlank(values.get("BookTitle"))) {
                stmt.setString(index++, values.get("BookTitle").trim());
            }

            if (!isBlank(values.get("Publisher"))) {
                stmt.setString(index++, values.get("Publisher").trim());
            }

            if (!isBlank(values.get("YearPublished"))) {
                stmt.setString(index++, values.get("YearPublished").trim());
            }

            if (categoryId != null) {
                stmt.setInt(index++, categoryId);
            }

            stmt.setString(index, values.get("ISBN").trim());

            int rows = stmt.executeUpdate();

            if (rows == 0) {
                throw new RuntimeException("Book not found.");
            }
        }
    }

    private int findOrCreateAuthor(Connection conn, String authorName) throws Exception {
        String findSql = """
                SELECT AuthorID
                FROM author
                WHERE FullName = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(findSql)) {
            stmt.setString(1, authorName.trim());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("AuthorID");
                }
            }
        }

        String insertSql = """
                INSERT INTO author (FullName)
                VALUES (?)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, authorName.trim());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new RuntimeException("AuthorID was not generated.");
    }

    private void linkBookAuthor(Connection conn, int authorId, String isbn) throws Exception {
        String sql = """
                INSERT IGNORE INTO bookauthor (AuthorID, ISBN)
                VALUES (?, ?)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, authorId);
            stmt.setString(2, isbn.trim());
            stmt.executeUpdate();
        }
    }

    private void replaceBookAuthor(Connection conn, String isbn, String authorName) throws Exception {
        require(isbn, "ISBN");

        String deleteSql = """
                DELETE FROM bookauthor
                WHERE ISBN = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(deleteSql)) {
            stmt.setString(1, isbn.trim());
            stmt.executeUpdate();
        }

        int authorId = findOrCreateAuthor(conn, authorName);
        linkBookAuthor(conn, authorId, isbn);
    }

    private int insertFormat(Connection conn, Map<String, String> values) throws Exception {
        require(values.get("ISBN"), "ISBN");
        require(values.get("BranchID"), "BranchID");

        String date = values.get("DateAcquired");

        if (isBlank(date)) {
            date = LocalDate.now().toString();
        }

        String status = values.get("AvailabilityStatus");

        if (isBlank(status)) {
            status = "Available";
        }

        String sql = """
                INSERT INTO format (AvailabilityStatus, DateAcquired, BranchID, ISBN)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, status.trim());
            stmt.setString(2, date.trim());
            stmt.setInt(3, Integer.parseInt(values.get("BranchID").trim()));
            stmt.setString(4, values.get("ISBN").trim());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new RuntimeException("FormatID was not generated.");
    }

    private void insertPhysicalCopy(Connection conn, int formatId, Map<String, String> values) throws Exception {
        String shelfLocation = values.get("ShelfLocation");

        if (isBlank(shelfLocation)) {
            shelfLocation = "A1";
        }

        String itemCondition = values.get("ItemCondition");

        if (isBlank(itemCondition)) {
            itemCondition = "Good";
        }

        String sql = """
                INSERT INTO physicalcopy (FormatID, ShelfLocation, ItemCondition)
                VALUES (?, ?, ?)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, formatId);
            stmt.setString(2, shelfLocation.trim());
            stmt.setString(3, itemCondition.trim());
            stmt.executeUpdate();
        }
    }

    private void insertDigitalCopy(Connection conn, int formatId, Map<String, String> values) throws Exception {
        String fileType = values.get("FileType");

        if (isBlank(fileType)) {
            fileType = "PDF";
        }

        int maxUsers = 1;

        if (!isBlank(values.get("MaxConcurrentUsers"))) {
            maxUsers = Integer.parseInt(values.get("MaxConcurrentUsers").trim());
        }

        String sql = """
                INSERT INTO digitalcopy (FormatID, FileType, MaxConcurrentUsers)
                VALUES (?, ?, ?)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, formatId);
            stmt.setString(2, fileType.trim());
            stmt.setInt(3, maxUsers);
            stmt.executeUpdate();
        }
    }

    private void updateFormat(Connection conn, Map<String, String> values) throws Exception {
        require(values.get("FormatID"), "FormatID");

        StringBuilder sql = new StringBuilder("UPDATE format SET ");
        StringBuilder fields = new StringBuilder();

        if (!isBlank(values.get("BranchID"))) {
            fields.append("BranchID = ?, ");
        }

        if (!isBlank(values.get("AvailabilityStatus"))) {
            fields.append("AvailabilityStatus = ?, ");
        }

        if (fields.isEmpty()) {
            return;
        }

        fields.delete(fields.length() - 2, fields.length());
        sql.append(fields);
        sql.append(" WHERE FormatID = ?");

        try (PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            int index = 1;

            if (!isBlank(values.get("BranchID"))) {
                stmt.setInt(index++, Integer.parseInt(values.get("BranchID").trim()));
            }

            if (!isBlank(values.get("AvailabilityStatus"))) {
                stmt.setString(index++, values.get("AvailabilityStatus").trim());
            }

            stmt.setInt(index, Integer.parseInt(values.get("FormatID").trim()));

            int rows = stmt.executeUpdate();

            if (rows == 0) {
                throw new RuntimeException("FormatID not found.");
            }
        }
    }

    private void updatePhysicalCopyIfExists(Connection conn, Map<String, String> values) throws Exception {
        if (isBlank(values.get("ShelfLocation")) && isBlank(values.get("ItemCondition"))) {
            return;
        }

        StringBuilder sql = new StringBuilder("UPDATE physicalcopy SET ");
        StringBuilder fields = new StringBuilder();

        if (!isBlank(values.get("ShelfLocation"))) {
            fields.append("ShelfLocation = ?, ");
        }

        if (!isBlank(values.get("ItemCondition"))) {
            fields.append("ItemCondition = ?, ");
        }

        fields.delete(fields.length() - 2, fields.length());
        sql.append(fields);
        sql.append(" WHERE FormatID = ?");

        try (PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            int index = 1;

            if (!isBlank(values.get("ShelfLocation"))) {
                stmt.setString(index++, values.get("ShelfLocation").trim());
            }

            if (!isBlank(values.get("ItemCondition"))) {
                stmt.setString(index++, values.get("ItemCondition").trim());
            }

            stmt.setInt(index, Integer.parseInt(values.get("FormatID").trim()));
            stmt.executeUpdate();
        }
    }

    private void updateDigitalCopyIfExists(Connection conn, Map<String, String> values) throws Exception {
        if (isBlank(values.get("FileType")) && isBlank(values.get("MaxConcurrentUsers"))) {
            return;
        }

        StringBuilder sql = new StringBuilder("UPDATE digitalcopy SET ");
        StringBuilder fields = new StringBuilder();

        if (!isBlank(values.get("FileType"))) {
            fields.append("FileType = ?, ");
        }

        if (!isBlank(values.get("MaxConcurrentUsers"))) {
            fields.append("MaxConcurrentUsers = ?, ");
        }

        fields.delete(fields.length() - 2, fields.length());
        sql.append(fields);
        sql.append(" WHERE FormatID = ?");

        try (PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            int index = 1;

            if (!isBlank(values.get("FileType"))) {
                stmt.setString(index++, values.get("FileType").trim());
            }

            if (!isBlank(values.get("MaxConcurrentUsers"))) {
                stmt.setInt(index++, Integer.parseInt(values.get("MaxConcurrentUsers").trim()));
            }

            stmt.setInt(index, Integer.parseInt(values.get("FormatID").trim()));
            stmt.executeUpdate();
        }
    }

    private void reloadCopiesAfterCopyAction() {
        Map<String, Object> selectedBook = bookTable.getSelectionModel().getSelectedItem();

        if (selectedBook != null) {
            loadCopiesForBook(value(selectedBook, "ISBN"));
        } else {
            loadCopies();
        }
    }

    private String blankToNull(String value) {
        return isBlank(value) ? null : value.trim();
    }

    private void require(String value, String fieldName) {
        if (isBlank(value)) {
            throw new RuntimeException(fieldName + " is required.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String value(Map<String, Object> row, String key) {
        if (row == null) {
            return "";
        }

        Object value = row.get(key);
        return value == null ? "" : value.toString();
    }

    private void showResult(String title, Map<String, Object> result) {
        if (result.containsKey("error")) {
            FormDialog.showMessage(title + " Failed", result.get("error").toString());
        } else {
            FormDialog.showMessage("Success", title + " completed successfully.");
        }
    }
}