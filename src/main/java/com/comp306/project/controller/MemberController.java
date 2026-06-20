package com.comp306.project.controller;

import com.comp306.project.db.DatabaseConnection;
import com.comp306.project.service.AdminSqlService;
import com.comp306.project.service.AuthenticationService;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.comp306.project.controller.FormDialog.FieldSpec.choice;
import static com.comp306.project.controller.FormDialog.FieldSpec.text;

public class MemberController {

    @FXML private TextField memberSearchField;

    @FXML private TableView<Map<String, Object>> memberTable;
    @FXML private TableColumn<Map<String, Object>, String> idColumn;
    @FXML private TableColumn<Map<String, Object>, String> nameColumn;
    @FXML private TableColumn<Map<String, Object>, String> roleColumn;
    @FXML private TableColumn<Map<String, Object>, String> emailColumn;
    @FXML private TableColumn<Map<String, Object>, String> phoneColumn;

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(data -> new SimpleStringProperty(value(data.getValue(), "ID")));
        nameColumn.setCellValueFactory(data -> new SimpleStringProperty(value(data.getValue(), "Name")));
        roleColumn.setCellValueFactory(data -> new SimpleStringProperty(value(data.getValue(), "Role")));
        emailColumn.setCellValueFactory(data -> new SimpleStringProperty(value(data.getValue(), "Email")));
        phoneColumn.setCellValueFactory(data -> new SimpleStringProperty(value(data.getValue(), "Phone")));

        memberTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        loadPeople();
    }

    private void loadPeople() {
        loadPeople("");
    }

    private void loadPeople(String searchText) {
        String search = searchText == null ? "" : searchText.trim();

        List<Map<String, Object>> rows = new ArrayList<>();

        String memberSql = """
                SELECT
                    m.MemberID AS ID,
                    p.FullName AS Name,
                    'Member' AS Role,
                    p.EmailAddress AS Email,
                    p.PhoneNumber AS Phone
                FROM member m
                JOIN person p ON m.IDNumber = p.IDNumber
                """;

        String staffSql = """
                SELECT
                    s.StaffID AS ID,
                    p.FullName AS Name,
                    s.JobTitle AS Role,
                    p.EmailAddress AS Email,
                    p.PhoneNumber AS Phone
                FROM staff s
                JOIN person p ON s.IDNumber = p.IDNumber
                """;

        if (!search.isBlank()) {
            String safeSearch = search.replace("'", "''");

            memberSql += """
                    WHERE CAST(m.MemberID AS CHAR) LIKE '%""" + safeSearch + """
                    %'
                       OR p.FullName LIKE '%""" + safeSearch + """
                    %'
                       OR p.EmailAddress LIKE '%""" + safeSearch + """
                    %'
                    """;

            staffSql += """
                    WHERE CAST(s.StaffID AS CHAR) LIKE '%""" + safeSearch + """
                    %'
                       OR p.FullName LIKE '%""" + safeSearch + """
                    %'
                       OR p.EmailAddress LIKE '%""" + safeSearch + """
                    %'
                    """;
        }

        memberSql += " ORDER BY Name";
        staffSql += " ORDER BY Name";

        rows.addAll(AdminSqlService.fetchCustomRows(memberSql));
        rows.addAll(AdminSqlService.fetchCustomRows(staffSql));

        memberTable.setItems(FXCollections.observableArrayList(rows));
    }

    @FXML
    private void searchPeople() {
        loadPeople(memberSearchField.getText());
    }
    @FXML
    private void refreshPeople() {
        if (memberSearchField != null) {
            memberSearchField.clear();
        }

        memberTable.getSelectionModel().clearSelection();
        loadPeople();
    }

    @FXML
    private void addPerson() {
        Map<String, String> values = FormDialog.show("Add Person", List.of(
                text("IDNumber", "e.g. 900101001"),
                text("FullName", "e.g. John Smith"),
                text("EmailAddress", "person@example.com"),
                text("PhoneNumber", "e.g. 0821234567"),
                text("DateOfBirth", "YYYY-MM-DD"),
                text("HomeAddress", "Address"),
                text("PasswordHash", "Password"),
                choice("Role", "Select role", "Member", "Librarian", "Head Librarian"),
                text("BranchID", "Required for Librarian or Head Librarian"),
                text("Salary", "Required for staff, e.g. 12000")
        ));

        if (values == null) {
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            insertPerson(conn, values);
            String role = values.get("Role");

            if ("Member".equalsIgnoreCase(role)) {
                insertMember(conn, values.get("IDNumber"));
            } else {
                insertStaffRole(conn, values);
            }

            conn.commit();
            loadPeople();
            FormDialog.showMessage("Success", "Person added successfully.");

        } catch (Exception e) {
            FormDialog.showMessage("Add Person Failed", e.getMessage());
        }
    }

    @FXML
    private void assignRole() {
        Map<String, String> values = FormDialog.show("Assign Role", List.of(
                text("IDNumber", "Existing person IDNumber"),
                choice("Role", "Select role", "Member", "Librarian", "Head Librarian"),
                text("BranchID", "Required for Librarian or Head Librarian"),
                text("Salary", "Required for staff, e.g. 12000")
        ));

        if (values == null) {
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            if (!personExists(conn, values.get("IDNumber"))) {
                throw new RuntimeException("Person does not exist. Add the person first.");
            }

            String role = values.get("Role");

            if ("Member".equalsIgnoreCase(role)) {
                insertMember(conn, values.get("IDNumber"));
            } else {
                insertStaffRole(conn, values);
            }

            conn.commit();
            loadPeople();
            FormDialog.showMessage("Success", "Role assigned successfully.");

        } catch (Exception e) {
            FormDialog.showMessage("Assign Role Failed", e.getMessage());
        }
    }

    @FXML
    private void modifyPerson() {
        Map<String, String> values = FormDialog.show("Modify Person", List.of(
                text("IDNumber", "Person to update"),
                text("FullName", "Updated name"),
                text("EmailAddress", "Updated email"),
                text("PhoneNumber", "Updated phone"),
                text("DateOfBirth", "YYYY-MM-DD"),
                text("HomeAddress", "Updated address")
        ));

        if (values == null) {
            return;
        }

        try {
            updatePerson(values);
            loadPeople();
            FormDialog.showMessage("Success", "Person updated successfully.");

        } catch (Exception e) {
            FormDialog.showMessage("Modify Failed", e.getMessage());
        }
    }

    @FXML
    private void deletePerson() {
        Map<String, String> values = FormDialog.show("Delete Person", List.of(
                text("IDNumber", "Person to delete")
        ));

        if (values == null) {
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            deletePersonByIdNumber(conn, values.get("IDNumber"));

            conn.commit();
            loadPeople();
            FormDialog.showMessage("Success", "Person deleted successfully.");

        } catch (Exception e) {
            FormDialog.showMessage("Delete Failed", e.getMessage());
        }
    }

    private void insertPerson(Connection conn, Map<String, String> values) throws Exception {
        require(values.get("IDNumber"), "IDNumber");
        require(values.get("FullName"), "FullName");
        require(values.get("EmailAddress"), "EmailAddress");
        require(values.get("PhoneNumber"), "PhoneNumber");
        require(values.get("DateOfBirth"), "DateOfBirth");
        require(values.get("HomeAddress"), "HomeAddress");
        require(values.get("PasswordHash"), "PasswordHash");

        if (personExists(conn, values.get("IDNumber"))) {
            throw new RuntimeException("A person with this IDNumber already exists.");
        }

        String sql = """
                INSERT INTO person
                (IDNumber, FullName, EmailAddress, PhoneNumber, DateOfBirth, HomeAddress, PasswordHash)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, values.get("IDNumber").trim());
            stmt.setString(2, values.get("FullName").trim());
            stmt.setString(3, values.get("EmailAddress").trim());
            stmt.setString(4, values.get("PhoneNumber").trim());
            stmt.setString(5, values.get("DateOfBirth").trim());
            stmt.setString(6, values.get("HomeAddress").trim());
            stmt.setString(7, AuthenticationService.hashPassword(values.get("PasswordHash").trim()));
            stmt.executeUpdate();
        }
    }

    private void insertMember(Connection conn, String idNumber) throws Exception {
        require(idNumber, "IDNumber");

        if (memberExists(conn, idNumber)) {
            throw new RuntimeException("This person is already a member.");
        }

        String sql = """
                INSERT INTO member (IDNumber, AccountStatus)
                VALUES (?, 'Active')
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, idNumber.trim());
            stmt.executeUpdate();
        }
    }

    private void insertStaffRole(Connection conn, Map<String, String> values) throws Exception {
        require(values.get("IDNumber"), "IDNumber");

        String role = values.get("Role");
        String branchId = values.get("BranchID");
        String salaryText = values.get("Salary");

        if (isBlank(role)) {
            throw new RuntimeException("Role is required.");
        }

        if (staffExists(conn, values.get("IDNumber"))) {
            throw new RuntimeException("This person is already staff.");
        }

        if ("Librarian".equalsIgnoreCase(role) || "Head Librarian".equalsIgnoreCase(role)) {
            require(branchId, "BranchID");
        }

        if (isBlank(salaryText)) {
            throw new RuntimeException("Salary is required for staff.");
        }

        double salary = Double.parseDouble(salaryText.trim());

        if (salary <= 0) {
            throw new RuntimeException("Salary must be greater than zero.");
        }

        String insertStaffSql = """
                INSERT INTO staff (EmplStartDate, Salary, JobTitle, IDNumber)
                VALUES (?, ?, ?, ?)
                """;

        int staffId;

        try (PreparedStatement stmt = conn.prepareStatement(insertStaffSql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, LocalDate.now().toString());
            stmt.setDouble(2, salary);
            stmt.setString(3, role.trim());
            stmt.setString(4, values.get("IDNumber").trim());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new RuntimeException("StaffID was not generated.");
                }

                staffId = keys.getInt(1);
            }
        }

        if ("Librarian".equalsIgnoreCase(role)) {
            insertLibrarian(conn, staffId, Integer.parseInt(branchId.trim()));
        }

        if ("Head Librarian".equalsIgnoreCase(role)) {
            insertHeadLibrarian(conn, staffId);
            updateBranchHead(conn, Integer.parseInt(branchId.trim()), staffId);
        }
    }

    private void insertLibrarian(Connection conn, int staffId, int branchId) throws Exception {
        String sql = """
                INSERT INTO librarian (StaffID, BranchID)
                VALUES (?, ?)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, staffId);
            stmt.setInt(2, branchId);
            stmt.executeUpdate();
        }
    }

    private void insertHeadLibrarian(Connection conn, int staffId) throws Exception {
        String sql = """
                INSERT INTO headlibrarian (StaffID, ClearanceLevel)
                VALUES (?, 5)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, staffId);
            stmt.executeUpdate();
        }
    }

    private void updateBranchHead(Connection conn, int branchId, int staffId) throws Exception {
        String sql = """
                UPDATE branch
                SET HStaffID = ?
                WHERE BranchID = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, staffId);
            stmt.setInt(2, branchId);
            stmt.executeUpdate();
        }
    }

    private void updatePerson(Map<String, String> values) throws Exception {
        require(values.get("IDNumber"), "IDNumber");

        StringBuilder sql = new StringBuilder("UPDATE person SET ");
        List<String> updates = new ArrayList<>();

        addUpdate(updates, "FullName", values.get("FullName"));
        addUpdate(updates, "EmailAddress", values.get("EmailAddress"));
        addUpdate(updates, "PhoneNumber", values.get("PhoneNumber"));
        addUpdate(updates, "DateOfBirth", values.get("DateOfBirth"));
        addUpdate(updates, "HomeAddress", values.get("HomeAddress"));

        if (updates.isEmpty()) {
            throw new RuntimeException("Enter at least one field to update.");
        }

        sql.append(String.join(", ", updates));
        sql.append(" WHERE IDNumber = ?");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            int index = 1;

            index = setIfPresent(stmt, index, values.get("FullName"));
            index = setIfPresent(stmt, index, values.get("EmailAddress"));
            index = setIfPresent(stmt, index, values.get("PhoneNumber"));
            index = setIfPresent(stmt, index, values.get("DateOfBirth"));
            index = setIfPresent(stmt, index, values.get("HomeAddress"));

            stmt.setString(index, values.get("IDNumber").trim());

            int rows = stmt.executeUpdate();

            if (rows == 0) {
                throw new RuntimeException("Person not found.");
            }
        }
    }

    private void deletePersonByIdNumber(Connection conn, String idNumber) throws Exception {
        require(idNumber, "IDNumber");

        if (!personExists(conn, idNumber)) {
            throw new RuntimeException("Person not found.");
        }

        deleteWithIdNumber(conn, """
                DELETE l
                FROM librarian l
                JOIN staff s ON l.StaffID = s.StaffID
                WHERE s.IDNumber = ?
                """, idNumber);

        deleteWithIdNumber(conn, """
                DELETE h
                FROM headlibrarian h
                JOIN staff s ON h.StaffID = s.StaffID
                WHERE s.IDNumber = ?
                """, idNumber);

        deleteWithIdNumber(conn, """
                DELETE FROM staff
                WHERE IDNumber = ?
                """, idNumber);

        deleteWithIdNumber(conn, """
                DELETE s
                FROM settlement s
                JOIN payment p ON s.PaymentID = p.PaymentID
                JOIN member m ON p.MemberID = m.MemberID
                WHERE m.IDNumber = ?
                """, idNumber);

        deleteWithIdNumber(conn, """
                DELETE p
                FROM payment p
                JOIN member m ON p.MemberID = m.MemberID
                WHERE m.IDNumber = ?
                """, idNumber);

        deleteWithIdNumber(conn, """
                DELETE f
                FROM fine f
                JOIN returnrecord rr ON f.ReturnID = rr.ReturnID
                JOIN loan l ON rr.LoanID = l.LoanID
                JOIN member m ON l.MemberID = m.MemberID
                WHERE m.IDNumber = ?
                """, idNumber);

        deleteWithIdNumber(conn, """
                DELETE rr
                FROM returnrecord rr
                JOIN loan l ON rr.LoanID = l.LoanID
                JOIN member m ON l.MemberID = m.MemberID
                WHERE m.IDNumber = ?
                """, idNumber);

        deleteWithIdNumber(conn, """
                DELETE l
                FROM loan l
                JOIN member m ON l.MemberID = m.MemberID
                WHERE m.IDNumber = ?
                """, idNumber);

        deleteWithIdNumber(conn, """
                DELETE cm
                FROM childmembership cm
                JOIN membership ms ON cm.MembershipID = ms.MembershipID
                JOIN member m ON ms.MemberID = m.MemberID
                WHERE m.IDNumber = ?
                """, idNumber);

        deleteWithIdNumber(conn, """
                DELETE am
                FROM adultmembership am
                JOIN membership ms ON am.MembershipID = ms.MembershipID
                JOIN member m ON ms.MemberID = m.MemberID
                WHERE m.IDNumber = ?
                """, idNumber);

        deleteWithIdNumber(conn, """
                DELETE ms
                FROM membership ms
                JOIN member m ON ms.MemberID = m.MemberID
                WHERE m.IDNumber = ?
                """, idNumber);

        deleteWithIdNumber(conn, """
                DELETE FROM member
                WHERE IDNumber = ?
                """, idNumber);

        deleteWithIdNumber(conn, """
                DELETE FROM donor
                WHERE IDNumber = ?
                """, idNumber);

        deleteWithIdNumber(conn, """
                DELETE FROM person
                WHERE IDNumber = ?
                """, idNumber);
    }

    private void deleteWithIdNumber(Connection conn, String sql, String idNumber) throws Exception {
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, idNumber.trim());
            stmt.executeUpdate();
        }
    }

    private boolean personExists(Connection conn, String idNumber) throws Exception {
        return exists(conn, "SELECT 1 FROM person WHERE IDNumber = ?", idNumber);
    }

    private boolean memberExists(Connection conn, String idNumber) throws Exception {
        return exists(conn, "SELECT 1 FROM member WHERE IDNumber = ?", idNumber);
    }

    private boolean staffExists(Connection conn, String idNumber) throws Exception {
        return exists(conn, "SELECT 1 FROM staff WHERE IDNumber = ?", idNumber);
    }

    private boolean exists(Connection conn, String sql, String value) throws Exception {
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, value.trim());

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void addUpdate(List<String> updates, String column, String value) {
        if (!isBlank(value)) {
            updates.add(column + " = ?");
        }
    }

    private int setIfPresent(PreparedStatement stmt, int index, String value) throws Exception {
        if (!isBlank(value)) {
            stmt.setString(index++, value.trim());
        }

        return index;
    }

    private String value(Map<String, Object> row, String key) {
        Object value = row.get(key);
        return value == null ? "" : value.toString();
    }

    private void require(String value, String fieldName) {
        if (isBlank(value)) {
            throw new RuntimeException(fieldName + " is required.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}