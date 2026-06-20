package com.comp306.project.model;

public class Member extends Person {
    private String membershipNumber;
    private String status;

    public Member() {
    }

    public Member(String id, String firstName, String lastName, String email, String membershipNumber, String status) {
        super(id, firstName, lastName, email);
        this.membershipNumber = membershipNumber;
        this.status = status;
    }

    public String getMembershipNumber() { return membershipNumber; }
    public void setMembershipNumber(String membershipNumber) { this.membershipNumber = membershipNumber; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
