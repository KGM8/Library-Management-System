package com.comp306.project.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class BorrowableBookRow {

    private final StringProperty formatID = new SimpleStringProperty();
    private final StringProperty isbn = new SimpleStringProperty();
    private final StringProperty bookTitle = new SimpleStringProperty();
    private final StringProperty publisher = new SimpleStringProperty();
    private final StringProperty yearPublished = new SimpleStringProperty();
    private final StringProperty categoryID = new SimpleStringProperty();
    private final StringProperty branchID = new SimpleStringProperty();
    private final StringProperty availabilityStatus = new SimpleStringProperty();
    private final StringProperty dateAcquired = new SimpleStringProperty();

    public StringProperty formatIDProperty() { return formatID; }
    public StringProperty isbnProperty() { return isbn; }
    public StringProperty bookTitleProperty() { return bookTitle; }
    public StringProperty publisherProperty() { return publisher; }
    public StringProperty yearPublishedProperty() { return yearPublished; }
    public StringProperty categoryIDProperty() { return categoryID; }
    public StringProperty branchIDProperty() { return branchID; }
    public StringProperty availabilityStatusProperty() { return availabilityStatus; }
    public StringProperty dateAcquiredProperty() { return dateAcquired; }

    public void setFormatID(String value) { formatID.set(value); }
    public void setISBN(String value) { isbn.set(value); }
    public void setBookTitle(String value) { bookTitle.set(value); }
    public void setPublisher(String value) { publisher.set(value); }
    public void setYearPublished(String value) { yearPublished.set(value); }
    public void setCategoryID(String value) { categoryID.set(value); }
    public void setBranchID(String value) { branchID.set(value); }
    public void setAvailabilityStatus(String value) { availabilityStatus.set(value); }
    public void setDateAcquired(String value) { dateAcquired.set(value); }
}