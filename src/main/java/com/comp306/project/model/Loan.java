package com.comp306.project.model;

public class Loan {
    private String loanId;
    private String memberName;
    private String bookTitle;
    private String dueDate;

    public Loan() {
    }

    public Loan(String loanId, String memberName, String bookTitle, String dueDate) {
        this.loanId = loanId;
        this.memberName = memberName;
        this.bookTitle = bookTitle;
        this.dueDate = dueDate;
    }

    public String getLoanId() { return loanId; }
    public void setLoanId(String loanId) { this.loanId = loanId; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }
}
