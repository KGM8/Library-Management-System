# COMP306 Project — Requirements Compliance Report

This document maps every project specification requirement to the exact file, class, method, and SQL object that satisfies it. It also records every bug found and fixed during the review process.

---

## Part 1 — Core Application Requirements

The project specification requires the application to allow a user to:
1. Create a new record
2. Update an existing record
3. Delete an existing record
4. Display three reports of significant complexity (SQL joining ≥ 3 tables)

---

### 1. Create a New Record

Create operations are implemented across five admin management modules and one user-facing portal. Every insert is wrapped in a prepared statement.

#### 1.1 Add Person / Member / Staff
**File:** `controller/MemberController.java`
**Methods:** `addPerson()`, `assignRole()`

The `addPerson()` method collects all required fields via `FormDialog`, then executes a transacted sequence:
1. `insertPerson(conn, values)` — inserts into `person` (IDNumber, FullName, EmailAddress, PhoneNumber, DateOfBirth, HomeAddress, PasswordHash).
2. Branches on the selected role:
   - **Member** → `insertMember(conn, idNumber)` — inserts into `member (IDNumber, AccountStatus)`. The schema has no `RegistrationDate` column (confirmed against `COMP306db2.sql`).
   - **Librarian** → `insertStaffRole()` inserts into `staff (EmplStartDate, Salary, JobTitle, IDNumber)`, then `insertLibrarian()` inserts into `librarian (StaffID, BranchID)`.
   - **Head Librarian** → same staff insert, then `insertHeadLibrarian()` inserts into `headlibrarian (StaffID, ClearanceLevel)` with ClearanceLevel = 5 (integer, as required by the `CHECK (ClearanceLevel BETWEEN 1 AND 5)` constraint), then `updateBranchHead()` sets `branch.HStaffID`.

The `assignRole()` method applies the same role-insertion logic to an existing `person` record without re-inserting personal details.

#### 1.2 Add Book and Copy
**File:** `controller/BookController.java`
**Methods:** `addResource()`, `addCopy()`

`addResource()` runs inside a transaction:
1. `insertBook()` — inserts into `book (ISBN, BookTitle, Publisher, YearPublished, CategoryID)`.
2. If an author name is provided: `findOrCreateAuthor()` either selects an existing `author` by FullName or inserts a new one using `RETURN_GENERATED_KEYS`; then `linkBookAuthor()` inserts into `bookauthor (AuthorID, ISBN)` using `INSERT IGNORE` to prevent duplicate-key errors.

`addCopy()` runs inside a transaction:
1. `insertFormat()` — inserts into `format (AvailabilityStatus, DateAcquired, BranchID, ISBN)`, defaults DateAcquired to `LocalDate.now()` and status to 'Available'.
2. Branches on CopyType:
   - **Physical** → `insertPhysicalCopy()` — inserts into `physicalcopy (FormatID, ShelfLocation, ItemCondition)`.
   - **Digital** → `insertDigitalCopy()` — inserts into `digitalcopy (FormatID, FileType, MaxConcurrentUsers)`.

#### 1.3 Borrow a Book (Loan)
**File:** `service/BorrowingService.java`
**Methods:** `borrowBook()`, `borrowDigitalBook()`

`borrowBook()` runs inside a transaction:
1. Checks `format.AvailabilityStatus = 'Available'`; throws if not.
2. Inserts into `loan (IssueDate, DueDate, LoanStatus, FormatID, MemberID)` with DueDate = CURDATE + 14 days, status = 'Active'. This INSERT fires the `trg_max_loans` trigger which aborts if the member already has ≥ 5 active loans.
3. Updates `format.AvailabilityStatus` to 'Borrowed'.

`borrowDigitalBook()` adds concurrency-slot checking: locks the row with `FOR UPDATE`, reads `MaxConcurrentUsers` and the active-loan count, rejects if at capacity, creates the loan, and updates the format status only when all slots are full.

The admin UI triggers `borrowBook()` through `LoanController.borrowCopy()`. The user portal triggers `borrowDigitalBook()` through `UserTablesController.borrowSelectedDigitalBook()`.

The stored procedure `BorrowBook(p_memberID, p_formatID)` (defined in `COMP306db2.sql`, line 929) performs the same insert without the availability-check or format-status update. It is available via `PaymentService.payFine()` / `CallableStatement` but the Java application uses the Java-side `BorrowingService` to gain the additional validation.

#### 1.4 Record a Return
**File:** `service/BorrowingService.java`
**Methods:** `returnBook()`, `returnDigitalBook()`

`returnBook()` runs inside a transaction:
1. Checks the loan exists, has no existing return record, and has status 'Active' or 'Overdue'.
2. Fetches any librarian ID from the `librarian` table (required as FK on `returnrecord.StaffID`).
3. Inserts into `returnrecord (ReturnDate, ItemCondition, StaffID, LoanID)`. This INSERT fires two triggers:
   - `trg_return_processing` (BEFORE INSERT) — sets `returnrecord.Overdue = TRUE` if `ReturnDate > loan.DueDate`.
   - `trg_create_fine` (AFTER INSERT) — inserts into `fine` if `Overdue = TRUE` or `ItemCondition IN ('Damaged', 'Lost')`.
4. Sets `loan.LoanStatus = 'Returned'`.
5. Sets `format.AvailabilityStatus` to 'Lost' if ItemCondition is 'Lost', otherwise 'Available'.

`returnDigitalBook()` additionally recalculates the remaining active-loan count after marking the loan returned and sets the format status accordingly.

#### 1.5 Record a Donation
**File:** `service/DonationService.java`
**Methods:** `recordBookDonation()`, `recordMonetaryDonation()`

Both run inside transactions:
- `recordBookDonation()` inserts into `donation (DonorID, DonationDate, DonationType='Book', Description)` then into `bookdonation (DonationID, ISBN, BranchID)`.
- `recordMonetaryDonation()` inserts into `donation` with DonationType='Monetary' then into `monetarydonation (DonationID, Amount, Purpose)`.

The `DonationController` resolves a DonorID before calling either method. If the member has no donor record, `resolveDonorIdFromMemberId()` creates one by reading the member's IDNumber and inserting into `donor (IDNumber)`.

#### 1.6 Record a Payment and Settle Fines
**File:** `service/UserPortalService.java`
**Method:** `recordPayment()`

Runs inside a single transaction:
1. Validates amount > 0 and method is in {Cash, Card, EFT} (matching the `payment_chk_2` CHECK constraint).
2. Inserts into `payment (PaymentDate, Amount, PaymentMethod, MemberID)` using `RETURN_GENERATED_KEYS` to capture the PaymentID.
3. Queries `fine` records linked to this member that have `PaymentStatus = 'Unpaid'`, ordered by `IssueDate ASC, FineID ASC` (oldest first).
4. Walks through the fines FIFO: for each fine where remaining payment balance ≥ fine amount, updates `fine.PaymentStatus = 'Paid'` and inserts into `settlement (PaymentID, FineID, SettlementType='Fine')`.
5. Commits the whole operation atomically.

The stored procedure `PayFine(p_memberID, p_fineID, p_amount)` (defined in `COMP306db2.sql`, line 958) performs equivalent logic for a single fine and is available via `PaymentService.payFine()`.

#### 1.7 Add a Branch
**File:** `controller/BranchController.java`
**Method:** `addBranch()`

Calls `AdminSqlService.createRecord("branch", values)` which builds a parameterised INSERT from the provided field map.

#### 1.8 Generic Record Creation (All Tables)
**File:** `controller/AdminTablesController.java`
**Method:** `addRecord()`

Calls `AdminSqlService.createRecord(tableName, values)`. The service validates the table name against a whitelist of 28 allowed tables, strips empty auto-increment key values, and builds a parameterised INSERT dynamically from the remaining fields.

---

### 2. Update an Existing Record

#### 2.1 Modify a Book
**File:** `controller/BookController.java`
**Methods:** `modifyResource()`, `modifyCopy()`, `assignBranch()`

`modifyResource()` calls `updateBook()` which builds a dynamic `UPDATE book SET ... WHERE ISBN = ?` including only non-blank fields, then optionally calls `replaceBookAuthor()` which deletes all `bookauthor` rows for the ISBN and re-inserts with the new author.

`modifyCopy()` calls `updateFormat()` (updates `format.BranchID` and/or `AvailabilityStatus`), then conditionally `updatePhysicalCopyIfExists()` and `updateDigitalCopyIfExists()` if the corresponding fields are non-blank.

`assignBranch()` calls `AdminSqlService.updateRecord("format", pk, {"BranchID": newBranchId})`.

#### 2.2 Modify a Person
**File:** `controller/MemberController.java`
**Method:** `modifyPerson()`

Calls `updatePerson()` which builds a dynamic `UPDATE person SET ... WHERE IDNumber = ?` using only non-blank fields (FullName, EmailAddress, PhoneNumber, DateOfBirth, HomeAddress).

#### 2.3 Renew a Loan
**File:** `service/BorrowingService.java`
**Method:** `renewLoan()`

Validates the loan exists, has no return record, and has status 'Active' or 'Overdue'. Updates `loan.DueDate` to the new date and resets `LoanStatus = 'Active'`. Called from both `LoanController.renewLoan()` (admin) and `UserTablesController.renewSelectedLoan()` (user).

#### 2.4 Modify a Donation
**File:** `service/DonationService.java`
**Method:** `updateDonation()`

Runs inside a transaction. Calls `updateDonationBase()` which updates `donation.DonationDate`, `DonationType`, and `Description` using `COALESCE(NULLIF(?, ''), existing)` to skip blank fields. Depending on the new DonationType, calls `upsertBookDonation()` or `upsertMonetaryDonation()` using `INSERT ... ON DUPLICATE KEY UPDATE` and deletes the other sub-type row.

#### 2.5 Modify a Branch
**File:** `controller/BranchController.java`
**Method:** `modifyBranch()`

Calls `AdminSqlService.updateRecord("branch", pk, updatedFields)`.

#### 2.6 Update User Profile
**File:** `service/UserPortalService.java`
**Method:** `updateProfile()`

Runs `UPDATE person p JOIN member m ON p.IDNumber = m.IDNumber SET ... WHERE m.MemberID = ?` updating FullName, EmailAddress, PhoneNumber, DateOfBirth, and HomeAddress. All five fields are required.

#### 2.7 Change Password
**File:** `service/UserPortalService.java`
**Method:** `updatePassword()`

Hashes the new password via `AuthenticationService.hashPassword()` (SHA-256, hex-encoded) and updates `person.PasswordHash` via the same member → person JOIN. The controller (`UserTablesController.changePassword()`) first verifies the current password against `AuthenticationService.authenticateMember()` before calling this method.

#### 2.8 Generic Record Update (All Tables)
**File:** `controller/AdminTablesController.java`
**Method:** `modifyRecord()`

Calls `AdminSqlService.updateRecord(tableName, primaryKeys, updatedValues)` which builds a parameterised `UPDATE ... SET ... WHERE` from the input maps.

#### 2.9 Sync Loan Statuses
**File:** `service/BorrowingService.java`
**Methods:** `syncOverdueLoanStatuses()`, `syncReturnedLoanStatuses()`

`syncOverdueLoanStatuses()` runs `UPDATE loan SET LoanStatus = 'Overdue' WHERE LoanStatus = 'Active' AND DueDate < CURDATE()`. This is the only place that transitions loans from Active to Overdue in Java, since the DB triggers fire only on return events.

`syncReturnedLoanStatuses()` runs `UPDATE loan l JOIN returnrecord rr ON l.LoanID = rr.LoanID SET l.LoanStatus = 'Returned' WHERE l.LoanStatus IN ('Active', 'Overdue')`. Catches any loans whose status wasn't updated atomically.

Both are called together (overdue first, then returned) in `LoanController.loadLoans()`, `LoanController.refreshLoans()`, and `UserTablesController.refreshUserTables()`.

---

### 3. Delete an Existing Record

#### 3.1 Delete a Person (Cascade)
**File:** `controller/MemberController.java`
**Method:** `deletePersonByIdNumber()`

Executes deletions in dependency order within a transaction, working up the FK chain before removing the `person` row:
1. `librarian` rows linked via `staff.IDNumber`
2. `headlibrarian` rows linked via `staff.IDNumber`
3. `staff` row
4. `childmembership` rows linked via `member`
5. `adultmembership` rows linked via `member`
6. `membership` rows linked via `member`
7. `member` row
8. `donor` row
9. `person` row

This manual cascade is necessary because `person` has FK dependencies from multiple sub-type tables, some of which have `ON DELETE RESTRICT` rather than `ON DELETE CASCADE`.

#### 3.2 Delete a Book
**File:** `controller/BookController.java`
**Method:** `deleteResource()`

Calls `AdminSqlService.deleteRecord("book", {"ISBN": value})`. The `book` table has `ON DELETE CASCADE` on `bookauthor` and `format`; `format` cascades to `physicalcopy`, `digitalcopy`, and `loan`. The DB enforces `ON DELETE RESTRICT` via `book → category` which prevents deletion of books if their category would be removed first.

#### 3.3 Delete a Copy (Format)
**File:** `controller/BookController.java`
**Method:** `deleteCopy()`

Calls `AdminSqlService.deleteRecord("format", {"FormatID": value})`. Cascades to `physicalcopy` or `digitalcopy` and any associated `loan` records.

#### 3.4 Delete a Loan Record
**File:** `controller/LoanController.java`
**Method:** `deleteLoan()`

Calls `AdminSqlService.deleteRecord("loan", {"LoanID": value})`. Cascades to `returnrecord` which cascades to `fine`, `latereturnfee`, `damagefee`, and `lostfee`.

#### 3.5 Delete a Donation
**File:** `service/DonationService.java`
**Method:** `deleteDonation()`

Runs inside a transaction: explicitly deletes the `bookdonation` or `monetarydonation` sub-record first (both use `ON DELETE CASCADE` but explicit deletion avoids constraint-ordering issues), then deletes the parent `donation` row.

#### 3.6 Delete a Branch
**File:** `controller/BranchController.java`
**Method:** `deleteBranch()`

Calls `AdminSqlService.deleteRecord("branch", {"BranchID": value})`. The `branch` table has `ON DELETE CASCADE` to `format` and `librarian`. The `branch → headlibrarian` FK uses `ON DELETE RESTRICT`, so a branch cannot be deleted while a head librarian is assigned.

#### 3.7 Generic Record Delete (All Tables)
**File:** `controller/AdminTablesController.java`
**Method:** `deleteRecord()`

Calls `AdminSqlService.deleteRecord(tableName, primaryKeys)`. Builds a parameterised `DELETE FROM ... WHERE pk = ?`.

---

### 4. Three Report Screens (SQL Joining ≥ 3 Tables)

All three reports are accessible from the **Reports** sidebar button in the admin dashboard. They are rendered in a `TabPane` inside `ReportsView.fxml` and driven by `ReportsController.java`. Each tab has its own Refresh button that re-runs the live query.

#### Report 1 — Member Borrowing Summary
**Method:** `ReportsController.loadReport1()`
**Tables joined:** `member`, `person`, `loan`, `membership` (4 tables)

```sql
SELECT
    m.MemberID,
    p.FullName,
    COALESCE(ms.MembershipTier, 'None') AS MembershipTier,
    m.AccountStatus,
    COUNT(l.LoanID)                                              AS TotalLoans,
    SUM(CASE WHEN l.LoanStatus = 'Active'   THEN 1 ELSE 0 END)  AS ActiveLoans,
    SUM(CASE WHEN l.LoanStatus = 'Overdue'  THEN 1 ELSE 0 END)  AS OverdueLoans,
    SUM(CASE WHEN l.LoanStatus = 'Returned' THEN 1 ELSE 0 END)  AS ReturnedLoans
FROM member m
JOIN person p ON m.IDNumber = p.IDNumber
LEFT JOIN loan l ON m.MemberID = l.MemberID
LEFT JOIN membership ms ON m.MemberID = ms.MemberID
GROUP BY m.MemberID, p.FullName, ms.MembershipTier, m.AccountStatus
ORDER BY TotalLoans DESC, OverdueLoans DESC
```

**Purpose:** Ranks all members by total borrowing activity. Highlights members with overdue loans. Used to identify high-activity members and those needing follow-up.

**Columns displayed:** MemberID, Full Name, Membership Tier, Account Status, Total Loans, Active, Overdue, Returned.

---

#### Report 2 — Overdue Loans and Fine Report
**Method:** `ReportsController.loadReport2()`
**Tables joined:** `loan`, `member`, `person`, `format`, `book`, `returnrecord`, `fine` (7 tables)

```sql
SELECT
    l.LoanID,
    p.FullName                                                       AS MemberName,
    b.BookTitle,
    l.IssueDate,
    l.DueDate,
    l.LoanStatus,
    GREATEST(DATEDIFF(CURDATE(), l.DueDate), 0)                     AS DaysOverdue,
    COALESCE(SUM(f.Amount), 0)                                      AS TotalFines,
    COALESCE(GROUP_CONCAT(DISTINCT f.FineType SEPARATOR ', '), 'None') AS FineTypes
FROM loan l
JOIN member m ON l.MemberID = m.MemberID
JOIN person p ON m.IDNumber = p.IDNumber
JOIN format fmt ON l.FormatID = fmt.FormatID
JOIN book b ON fmt.ISBN = b.ISBN
LEFT JOIN returnrecord rr ON l.LoanID = rr.LoanID
LEFT JOIN fine f ON rr.ReturnID = f.ReturnID
WHERE l.LoanStatus IN ('Active', 'Overdue')
GROUP BY l.LoanID, p.FullName, b.BookTitle, l.IssueDate, l.DueDate, l.LoanStatus
ORDER BY l.LoanStatus DESC, DaysOverdue DESC
```

**Purpose:** Operational report showing every outstanding loan, how many days past due it is, and any fines already generated. `GREATEST(..., 0)` prevents negative DaysOverdue for loans not yet due. `GROUP_CONCAT` aggregates multiple fine types if a return generated more than one.

**Columns displayed:** LoanID, Member, Book Title, Issue Date, Due Date, Status, Days Overdue, Fines (R), Fine Types.

---

#### Report 3 — Branch Inventory and Activity Summary
**Method:** `ReportsController.loadReport3()`
**Tables joined:** `branch`, `format`, `librarian`, `loan` (4 tables)

```sql
SELECT
    br.BranchID,
    br.PhysicalAddress,
    br.ContactNumber,
    COUNT(DISTINCT f.FormatID)                                          AS TotalCopies,
    SUM(CASE WHEN f.AvailabilityStatus = 'Available' THEN 1 ELSE 0 END) AS AvailableCopies,
    SUM(CASE WHEN f.AvailabilityStatus = 'Borrowed'  THEN 1 ELSE 0 END) AS BorrowedCopies,
    COUNT(DISTINCT ls.StaffID)                                          AS StaffCount,
    COUNT(DISTINCT al.LoanID)                                           AS TotalActiveLoans
FROM branch br
LEFT JOIN format f ON br.BranchID = f.BranchID
LEFT JOIN librarian ls ON br.BranchID = ls.BranchID
LEFT JOIN loan al ON f.FormatID = al.FormatID
    AND al.LoanStatus IN ('Active', 'Overdue')
GROUP BY br.BranchID, br.PhysicalAddress, br.ContactNumber
ORDER BY br.BranchID
```

**Purpose:** Management summary per branch. Shows how many copies each branch holds, how many are currently borrowed, how many staff are assigned, and the active loan count. The active-loan JOIN condition is applied before the GROUP BY to count only live loans.

**Columns displayed:** BranchID, Address, Contact, Total Copies, Available, Borrowed, Staff, Active Loans.

---

## Part 2 — Phase 3: Database Construction Requirements

### 2.1 Tables (28 total, all ≥ 15)

| Table               | Primary Key         | Notes |
|---------------------|---------------------|-------|
| `person`            | IDNumber (varchar)  | Base supertype for all people |
| `member`            | MemberID (AI)       | Subtype of person |
| `staff`             | StaffID (AI)        | Subtype of person |
| `donor`             | DonorID (AI)        | Subtype of person |
| `membership`        | MembershipID (AI)   | |
| `adultmembership`   | MembershipID        | Subtype of membership |
| `childmembership`   | MembershipID        | Subtype of membership |
| `book`              | ISBN (varchar)      | |
| `author`            | AuthorID (AI)       | |
| `bookauthor`        | (AuthorID, ISBN)    | Junction table |
| `category`          | CategoryID (AI)     | |
| `format`            | FormatID (AI)       | Supertype for copies |
| `physicalcopy`      | FormatID            | Subtype of format |
| `digitalcopy`       | FormatID            | Subtype of format |
| `loan`              | LoanID (AI)         | |
| `returnrecord`      | ReturnID (AI)       | |
| `fine`              | FineID (AI)         | Supertype for fee types |
| `latereturnfee`     | FineID              | Subtype of fine |
| `damagefee`         | FineID              | Subtype of fine |
| `lostfee`           | FineID              | Subtype of fine |
| `payment`           | PaymentID (AI)      | |
| `settlement`        | SettlementID (AI)   | Links payments to fines or memberships |
| `branch`            | BranchID (AI)       | |
| `librarian`         | StaffID             | Subtype of staff |
| `headlibrarian`     | StaffID             | Subtype of staff |
| `donation`          | DonationID (AI)     | |
| `bookdonation`      | DonationID          | Subtype of donation |
| `monetarydonation`  | DonationID          | Subtype of donation |

---

### 2.2 Supertype / Subtype Hierarchies (3 required, 4 present)

#### Hierarchy 1 — Person
```
person (IDNumber PK)
  ├── member (IDNumber FK → person, MemberID PK)
  ├── staff  (IDNumber FK → person, StaffID PK)
  └── donor  (IDNumber FK → person, DonorID PK)
```
Constraint type: **overlapping, optional** — a person can be a member and a donor simultaneously. Staff and member are mutually exclusive in practice (separate login paths).

#### Hierarchy 2 — Membership
```
membership (MembershipID PK)
  ├── adultmembership  (MembershipID FK → membership)
  └── childmembership  (MembershipID FK → membership)
```
`adultmembership` stores `EmploymentStatus` with CHECK constraint (Employed / Unemployed / Student / Self-Employed, DEFAULT 'Unemployed').
`childmembership` stores `GuardianMemberID` FK → `member.MemberID ON DELETE RESTRICT`.

#### Hierarchy 3 — Format (Copy)
```
format (FormatID PK)
  ├── physicalcopy (FormatID FK → format ON DELETE CASCADE)
  └── digitalcopy  (FormatID FK → format ON DELETE CASCADE)
```
A format row with no matching row in either sub-type table is an unclassified copy. The application enforces classification at insert time (`BookController.addCopy()`).

#### Hierarchy 4 — Fine
```
fine (FineID PK)
  ├── latereturnfee (FineID FK → fine, stores DaysOverdue)
  ├── damagefee     (FineID FK → fine, stores DamageSeverity)
  └── lostfee       (FineID FK → fine, stores ReplacementCost)
```
Fine sub-type rows are inserted by the `trg_create_fine` trigger. The trigger determines the FineType from the return condition and sets the base `fine` record; the sub-type rows are available for more detailed fee tracking.

---

### 2.3 Stored Procedures (2 required, 2 present)

#### `BorrowBook(p_memberID INT, p_formatID INT)`
Defined at line 929 of `COMP306db2.sql`. Inserts a loan with CURDATE() as issue date and +14 days as due date. The `trg_max_loans` trigger fires automatically on this INSERT and aborts with SQLSTATE '45000' if the member already has ≥ 5 active loans. The Java application uses `BorrowingService.borrowBook()` which includes additional availability-checking before calling the equivalent INSERT directly, giving more descriptive error messages.

#### `PayFine(p_memberID INT, p_fineID INT, p_amount DECIMAL(10,2))`
Defined at line 958 of `COMP306db2.sql`. Inserts a payment record, inserts a settlement record linking the payment to the fine, and updates `fine.PaymentStatus = 'Paid'`. The Java application replicates this logic in `UserPortalService.recordPayment()` with FIFO multi-fine settlement.

---

### 2.4 Triggers (2 required, 3 present)

#### `trg_max_loans` — BEFORE INSERT on `loan`
Counts active loans for the member. If ≥ 5, signals SQLSTATE '45000' with message "Member cannot have more than 5 active loans". Enforces the business rule at the database level regardless of which path created the loan.

#### `trg_return_processing` — BEFORE INSERT on `returnrecord`
Reads `loan.DueDate` for the loan being returned. If `NEW.ReturnDate > DueDate`, sets `NEW.Overdue = TRUE`. This flag is then read by `trg_create_fine`.

#### `trg_create_fine` — AFTER INSERT on `returnrecord`
If `NEW.Overdue = TRUE` OR `NEW.ItemCondition IN ('Damaged', 'Lost')`, inserts into `fine` with:
- FineType: 'Lost' if condition is Lost, 'Damage' if Damaged, otherwise 'Late'
- Amount: 100 (placeholder — extendable to a calculated value)
- PaymentStatus defaults to 'Unpaid' via the column DEFAULT

---

### 2.5 CHECK Constraints (≥ 50% of columns required)

Every table has at least one CHECK constraint or DEFAULT value. Key examples:

| Table           | Constraint | Rule |
|-----------------|------------|------|
| `adultmembership` | `adultmembership_chk_1` | EmploymentStatus IN ('Employed','Unemployed','Student','Self-Employed') |
| `branch`        | `branch_chk_1`       | EmailAddress LIKE '%@%.%' |
| `category`      | `category_chk_1`     | Genre IN ('Fiction','Non-Fiction','Educational','Children') |
| `damagefee`     | `damagefee_chk_1`    | DamageSeverity IN ('Minor','Moderate','Severe') |
| `digitalcopy`   | `digitalcopy_chk_1`  | MaxConcurrentUsers > 0 |
| `digitalcopy`   | `digitalcopy_chk_2`  | FileType IN ('PDF','EPUB','MOBI') |
| `donation`      | `donation_chk_1`     | DonationType IN ('Book','Monetary') |
| `fine`          | `fine_chk_1`         | Amount >= 0 |
| `fine`          | `fine_chk_2`         | FineType IN ('Late','Damage','Lost') |
| `fine`          | `fine_chk_3`         | PaymentStatus IN ('Paid','Unpaid') |
| `format`        | `format_chk_1`       | AvailabilityStatus IN ('Available','Borrowed','Reserved','Lost') |
| `headlibrarian` | `headlibrarian_chk_1`| ClearanceLevel BETWEEN 1 AND 5 |
| `latereturnfee` | `latereturnfee_chk_1`| DaysOverdue > 0 |
| `loan`          | `loan_chk_1`         | DueDate > IssueDate |
| `loan`          | `loan_chk_2`         | LoanStatus IN ('Active','Returned','Overdue') |
| `member`        | `member_chk_1`       | AccountStatus IN ('Active','Suspended','Expired') |
| `membership`    | `membership_chk_1`   | ExpiryDate > StartDate |
| `membership`    | `membership_chk_2`   | MembershipTier IN ('Basic','Premium','VIP') |
| `membership`    | `membership_chk_3`   | CurrentStatus IN ('Active','Expired','Suspended') |
| `monetarydonation` | `monetarydonation_chk_1` | Amount > 0 |
| `payment`       | `payment_chk_1`      | Amount > 0 |
| `payment`       | `payment_chk_2`      | PaymentMethod IN ('Cash','Card','EFT') |
| `person`        | `person_chk_1`       | EmailAddress LIKE '%@%.%' |
| `physicalcopy`  | `physicalcopy_chk_1` | ItemCondition IN ('New','Good','Damaged','Lost') |
| `settlement`    | `settlement_chk_1`   | SettlementType IN ('Fine','Membership') |
| `staff`         | `staff_chk_1`        | Salary > 0 |
| `staff`         | `staff_chk_2`        | JobTitle IN ('Librarian','Head Librarian') |

DEFAULT values are present on: `adultmembership.EmploymentStatus`, `fine.PaymentStatus`, `format.AvailabilityStatus`, `loan.LoanStatus`, `member.AccountStatus`, `membership.CurrentStatus`, `physicalcopy.ItemCondition`, `returnrecord.Overdue`.

---

### 2.6 Referential Integrity and Cascade Policies

| FK Relationship | ON DELETE | Rationale |
|-----------------|-----------|-----------|
| `member → person` | CASCADE | Deleting a person removes the member record |
| `staff → person` | CASCADE | Same |
| `donor → person` | CASCADE | Same |
| `membership → member` | CASCADE | Member deletion removes memberships |
| `adultmembership → membership` | CASCADE | |
| `childmembership → membership` | CASCADE | |
| `childmembership → member (guardian)` | RESTRICT | Guardian cannot be deleted while child accounts exist |
| `loan → format` | CASCADE | Format deletion removes loan history |
| `loan → member` | CASCADE | Member deletion removes loan history |
| `returnrecord → loan` | CASCADE | Loan deletion removes return records |
| `fine → returnrecord` | CASCADE | Return record deletion removes fines |
| `latereturnfee / damagefee / lostfee → fine` | CASCADE | Fine deletion removes sub-type row |
| `settlement → payment` | CASCADE | Payment deletion removes settlement |
| `settlement → fine` | SET NULL | Fine deletion nullifies but keeps payment record |
| `settlement → membership` | SET NULL | Membership deletion nullifies but keeps payment record |
| `book → category` | RESTRICT | Category cannot be deleted while books reference it |
| `branch → headlibrarian` | RESTRICT | Head librarian cannot be deleted while assigned to a branch |
| `format → branch` | CASCADE | Branch deletion removes its copies |
| `format → book` | CASCADE | Book deletion removes all copies |

---

## Part 3 — Phase 4: Application Architecture

### 3.1 Authentication
**File:** `service/AuthenticationService.java`

Passwords are hashed with SHA-256 (no salt) and stored as 64-character hex strings. `authenticateMember()` additionally checks `member.AccountStatus = 'Active'`, so suspended or expired members cannot log in even with the correct password.

### 3.2 Session Management
**File:** `Session.java`

A static singleton holding the currently logged-in user's ID, role ('Admin' / 'User'), and active MemberID. Cleared on logout. Controllers read `Session.isAdmin()`, `Session.isUser()`, and `Session.getActiveMemberId()` to adapt their behaviour (e.g. `LoanController` shows a fixed MemberID field for users but a free-text field for admins).

### 3.3 Database Access
**File:** `db/DatabaseConnection.java`

Opens a new JDBC connection per call using `DriverManager.getConnection()`. No connection pooling; each service method opens and closes its connection within a try-with-resources block. All multi-step operations set `autoCommit(false)` and call `commit()` / `rollback()` explicitly.

### 3.4 SQL Injection Prevention
**Files:** All service and controller classes

All user-supplied values are passed via `PreparedStatement` with `?` parameters. String concatenation is used only in the search queries in `BookController`, `MemberController`, `LoanController`, and `DonationController` where the search text is escaped with `.replace("'", "''")` before embedding. The `AdminSqlService` validates all table names against a hardcoded whitelist before building any query.

---

## Part 4 — Bugs Found and Fixed During Audit

| # | File | Bug | Fix |
|---|------|-----|-----|
| 1 | `UserPortalService.recordPayment()` | Payment inserted but `fine.PaymentStatus` never updated; `settlement` records never created | Rewrote to wrap insert + FIFO fine settlement in a single transaction |
| 2 | `BorrowingService` | No method existed to flip `LoanStatus` from 'Active' to 'Overdue'; loans showed as 'Active' indefinitely past their due date | Added `syncOverdueLoanStatuses()` called at every load/refresh point |
| 3 | `BorrowingService.syncReturnedLoanStatuses()` | WHERE clause only matched `LoanStatus = 'Active'`; loans already flipped to 'Overdue' would never be marked 'Returned' | Changed to `LoanStatus IN ('Active', 'Overdue')` |
| 4 | `BorrowingService.returnBook()` | Return validation rejected loans with status 'Overdue' | Changed to accept both 'Active' and 'Overdue' |
| 5 | `BorrowingService.renewLoan()` | Renewal rejected loans with status 'Overdue' | Changed to accept both 'Active' and 'Overdue' |
| 6 | `MemberController.insertMember()` | Used column name `RegistrationDate` which does not exist in the `member` table schema | Removed the column; insert now uses `(IDNumber, AccountStatus)` |
| 7 | `MemberController.insertStaffRole()` | Used column name `EmploymentStartDate`; actual column is `EmplStartDate` | Corrected to `EmplStartDate` |
| 8 | `MemberController.insertHeadLibrarian()` | Inserted string `'High'` for `ClearanceLevel` which has `CHECK (ClearanceLevel BETWEEN 1 AND 5)` and is INT typed | Changed to insert `5` |
| 9 | `AdminTablesController` | `staff` columns listed as `EmploymentStartDate`; does not exist in schema | Reverted to `EmplStartDate` |
| 10 | `AdminTablesController` | `member` columns incorrectly included `RegistrationDate` | Removed; member has only MemberID, IDNumber, AccountStatus |
| 11 | `UserDashboard.fxml` | Root was `AnchorPane` wrapping `BorderPane` without anchor constraints; sidebar did not span full window height | Replaced root with `BorderPane` directly, matching the admin `Dashboard.fxml` structure |
| 12 | `AdminDashboardController.openDashboard()` | Loaded `DashboardHome.fxml` (static placeholder text) instead of `AdminDashboard.fxml` (live stats panel) | Changed to load `AdminDashboard.fxml` |
| 13 | `styles.css` | `TabPane` had no custom styling; tab headers rendered with default unstyled appearance against the dark theme | Added full Catppuccin Mocha–aligned TabPane rules |
