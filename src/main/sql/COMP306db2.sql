CREATE DATABASE  IF NOT EXISTS `comp306` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `comp306`;
-- MySQL dump 10.13  Distrib 8.0.45, for Win64 (x86_64)
--
-- Host: localhost    Database: comp306
-- ------------------------------------------------------
-- Server version	8.0.45

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `adultmembership`
--

DROP TABLE IF EXISTS `adultmembership`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `adultmembership` (
  `MembershipID` int NOT NULL,
  `EmploymentStatus` varchar(50) DEFAULT 'Unemployed',
  PRIMARY KEY (`MembershipID`),
  CONSTRAINT `adultmembership_ibfk_1` FOREIGN KEY (`MembershipID`) REFERENCES `membership` (`MembershipID`) ON DELETE CASCADE,
  CONSTRAINT `adultmembership_chk_1` CHECK ((`EmploymentStatus` in (_utf8mb4'Employed',_utf8mb4'Unemployed',_utf8mb4'Student',_utf8mb4'Self-Employed')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `adultmembership`
--

LOCK TABLES `adultmembership` WRITE;
/*!40000 ALTER TABLE `adultmembership` DISABLE KEYS */;
INSERT INTO `adultmembership` VALUES (1,'Employed'),(2,'Student'),(5,'Employed');
/*!40000 ALTER TABLE `adultmembership` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `author`
--

DROP TABLE IF EXISTS `author`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `author` (
  `AuthorID` int NOT NULL AUTO_INCREMENT,
  `FullName` varchar(100) NOT NULL,
  `Nationality` varchar(50) DEFAULT NULL,
  `DateOfBirth` date DEFAULT NULL,
  PRIMARY KEY (`AuthorID`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `author`
--

LOCK TABLES `author` WRITE;
/*!40000 ALTER TABLE `author` DISABLE KEYS */;
INSERT INTO `author` VALUES (1,'J.K. Rowling','British','1965-07-31'),(2,'J.R.R. Tolkien','British','1892-01-03'),(3,'Robert Martin','American','1952-12-05'),(4,'Mark Allen','American','1970-06-10'),(5,'Jane Doe','South African','1980-08-08'),(6,'John Writer','Canadian','1975-09-09');
/*!40000 ALTER TABLE `author` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `book`
--

DROP TABLE IF EXISTS `book`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `book` (
  `ISBN` varchar(20) NOT NULL,
  `BookTitle` varchar(150) NOT NULL,
  `Publisher` varchar(100) DEFAULT NULL,
  `YearPublished` year NOT NULL,
  `CategoryID` int NOT NULL,
  PRIMARY KEY (`ISBN`),
  KEY `CategoryID` (`CategoryID`),
  CONSTRAINT `book_ibfk_1` FOREIGN KEY (`CategoryID`) REFERENCES `category` (`CategoryID`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `book`
--

LOCK TABLES `book` WRITE;
/*!40000 ALTER TABLE `book` DISABLE KEYS */;
INSERT INTO `book` VALUES ('ISBN001','Harry Potter','Bloomsbury',2001,1),('ISBN002','The Hobbit','HarperCollins',1937,1),('ISBN003','Clean Code','Prentice Hall',2008,2),('ISBN004','Data Structures','Pearson',2015,2),('ISBN005','Fairy Tales','KidsBooks',2010,3),('ISBN006','Algorithms','MIT Press',2009,2),('ISBN007','Math Basics','Oxford',2012,2),('ISBN008','Science 101','Cambridge',2018,2),('ISBN009','Stories for Kids','KidsBooks',2020,3),('ISBN010','History World','Penguin',2011,2);
/*!40000 ALTER TABLE `book` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bookauthor`
--

DROP TABLE IF EXISTS `bookauthor`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bookauthor` (
  `AuthorID` int NOT NULL,
  `ISBN` varchar(20) NOT NULL,
  PRIMARY KEY (`AuthorID`,`ISBN`),
  KEY `ISBN` (`ISBN`),
  CONSTRAINT `bookauthor_ibfk_1` FOREIGN KEY (`AuthorID`) REFERENCES `author` (`AuthorID`) ON DELETE CASCADE,
  CONSTRAINT `bookauthor_ibfk_2` FOREIGN KEY (`ISBN`) REFERENCES `book` (`ISBN`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bookauthor`
--

LOCK TABLES `bookauthor` WRITE;
/*!40000 ALTER TABLE `bookauthor` DISABLE KEYS */;
INSERT INTO `bookauthor` VALUES (1,'ISBN001'),(2,'ISBN002'),(3,'ISBN003'),(4,'ISBN004'),(5,'ISBN005'),(6,'ISBN006');
/*!40000 ALTER TABLE `bookauthor` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bookdonation`
--

DROP TABLE IF EXISTS `bookdonation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bookdonation` (
  `DonationID` int NOT NULL,
  `ISBN` varchar(20) NOT NULL,
  `BranchID` int NOT NULL,
  PRIMARY KEY (`DonationID`),
  KEY `ISBN` (`ISBN`),
  KEY `BranchID` (`BranchID`),
  CONSTRAINT `bookdonation_ibfk_1` FOREIGN KEY (`DonationID`) REFERENCES `donation` (`DonationID`) ON DELETE CASCADE,
  CONSTRAINT `bookdonation_ibfk_2` FOREIGN KEY (`ISBN`) REFERENCES `book` (`ISBN`) ON DELETE CASCADE,
  CONSTRAINT `bookdonation_ibfk_3` FOREIGN KEY (`BranchID`) REFERENCES `branch` (`BranchID`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bookdonation`
--

LOCK TABLES `bookdonation` WRITE;
/*!40000 ALTER TABLE `bookdonation` DISABLE KEYS */;
/*!40000 ALTER TABLE `bookdonation` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `branch`
--

DROP TABLE IF EXISTS `branch`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `branch` (
  `BranchID` int NOT NULL AUTO_INCREMENT,
  `HStaffID` int NOT NULL,
  `PhysicalAddress` varchar(255) NOT NULL,
  `EmailAddress` varchar(100) NOT NULL,
  `ContactNumber` varchar(15) NOT NULL,
  PRIMARY KEY (`BranchID`),
  UNIQUE KEY `HStaffID` (`HStaffID`),
  UNIQUE KEY `EmailAddress` (`EmailAddress`),
  CONSTRAINT `branch_ibfk_1` FOREIGN KEY (`HStaffID`) REFERENCES `headlibrarian` (`StaffID`) ON DELETE RESTRICT,
  CONSTRAINT `branch_chk_1` CHECK ((`EmailAddress` like _utf8mb4'%@%.%'))
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `branch`
--

LOCK TABLES `branch` WRITE;
/*!40000 ALTER TABLE `branch` DISABLE KEYS */;
INSERT INTO `branch` VALUES (1,1,'Durban Central','central@library.com','0311111111');
/*!40000 ALTER TABLE `branch` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `category`
--

DROP TABLE IF EXISTS `category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `category` (
  `CategoryID` int NOT NULL AUTO_INCREMENT,
  `CategoryName` varchar(100) NOT NULL,
  `Description` varchar(255) DEFAULT NULL,
  `Genre` varchar(50) NOT NULL,
  PRIMARY KEY (`CategoryID`),
  UNIQUE KEY `CategoryName` (`CategoryName`),
  CONSTRAINT `category_chk_1` CHECK ((`Genre` in (_utf8mb4'Fiction',_utf8mb4'Non-Fiction',_utf8mb4'Educational',_utf8mb4'Children')))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `category`
--

LOCK TABLES `category` WRITE;
/*!40000 ALTER TABLE `category` DISABLE KEYS */;
INSERT INTO `category` VALUES (1,'Fiction','Fiction books','Fiction'),(2,'Non-Fiction','Real world books','Non-Fiction'),(3,'Children','Kids books','Children');
/*!40000 ALTER TABLE `category` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `childmembership`
--

DROP TABLE IF EXISTS `childmembership`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `childmembership` (
  `MembershipID` int NOT NULL,
  `GuardianMemberID` int NOT NULL,
  PRIMARY KEY (`MembershipID`),
  KEY `GuardianMemberID` (`GuardianMemberID`),
  CONSTRAINT `childmembership_ibfk_1` FOREIGN KEY (`MembershipID`) REFERENCES `membership` (`MembershipID`) ON DELETE CASCADE,
  CONSTRAINT `childmembership_ibfk_2` FOREIGN KEY (`GuardianMemberID`) REFERENCES `member` (`MemberID`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `childmembership`
--

LOCK TABLES `childmembership` WRITE;
/*!40000 ALTER TABLE `childmembership` DISABLE KEYS */;
INSERT INTO `childmembership` VALUES (3,1),(6,1),(4,2);
/*!40000 ALTER TABLE `childmembership` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `damagefee`
--

DROP TABLE IF EXISTS `damagefee`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `damagefee` (
  `FineID` int NOT NULL,
  `DamageSeverity` varchar(20) NOT NULL,
  PRIMARY KEY (`FineID`),
  CONSTRAINT `damagefee_ibfk_1` FOREIGN KEY (`FineID`) REFERENCES `fine` (`FineID`) ON DELETE CASCADE,
  CONSTRAINT `damagefee_chk_1` CHECK ((`DamageSeverity` in (_utf8mb4'Minor',_utf8mb4'Moderate',_utf8mb4'Severe')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `damagefee`
--

LOCK TABLES `damagefee` WRITE;
/*!40000 ALTER TABLE `damagefee` DISABLE KEYS */;
INSERT INTO `damagefee` VALUES (2,'Moderate');
/*!40000 ALTER TABLE `damagefee` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `digitalcopy`
--

DROP TABLE IF EXISTS `digitalcopy`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `digitalcopy` (
  `FormatID` int NOT NULL,
  `FileType` varchar(10) NOT NULL,
  `MaxConcurrentUsers` int NOT NULL,
  PRIMARY KEY (`FormatID`),
  CONSTRAINT `digitalcopy_ibfk_1` FOREIGN KEY (`FormatID`) REFERENCES `format` (`FormatID`) ON DELETE CASCADE,
  CONSTRAINT `digitalcopy_chk_1` CHECK ((`MaxConcurrentUsers` > 0)),
  CONSTRAINT `digitalcopy_chk_2` CHECK ((`FileType` in (_utf8mb4'PDF',_utf8mb4'EPUB',_utf8mb4'MOBI')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `digitalcopy`
--

LOCK TABLES `digitalcopy` WRITE;
/*!40000 ALTER TABLE `digitalcopy` DISABLE KEYS */;
INSERT INTO `digitalcopy` VALUES (7,'PDF',5),(8,'PDF',3),(9,'EPUB',4),(10,'PDF',2);
/*!40000 ALTER TABLE `digitalcopy` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `donation`
--

DROP TABLE IF EXISTS `donation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `donation` (
  `DonationID` int NOT NULL AUTO_INCREMENT,
  `DonorID` int NOT NULL,
  `DonationDate` date NOT NULL,
  `DonationType` varchar(20) NOT NULL,
  `Description` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`DonationID`),
  KEY `DonorID` (`DonorID`),
  CONSTRAINT `donation_ibfk_1` FOREIGN KEY (`DonorID`) REFERENCES `donor` (`DonorID`) ON DELETE CASCADE,
  CONSTRAINT `donation_chk_1` CHECK ((`DonationType` in (_utf8mb4'Book',_utf8mb4'Monetary')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `donation`
--

LOCK TABLES `donation` WRITE;
/*!40000 ALTER TABLE `donation` DISABLE KEYS */;
/*!40000 ALTER TABLE `donation` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `donor`
--

DROP TABLE IF EXISTS `donor`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `donor` (
  `DonorID` int NOT NULL AUTO_INCREMENT,
  `IDNumber` varchar(20) NOT NULL,
  PRIMARY KEY (`DonorID`),
  UNIQUE KEY `IDNumber` (`IDNumber`),
  CONSTRAINT `donor_ibfk_1` FOREIGN KEY (`IDNumber`) REFERENCES `person` (`IDNumber`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `donor`
--

LOCK TABLES `donor` WRITE;
/*!40000 ALTER TABLE `donor` DISABLE KEYS */;
INSERT INTO `donor` VALUES (2,'780404004'),(1,'850303003');
/*!40000 ALTER TABLE `donor` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `fine`
--

DROP TABLE IF EXISTS `fine`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `fine` (
  `FineID` int NOT NULL AUTO_INCREMENT,
  `IssueDate` date NOT NULL,
  `FineType` varchar(20) NOT NULL,
  `Amount` decimal(10,2) NOT NULL,
  `PaymentStatus` varchar(20) DEFAULT 'Unpaid',
  `ReturnID` int NOT NULL,
  PRIMARY KEY (`FineID`),
  UNIQUE KEY `ReturnID` (`ReturnID`),
  CONSTRAINT `fine_ibfk_1` FOREIGN KEY (`ReturnID`) REFERENCES `returnrecord` (`ReturnID`) ON DELETE CASCADE,
  CONSTRAINT `fine_chk_1` CHECK ((`Amount` >= 0)),
  CONSTRAINT `fine_chk_2` CHECK ((`FineType` in (_utf8mb4'Late',_utf8mb4'Damage',_utf8mb4'Lost'))),
  CONSTRAINT `fine_chk_3` CHECK ((`PaymentStatus` in (_utf8mb4'Paid',_utf8mb4'Unpaid')))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `fine`
--

LOCK TABLES `fine` WRITE;
/*!40000 ALTER TABLE `fine` DISABLE KEYS */;
INSERT INTO `fine` VALUES (1,'2026-04-28','Late',100.00,'Unpaid',1),(2,'2026-04-28','Damage',100.00,'Unpaid',2),(3,'2026-04-28','Lost',100.00,'Unpaid',3);
/*!40000 ALTER TABLE `fine` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `format`
--

DROP TABLE IF EXISTS `format`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `format` (
  `FormatID` int NOT NULL AUTO_INCREMENT,
  `AvailabilityStatus` varchar(20) DEFAULT 'Available',
  `DateAcquired` date NOT NULL,
  `BranchID` int NOT NULL,
  `ISBN` varchar(20) NOT NULL,
  PRIMARY KEY (`FormatID`),
  KEY `BranchID` (`BranchID`),
  KEY `ISBN` (`ISBN`),
  CONSTRAINT `format_ibfk_1` FOREIGN KEY (`BranchID`) REFERENCES `branch` (`BranchID`) ON DELETE CASCADE,
  CONSTRAINT `format_ibfk_2` FOREIGN KEY (`ISBN`) REFERENCES `book` (`ISBN`) ON DELETE CASCADE,
  CONSTRAINT `format_chk_1` CHECK ((`AvailabilityStatus` in (_utf8mb4'Available',_utf8mb4'Borrowed',_utf8mb4'Reserved',_utf8mb4'Lost')))
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `format`
--

LOCK TABLES `format` WRITE;
/*!40000 ALTER TABLE `format` DISABLE KEYS */;
INSERT INTO `format` VALUES (1,'Available','2024-01-01',1,'ISBN001'),(2,'Available','2024-01-01',1,'ISBN002'),(3,'Available','2024-01-01',1,'ISBN003'),(4,'Available','2024-01-01',1,'ISBN004'),(5,'Available','2024-01-01',1,'ISBN005'),(6,'Available','2024-01-01',1,'ISBN006'),(7,'Available','2024-01-01',1,'ISBN007'),(8,'Available','2024-01-01',1,'ISBN008'),(9,'Available','2024-01-01',1,'ISBN009'),(10,'Available','2024-01-01',1,'ISBN010');
/*!40000 ALTER TABLE `format` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `headlibrarian`
--

DROP TABLE IF EXISTS `headlibrarian`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `headlibrarian` (
  `StaffID` int NOT NULL,
  `ClearanceLevel` int NOT NULL,
  PRIMARY KEY (`StaffID`),
  CONSTRAINT `headlibrarian_ibfk_1` FOREIGN KEY (`StaffID`) REFERENCES `staff` (`StaffID`) ON DELETE CASCADE,
  CONSTRAINT `headlibrarian_chk_1` CHECK (((`ClearanceLevel` >= 1) and (`ClearanceLevel` <= 5)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `headlibrarian`
--

LOCK TABLES `headlibrarian` WRITE;
/*!40000 ALTER TABLE `headlibrarian` DISABLE KEYS */;
INSERT INTO `headlibrarian` VALUES (1,5);
/*!40000 ALTER TABLE `headlibrarian` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `latereturnfee`
--

DROP TABLE IF EXISTS `latereturnfee`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `latereturnfee` (
  `FineID` int NOT NULL,
  `DaysOverdue` int NOT NULL,
  PRIMARY KEY (`FineID`),
  CONSTRAINT `latereturnfee_ibfk_1` FOREIGN KEY (`FineID`) REFERENCES `fine` (`FineID`) ON DELETE CASCADE,
  CONSTRAINT `latereturnfee_chk_1` CHECK ((`DaysOverdue` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `latereturnfee`
--

LOCK TABLES `latereturnfee` WRITE;
/*!40000 ALTER TABLE `latereturnfee` DISABLE KEYS */;
INSERT INTO `latereturnfee` VALUES (1,2);
/*!40000 ALTER TABLE `latereturnfee` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `librarian`
--

DROP TABLE IF EXISTS `librarian`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `librarian` (
  `StaffID` int NOT NULL,
  `BranchID` int NOT NULL,
  PRIMARY KEY (`StaffID`),
  KEY `BranchID` (`BranchID`),
  CONSTRAINT `librarian_ibfk_1` FOREIGN KEY (`StaffID`) REFERENCES `staff` (`StaffID`) ON DELETE CASCADE,
  CONSTRAINT `librarian_ibfk_2` FOREIGN KEY (`BranchID`) REFERENCES `branch` (`BranchID`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `librarian`
--

LOCK TABLES `librarian` WRITE;
/*!40000 ALTER TABLE `librarian` DISABLE KEYS */;
INSERT INTO `librarian` VALUES (2,1),(3,1),(4,1);
/*!40000 ALTER TABLE `librarian` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `loan`
--

DROP TABLE IF EXISTS `loan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `loan` (
  `LoanID` int NOT NULL AUTO_INCREMENT,
  `IssueDate` date NOT NULL,
  `DueDate` date NOT NULL,
  `LoanStatus` varchar(20) DEFAULT 'Active',
  `FormatID` int NOT NULL,
  `MemberID` int NOT NULL,
  PRIMARY KEY (`LoanID`),
  KEY `FormatID` (`FormatID`),
  KEY `MemberID` (`MemberID`),
  CONSTRAINT `loan_ibfk_1` FOREIGN KEY (`FormatID`) REFERENCES `format` (`FormatID`) ON DELETE CASCADE,
  CONSTRAINT `loan_ibfk_2` FOREIGN KEY (`MemberID`) REFERENCES `member` (`MemberID`) ON DELETE CASCADE,
  CONSTRAINT `loan_chk_1` CHECK ((`DueDate` > `IssueDate`)),
  CONSTRAINT `loan_chk_2` CHECK ((`LoanStatus` in (_utf8mb4'Active',_utf8mb4'Returned',_utf8mb4'Overdue')))
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `loan`
--

LOCK TABLES `loan` WRITE;
/*!40000 ALTER TABLE `loan` DISABLE KEYS */;
INSERT INTO `loan` VALUES (1,'2026-04-01','2026-04-10','Active',1,1),(2,'2026-04-02','2026-04-11','Active',2,1),(3,'2026-04-03','2026-04-12','Active',3,1),(4,'2026-04-04','2026-04-13','Active',4,1),(5,'2026-04-05','2026-04-14','Active',5,1);
/*!40000 ALTER TABLE `loan` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_max_loans` BEFORE INSERT ON `loan` FOR EACH ROW BEGIN
    DECLARE active_loans INT;

    SELECT COUNT(*)
    INTO active_loans
    FROM Loan
    WHERE MemberID = NEW.MemberID
      AND LoanStatus = 'Active';

    IF active_loans >= 5 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Member cannot have more than 5 active loans';
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `lostfee`
--

DROP TABLE IF EXISTS `lostfee`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `lostfee` (
  `FineID` int NOT NULL,
  `ReplacementCost` decimal(10,2) NOT NULL,
  PRIMARY KEY (`FineID`),
  CONSTRAINT `lostfee_ibfk_1` FOREIGN KEY (`FineID`) REFERENCES `fine` (`FineID`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lostfee`
--

LOCK TABLES `lostfee` WRITE;
/*!40000 ALTER TABLE `lostfee` DISABLE KEYS */;
INSERT INTO `lostfee` VALUES (3,300.00);
/*!40000 ALTER TABLE `lostfee` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `member`
--

DROP TABLE IF EXISTS `member`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `member` (
  `MemberID` int NOT NULL AUTO_INCREMENT,
  `IDNumber` varchar(20) NOT NULL,
  `AccountStatus` varchar(20) DEFAULT 'Active',
  PRIMARY KEY (`MemberID`),
  UNIQUE KEY `IDNumber` (`IDNumber`),
  CONSTRAINT `member_ibfk_1` FOREIGN KEY (`IDNumber`) REFERENCES `person` (`IDNumber`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `member_chk_1` CHECK ((`AccountStatus` in (_utf8mb4'Active',_utf8mb4'Suspended',_utf8mb4'Expired')))
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `member`
--

LOCK TABLES `member` WRITE;
/*!40000 ALTER TABLE `member` DISABLE KEYS */;
INSERT INTO `member` VALUES (1,'900101001','Active'),(2,'920202002','Active'),(3,'040505005','Active'),(4,'030606006','Suspended'),(5,'010707007','Active'),(6,'950909009','Active');
/*!40000 ALTER TABLE `member` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `membership`
--

DROP TABLE IF EXISTS `membership`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `membership` (
  `MembershipID` int NOT NULL AUTO_INCREMENT,
  `MemberID` int NOT NULL,
  `MembershipTier` varchar(20) NOT NULL,
  `StartDate` date NOT NULL,
  `ExpiryDate` date NOT NULL,
  `CurrentStatus` varchar(20) DEFAULT 'Active',
  PRIMARY KEY (`MembershipID`),
  KEY `MemberID` (`MemberID`),
  CONSTRAINT `membership_ibfk_1` FOREIGN KEY (`MemberID`) REFERENCES `member` (`MemberID`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `membership_chk_1` CHECK ((`ExpiryDate` > `StartDate`)),
  CONSTRAINT `membership_chk_2` CHECK ((`MembershipTier` in (_utf8mb4'Basic',_utf8mb4'Premium',_utf8mb4'VIP'))),
  CONSTRAINT `membership_chk_3` CHECK ((`CurrentStatus` in (_utf8mb4'Active',_utf8mb4'Expired',_utf8mb4'Suspended')))
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `membership`
--

LOCK TABLES `membership` WRITE;
/*!40000 ALTER TABLE `membership` DISABLE KEYS */;
INSERT INTO `membership` VALUES (1,1,'Basic','2025-01-01','2026-01-01','Active'),(2,2,'Premium','2025-01-01','2026-01-01','Active'),(3,3,'Basic','2025-01-01','2026-01-01','Active'),(4,4,'Basic','2025-01-01','2026-01-01','Active'),(5,5,'Premium','2025-01-01','2026-01-01','Active'),(6,6,'Basic','2025-01-01','2026-01-01','Active');
/*!40000 ALTER TABLE `membership` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `monetarydonation`
--

DROP TABLE IF EXISTS `monetarydonation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `monetarydonation` (
  `DonationID` int NOT NULL,
  `Amount` decimal(10,2) NOT NULL,
  `Purpose` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`DonationID`),
  CONSTRAINT `monetarydonation_ibfk_1` FOREIGN KEY (`DonationID`) REFERENCES `donation` (`DonationID`) ON DELETE CASCADE,
  CONSTRAINT `monetarydonation_chk_1` CHECK ((`Amount` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `monetarydonation`
--

LOCK TABLES `monetarydonation` WRITE;
/*!40000 ALTER TABLE `monetarydonation` DISABLE KEYS */;
/*!40000 ALTER TABLE `monetarydonation` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `payment`
--

DROP TABLE IF EXISTS `payment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment` (
  `PaymentID` int NOT NULL AUTO_INCREMENT,
  `PaymentDate` date NOT NULL,
  `Amount` decimal(10,2) NOT NULL,
  `PaymentMethod` varchar(20) NOT NULL,
  `MemberID` int NOT NULL,
  PRIMARY KEY (`PaymentID`),
  KEY `MemberID` (`MemberID`),
  CONSTRAINT `payment_ibfk_1` FOREIGN KEY (`MemberID`) REFERENCES `member` (`MemberID`) ON DELETE CASCADE,
  CONSTRAINT `payment_chk_1` CHECK ((`Amount` > 0)),
  CONSTRAINT `payment_chk_2` CHECK ((`PaymentMethod` in (_utf8mb4'Cash',_utf8mb4'Card',_utf8mb4'EFT')))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `payment`
--

LOCK TABLES `payment` WRITE;
/*!40000 ALTER TABLE `payment` DISABLE KEYS */;
INSERT INTO `payment` VALUES (1,'2026-04-13',50.00,'Cash',1),(2,'2026-04-16',100.00,'Card',1),(3,'2026-04-21',300.00,'EFT',1);
/*!40000 ALTER TABLE `payment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `person`
--

DROP TABLE IF EXISTS `person`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `person` (
  `IDNumber` varchar(20) NOT NULL,
  `FullName` varchar(100) NOT NULL,
  `EmailAddress` varchar(100) NOT NULL,
  `PhoneNumber` varchar(15) NOT NULL,
  `DateOfBirth` date NOT NULL,
  `HomeAddress` varchar(255) NOT NULL,
  `PasswordHash` varchar(255) NOT NULL,
  PRIMARY KEY (`IDNumber`),
  UNIQUE KEY `EmailAddress` (`EmailAddress`),
  CONSTRAINT `person_chk_1` CHECK ((`EmailAddress` like _utf8mb4'%@%.%'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `person`
--

LOCK TABLES `person` WRITE;
/*!40000 ALTER TABLE `person` DISABLE KEYS */;
INSERT INTO `person` VALUES ('010707007','Emma Dube','emma@mail.com','0827777777','2001-07-07','Durban','cbf06754df2f70dd1f853bdccaec98cc6d8ba861a2a91d357540b9d561b6ceb7'),('030606006','Liam Patel','liam@mail.com','0826666666','2003-06-06','Durban','cbf06754df2f70dd1f853bdccaec98cc6d8ba861a2a91d357540b9d561b6ceb7'),('040505005','Chris Nkosi','chris@mail.com','0825555555','2004-05-05','Durban','cbf06754df2f70dd1f853bdccaec98cc6d8ba861a2a91d357540b9d561b6ceb7'),('780404004','Sarah Khan','sarah@mail.com','0824444444','1978-04-04','Durban','cbf06754df2f70dd1f853bdccaec98cc6d8ba861a2a91d357540b9d561b6ceb7'),('850303003','Michael Lee','mike@mail.com','0823333333','1985-03-03','Durban','cbf06754df2f70dd1f853bdccaec98cc6d8ba861a2a91d357540b9d561b6ceb7'),('880808008','David Zulu','david@mail.com','0828888888','1988-08-08','Durban','cbf06754df2f70dd1f853bdccaec98cc6d8ba861a2a91d357540b9d561b6ceb7'),('900101001','John Smith','john1@mail.com','0821111111','1990-01-01','Durban','cbf06754df2f70dd1f853bdccaec98cc6d8ba861a2a91d357540b9d561b6ceb7'),('920202002','Alice Brown','alice@mail.com','0822222222','1992-02-02','Durban','cbf06754df2f70dd1f853bdccaec98cc6d8ba861a2a91d357540b9d561b6ceb7'),('950909009','Olivia White','olivia@mail.com','0829999999','1995-09-09','Durban','cbf06754df2f70dd1f853bdccaec98cc6d8ba861a2a91d357540b9d561b6ceb7'),('990101010','James Green','james@mail.com','0810000000','1999-01-01','Durban','cbf06754df2f70dd1f853bdccaec98cc6d8ba861a2a91d357540b9d561b6ceb7');
/*!40000 ALTER TABLE `person` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `physicalcopy`
--

DROP TABLE IF EXISTS `physicalcopy`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `physicalcopy` (
  `FormatID` int NOT NULL,
  `ShelfLocation` varchar(5) NOT NULL,
  `ItemCondition` varchar(20) DEFAULT 'Good',
  PRIMARY KEY (`FormatID`),
  CONSTRAINT `physicalcopy_ibfk_1` FOREIGN KEY (`FormatID`) REFERENCES `format` (`FormatID`) ON DELETE CASCADE,
  CONSTRAINT `physicalcopy_chk_1` CHECK ((`ItemCondition` in (_utf8mb4'New',_utf8mb4'Good',_utf8mb4'Damaged',_utf8mb4'Lost')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `physicalcopy`
--

LOCK TABLES `physicalcopy` WRITE;
/*!40000 ALTER TABLE `physicalcopy` DISABLE KEYS */;
INSERT INTO `physicalcopy` VALUES (1,'A1','Good'),(2,'A2','Good'),(3,'B1','Good'),(4,'B2','Good'),(5,'C1','Good'),(6,'C2','Good');
/*!40000 ALTER TABLE `physicalcopy` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `returnrecord`
--

DROP TABLE IF EXISTS `returnrecord`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `returnrecord` (
  `ReturnID` int NOT NULL AUTO_INCREMENT,
  `ReturnDate` date NOT NULL,
  `ItemCondition` varchar(20) NOT NULL,
  `Overdue` tinyint(1) DEFAULT '0',
  `StaffID` int NOT NULL,
  `LoanID` int NOT NULL,
  PRIMARY KEY (`ReturnID`),
  UNIQUE KEY `LoanID` (`LoanID`),
  KEY `StaffID` (`StaffID`),
  CONSTRAINT `returnrecord_ibfk_1` FOREIGN KEY (`LoanID`) REFERENCES `loan` (`LoanID`) ON DELETE CASCADE,
  CONSTRAINT `returnrecord_ibfk_2` FOREIGN KEY (`StaffID`) REFERENCES `librarian` (`StaffID`) ON DELETE RESTRICT,
  CONSTRAINT `returnrecord_chk_1` CHECK ((`ItemCondition` in (_utf8mb4'Good',_utf8mb4'Damaged',_utf8mb4'Lost')))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `returnrecord`
--

LOCK TABLES `returnrecord` WRITE;
/*!40000 ALTER TABLE `returnrecord` DISABLE KEYS */;
INSERT INTO `returnrecord` VALUES (1,'2026-04-12','Good',1,2,1),(2,'2026-04-15','Damaged',1,3,2),(3,'2026-04-20','Lost',1,4,3);
/*!40000 ALTER TABLE `returnrecord` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_return_processing` BEFORE INSERT ON `returnrecord` FOR EACH ROW BEGIN
    DECLARE due DATE;

    SELECT DueDate INTO due
    FROM Loan
    WHERE LoanID = NEW.LoanID;

    -- Mark overdue
    IF NEW.ReturnDate > due THEN
        SET NEW.Overdue = TRUE;
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_create_fine` AFTER INSERT ON `returnrecord` FOR EACH ROW BEGIN
    IF NEW.Overdue = TRUE OR NEW.ItemCondition IN ('Damaged','Lost') THEN
        INSERT INTO Fine (IssueDate, FineType, Amount, ReturnID)
        VALUES (
            CURDATE(),
            CASE
                WHEN NEW.ItemCondition = 'Lost' THEN 'Lost'
                WHEN NEW.ItemCondition = 'Damaged' THEN 'Damage'
                ELSE 'Late'
            END,
            100, -- placeholder logic
            NEW.ReturnID
        );
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `settlement`
--

DROP TABLE IF EXISTS `settlement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `settlement` (
  `SettlementID` int NOT NULL AUTO_INCREMENT,
  `PaymentID` int NOT NULL,
  `FineID` int DEFAULT NULL,
  `MembershipID` int DEFAULT NULL,
  `SettlementType` varchar(20) NOT NULL,
  PRIMARY KEY (`SettlementID`),
  KEY `PaymentID` (`PaymentID`),
  KEY `FineID` (`FineID`),
  KEY `MembershipID` (`MembershipID`),
  CONSTRAINT `settlement_ibfk_1` FOREIGN KEY (`PaymentID`) REFERENCES `payment` (`PaymentID`) ON DELETE CASCADE,
  CONSTRAINT `settlement_ibfk_2` FOREIGN KEY (`FineID`) REFERENCES `fine` (`FineID`) ON DELETE SET NULL,
  CONSTRAINT `settlement_ibfk_3` FOREIGN KEY (`MembershipID`) REFERENCES `membership` (`MembershipID`) ON DELETE SET NULL,
  CONSTRAINT `settlement_chk_1` CHECK ((`SettlementType` in (_utf8mb4'Fine',_utf8mb4'Membership')))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `settlement`
--

LOCK TABLES `settlement` WRITE;
/*!40000 ALTER TABLE `settlement` DISABLE KEYS */;
INSERT INTO `settlement` VALUES (1,1,1,NULL,'Fine'),(2,2,2,NULL,'Fine'),(3,3,3,NULL,'Fine');
/*!40000 ALTER TABLE `settlement` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `staff`
--

DROP TABLE IF EXISTS `staff`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `staff` (
  `StaffID` int NOT NULL AUTO_INCREMENT,
  `IDNumber` varchar(20) NOT NULL,
  `EmplStartDate` date NOT NULL,
  `Salary` decimal(10,2) NOT NULL,
  `JobTitle` varchar(50) NOT NULL,
  PRIMARY KEY (`StaffID`),
  UNIQUE KEY `IDNumber` (`IDNumber`),
  CONSTRAINT `staff_ibfk_1` FOREIGN KEY (`IDNumber`) REFERENCES `person` (`IDNumber`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `staff_chk_1` CHECK ((`Salary` > 0)),
  CONSTRAINT `staff_chk_2` CHECK ((`JobTitle` in (_utf8mb4'Librarian',_utf8mb4'Head Librarian')))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `staff`
--

LOCK TABLES `staff` WRITE;
/*!40000 ALTER TABLE `staff` DISABLE KEYS */;
INSERT INTO `staff` VALUES (1,'850303003','2020-01-01',25000.00,'Head Librarian'),(2,'780404004','2021-03-01',20000.00,'Librarian'),(3,'880808008','2022-05-01',18000.00,'Librarian'),(4,'990101010','2023-01-01',17000.00,'Librarian');
/*!40000 ALTER TABLE `staff` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping events for database 'comp306'
--

--
-- Dumping routines for database 'comp306'
--
/*!50003 DROP PROCEDURE IF EXISTS `BorrowBook` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `BorrowBook`(
    IN p_memberID INT,
    IN p_formatID INT
)
BEGIN
    INSERT INTO Loan (IssueDate, DueDate, LoanStatus, FormatID, MemberID)
    VALUES (
        CURDATE(),
        DATE_ADD(CURDATE(), INTERVAL 14 DAY),
        'Active',
        p_formatID,
        p_memberID
    );
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `PayFine` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `PayFine`(
    IN p_memberID INT,
    IN p_fineID INT,
    IN p_amount DECIMAL(10,2)
)
BEGIN
    INSERT INTO Payment (PaymentDate, Amount, PaymentMethod, MemberID)
    VALUES (CURDATE(), p_amount, 'Cash', p_memberID);

    INSERT INTO Settlement (PaymentID, FineID, SettlementType)
    VALUES (LAST_INSERT_ID(), p_fineID, 'Fine');

    UPDATE Fine
    SET PaymentStatus = 'Paid'
    WHERE FineID = p_fineID;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-05-02 21:44:28

-- Schema alignment patch (run against existing database to apply changes without full reimport)
ALTER TABLE `monetarydonation` MODIFY COLUMN `Purpose` varchar(100) DEFAULT NULL;
